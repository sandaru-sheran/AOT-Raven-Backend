package com.aotr.dto.response;

import com.aotr.entity.SemiFinalBoss;
import com.aotr.entity.SemiFinalPhaseEvidence;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SemiFinalResponse(UUID id, UUID subjectId, String status, Integer score,
                                String resultLine, String remediationPhase, String remediation,
                                List<PhaseEvidence> evidence, Instant createdAt, Instant evaluatedAt) {
    public static SemiFinalResponse from(SemiFinalBoss boss, List<SemiFinalPhaseEvidence> evidence) {
        return new SemiFinalResponse(boss.getId(), boss.getSubject().getId(), boss.getStatus().name(),
                boss.getScore(), boss.getResultLine(),
                boss.getRemediationPhase() == null ? null : boss.getRemediationPhase().name(),
                boss.getRemediation(),
                evidence.stream().map(value -> new PhaseEvidence(value.getPhase().name(),
                        value.getEvidence())).toList(), boss.getCreatedAt(), boss.getEvaluatedAt());
    }

    public record PhaseEvidence(String phase, String evidence) {}
}
