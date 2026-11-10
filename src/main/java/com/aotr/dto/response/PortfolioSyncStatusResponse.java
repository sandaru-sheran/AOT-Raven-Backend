package com.aotr.dto.response;

import com.aotr.entity.PortfolioSyncOutbox;
import java.time.Instant;
import java.util.UUID;

public record PortfolioSyncStatusResponse(UUID id, String eventType, String state,
                                          int attemptCount, Instant nextAttemptAt) {
    public static PortfolioSyncStatusResponse from(PortfolioSyncOutbox event) {
        String type = event.getIdempotencyKey().startsWith("certificate:") ? "CERTIFICATE" : "SKILL";
        return new PortfolioSyncStatusResponse(event.getId(), type, event.getState().name(),
                event.getAttemptCount(), event.getNextAttemptAt());
    }
}