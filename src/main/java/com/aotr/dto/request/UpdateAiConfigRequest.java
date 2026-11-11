package com.aotr.dto.request;

public record UpdateAiConfigRequest(
        String apiKey,
        String baseUrl,
        String providerType,
        String executionMode
) {
}
