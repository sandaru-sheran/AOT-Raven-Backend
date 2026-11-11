package com.aotr.dto.request;

public record TestAiConfigRequest(
        String providerType,
        String baseUrl,
        String apiKey
) {
}
