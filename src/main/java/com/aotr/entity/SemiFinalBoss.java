package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "semi_final_boss", uniqueConstraints = @UniqueConstraint(
        name = "uq_semi_final_subject", columnNames = "subject_id"))
public class SemiFinalBoss {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private SemiFinalStatus status = SemiFinalStatus.IN_PROGRESS;

    @Column(name = "score")
    private Integer score;

    @Column(name = "result_line", length = 64)
    private String resultLine;

    @Enumerated(EnumType.STRING)
    @Column(name = "remediation_phase", length = 16)
    private SemiFinalPhase remediationPhase;

    @Column(name = "remediation", length = 1000)
    private String remediation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "evaluated_at")
    private Instant evaluatedAt;

    protected SemiFinalBoss() {}

    public SemiFinalBoss(Subject subject) {
        this.subject = subject;
    }

    public UUID getId() { return id; }
    public Subject getSubject() { return subject; }
    public SemiFinalStatus getStatus() { return status; }
    public Integer getScore() { return score; }
    public String getResultLine() { return resultLine; }
    public SemiFinalPhase getRemediationPhase() { return remediationPhase; }
    public String getRemediation() { return remediation; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getEvaluatedAt() { return evaluatedAt; }

    public void clear(int score, String resultLine, Instant evaluatedAt) {
        this.status = SemiFinalStatus.CLEARED;
        this.score = score;
        this.resultLine = resultLine;
        this.remediationPhase = null;
        this.remediation = null;
        this.evaluatedAt = evaluatedAt;
    }

    public void fail(int score, String resultLine, SemiFinalPhase phase,
                     String remediation, Instant evaluatedAt) {
        this.status = SemiFinalStatus.FAILED;
        this.score = score;
        this.resultLine = resultLine;
        this.remediationPhase = phase;
        this.remediation = remediation;
        this.evaluatedAt = evaluatedAt;
    }
}
