package com.aotr.client.ai;

public interface AiClient {
    AiResponse complete(AiRequest request);
    default AiCapabilities capabilities() {
        return new AiCapabilities(true, Integer.MAX_VALUE);
    }
}
