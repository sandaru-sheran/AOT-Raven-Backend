package com.aotr.dto.response;

import com.aotr.entity.VerificationRecord;
import java.time.Instant;
import java.util.UUID;

public record VerificationResponse(UUID id, UUID sectionId, String state, Instant clearedAt,
                                   Instant syncedAt) {
    public static VerificationResponse from(VerificationRecord record) {
        return new VerificationResponse(record.getId(), record.getSection().getId(),
                record.getState().name(), record.getClearedAt(), record.getSyncedAt());
    }
}
