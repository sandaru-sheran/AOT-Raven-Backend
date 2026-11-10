package com.aotr.client.ai;

import java.time.Duration;

public class AiRateLimitedException extends RuntimeException {
    private final Duration retryAfter;
    public AiRateLimitedException(String message, Duration retryAfter) {
        super(message);
        this.retryAfter = retryAfter;
    }
    public Duration getRetryAfter() { return retryAfter; }
}
