package com.aotr.dto.response;

import com.aotr.entity.GeneratedAttempt;
import java.time.Instant;
import java.util.UUID;

public record GeneratedAttemptResponse(UUID id, UUID sectionId, String type, String state,
                                       String currentItem, String resultLine, String evidence,
                                       Instant createdAt, Instant clearedAt) {
    public static GeneratedAttemptResponse from(GeneratedAttempt attempt) {
        return new GeneratedAttemptResponse(attempt.getId(), attempt.getSection().getId(),
                attempt.getType().name(), attempt.getState().name(), attempt.getCurrentItem(),
                attempt.getResultLine(), attempt.getEvidence(), attempt.getCreatedAt(),
                attempt.getClearedAt());
    }
}
