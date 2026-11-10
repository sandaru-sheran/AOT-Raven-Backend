package com.aotr.client.ai;

public record AiResponse(String output, AiUsage usage, String responseId) {
    public AiResponse {
        if (output == null || output.isBlank()) throw new IllegalArgumentException("AI output is required");
        usage = usage == null ? AiUsage.unknown() : usage;
    }
}
