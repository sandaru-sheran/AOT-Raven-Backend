package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "raven_core_phase_evidence", uniqueConstraints = @UniqueConstraint(
        name = "uq_raven_core_phase", columnNames = {"operation_id", "phase"}))
public class RavenCorePhaseEvidence {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operation_id", nullable = false) private RavenCoreOperation operation;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private SemiFinalPhase phase;
    @Column(nullable = false, length = 4000) private String evidence;
    protected RavenCorePhaseEvidence() {}
    public RavenCorePhaseEvidence(RavenCoreOperation operation, SemiFinalPhase phase, String evidence) {
        this.operation = operation; this.phase = phase; this.evidence = evidence;
    }
    public UUID getId() { return id; } public RavenCoreOperation getOperation() { return operation; }
    public SemiFinalPhase getPhase() { return phase; } public String getEvidence() { return evidence; }
    public void replaceEvidence(String value) { evidence = value; }
}
