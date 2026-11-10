package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "semi_final_phase_evidence", uniqueConstraints = @UniqueConstraint(
        name = "uq_semi_final_phase", columnNames = {"semi_final_id", "phase"}))
public class SemiFinalPhaseEvidence {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semi_final_id", nullable = false)
    private SemiFinalBoss boss;

    @Enumerated(EnumType.STRING)
    @Column(name = "phase", nullable = false, length = 16)
    private SemiFinalPhase phase;

    @Column(name = "evidence", nullable = false, length = 4000)
    private String evidence;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected SemiFinalPhaseEvidence() {}

    public SemiFinalPhaseEvidence(SemiFinalBoss boss, SemiFinalPhase phase, String evidence) {
        this.boss = boss;
        this.phase = phase;
        this.evidence = evidence;
    }

    public UUID getId() { return id; }
    public SemiFinalBoss getBoss() { return boss; }
    public SemiFinalPhase getPhase() { return phase; }
    public String getEvidence() { return evidence; }
    public Instant getCreatedAt() { return createdAt; }

    public void replaceEvidence(String evidence) {
        this.evidence = evidence;
    }
}
