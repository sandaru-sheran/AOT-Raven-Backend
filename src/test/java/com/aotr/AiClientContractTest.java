package com.aotr;

import com.aotr.client.ai.*;
import com.aotr.config.AiProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class AiClientContractTest {
    @Test
    void requestRequiresBoundedProviderNeutralInput() {
        assertThatThrownBy(() -> new AiRequest("", AiTier.STANDARD, 100))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AiRequest("input", AiTier.STANDARD, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void providerSelectionRejectsUnapprovedProviders() {
        AiProperties properties = new AiProperties();
        properties.setProvider("AZURE");
        assertThat(properties.getProvider()).isEqualTo("azure");
        assertThatThrownBy(() -> properties.setProvider("local"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fakeClientUsesOnlyNeutralTypes() {
        AiClient fake = request -> new AiResponse("ok", new AiUsage(2, 1, 3), "test");
        AiResponse response = fake.complete(new AiRequest("input", AiTier.LIGHT, 10));
        assertThat(response.output()).isEqualTo("ok");
        assertThat(response.usage().totalTokens()).isEqualTo(3);
    }
}
