package com.aotr.dto.response;

import com.aotr.entity.UserPreferences;

public record PreferencesResponse(
        String executionMode,
        String currency,
        String inputMode,
        String speechRecognition,
        String backgroundEffect,
        String encounterPreference,
        String aiProviderType,
        String aiBaseUrl,
        boolean aiKeyConfigured
) {
    public static PreferencesResponse from(UserPreferences prefs) {
        return new PreferencesResponse(
                prefs.getExecutionMode().name(),
                prefs.getCurrency(),
                prefs.getInputMode().name(),
                prefs.getSpeechRecognition().name(),
                prefs.getBackgroundEffect(),
                prefs.getEncounterPreference(),
                prefs.getAiProviderType() == null ? null : prefs.getAiProviderType().name(),
                prefs.getAiBaseUrl(),
                prefs.getAiApiKey() != null && !prefs.getAiApiKey().isBlank()
        );
    }
}
