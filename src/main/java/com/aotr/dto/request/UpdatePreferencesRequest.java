package com.aotr.dto.request;

public record UpdatePreferencesRequest(
        String executionMode,
        String speechRecognition
) {
}
