package com.aotr.client.ai;

public record AiRequest(String input, AiTier tier, int maximumOutputTokens, String correlationId) {
    public AiRequest {
        if (input == null || input.isBlank()) throw new IllegalArgumentException("AI input is required");
        if (tier == null) throw new IllegalArgumentException("AI tier is required");
        if (maximumOutputTokens < 1) throw new IllegalArgumentException("AI output bound must be positive");
        correlationId = correlationId == null ? "" : correlationId;
    }

    public AiRequest(String input, AiTier tier, int maximumOutputTokens) {
        this(input, tier, maximumOutputTokens, "");
    }

    public String prompt() { return input; }
    public AiTier modelTier() { return tier; }
    public int maxOutputTokens() { return maximumOutputTokens; }
}
