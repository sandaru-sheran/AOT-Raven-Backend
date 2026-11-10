package com.aotr.dto.response;

import com.aotr.entity.AudioVerification;
import java.time.Instant;
import java.util.UUID;

public record AudioVerificationResponse(UUID sectionId, String resultLine, boolean passed,
                                        String tier, int accessTokensRemaining,
                                        boolean penaltyLabRequired, boolean hardeningModuleAwarded,
                                        Instant transcriptExpiresAt) {
    public static AudioVerificationResponse from(AudioVerification v) {
        return new AudioVerificationResponse(v.getSection().getId(), v.getResultLine(), v.isPassed(),
                v.getTier() == null ? null : v.getTier().name(), v.getAccessTokensRemaining(),
                v.isPenaltyLabRequired(), v.isHardeningModuleAwarded(), v.getTranscriptExpiresAt());
    }
}
