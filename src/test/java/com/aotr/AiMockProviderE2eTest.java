package com.aotr;

import com.aotr.client.ai.*;
import com.aotr.config.AzureProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AiMockProviderE2eTest {

    @Test
    void fakeProviderCompletesTheProviderNeutralBoundaryOffline() {
        AiClient fake = request -> new AiResponse(
                "BOSS_RESULT: PASS", new AiUsage(4, 6, 10), "mock-response");

        AiResponse response = fake.complete(new AiRequest(
                "Use the approved Section Pack only.", AiTier.STANDARD, 64));

        assertThat(response.output()).isEqualTo("BOSS_RESULT: PASS");
        assertThat(response.usage().totalTokens()).isEqualTo(10);
        assertThat(response.responseId()).isEqualTo("mock-response");
    }

    @Test
    void testProfileDisablesAzureByDefault() {
        AzureProperties properties = new AzureProperties();
        assertThat(properties.isEnabled()).isFalse();
    }
}
