package com.aotr;

import com.aotr.dto.response.PreferencesResponse;
import com.aotr.entity.UserPreferences;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PreferencesResponseTest {
    @Test
    void exposesKeyPresenceButNeverReturnsTheSecret() {
        UserPreferences preferences = new UserPreferences(UUID.randomUUID());
        preferences.setAiProviderType(UserPreferences.AiProviderType.ANTHROPIC);
        preferences.setAiBaseUrl("https://example.org/v1");
        preferences.setAiApiKey("private-secret");

        PreferencesResponse response = PreferencesResponse.from(preferences);
        assertThat(response.aiProviderType()).isEqualTo("ANTHROPIC");
        assertThat(response.aiBaseUrl()).isEqualTo("https://example.org/v1");
        assertThat(response.aiKeyConfigured()).isTrue();
        assertThat(response.toString()).doesNotContain("private-secret");

        preferences.setAiApiKey(null);
        assertThat(PreferencesResponse.from(preferences).aiKeyConfigured()).isFalse();
    }
}