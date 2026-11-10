package com.aotr.dto.response;
import com.aotr.entity.*;
import java.time.Instant;
import java.util.*;
public record RavenCoreResponse(UUID id, String status, Integer score, String resultLine,
 String remediationPhase, String remediation, String finalToken, List<PhaseEvidence> evidence,
 List<PackProvenance> packs, Instant createdAt, Instant evaluatedAt) {
 public record PhaseEvidence(String phase, String evidence) {}
 public record PackProvenance(UUID packId, UUID sectionId, UUID subjectId, String path, int revision, String sourceIds) {}
 public static RavenCoreResponse from(RavenCoreOperation op, List<RavenCorePhaseEvidence> ev, List<RavenCorePackProvenance> packs) {
  return new RavenCoreResponse(op.getId(), op.getStatus().name(), op.getScore(), op.getResultLine(),
   op.getRemediationPhase()==null?null:op.getRemediationPhase().name(), op.getRemediation(), op.getFinalToken(),
   ev.stream().map(e->new PhaseEvidence(e.getPhase().name(),e.getEvidence())).toList(),
   packs.stream().map(p->new PackProvenance(p.getSourcePackId(),p.getSectionId(),p.getSubjectId(),p.getPathCode().name(),p.getRevision(),p.getSourceIds())).toList(),
   op.getCreatedAt(),op.getEvaluatedAt());
 }
}
