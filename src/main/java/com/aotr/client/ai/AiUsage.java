package com.aotr.client.ai;

public record AiUsage(int inputTokens, int outputTokens, int totalTokens) {
    public static AiUsage unknown() { return new AiUsage(-1, -1, -1); }
}
