package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "raven_core_operation", uniqueConstraints = @UniqueConstraint(
        name = "uq_raven_core_owner", columnNames = "user_account_id"))
public class RavenCoreOperation {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount owner;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private RavenCoreStatus status = RavenCoreStatus.IN_PROGRESS;
    @Column private Integer score;
    @Column(name = "result_line", length = 64) private String resultLine;
    @Enumerated(EnumType.STRING) @Column(name = "remediation_phase", length = 16)
    private SemiFinalPhase remediationPhase;
    @Column(length = 1000) private String remediation;
    @Column(name = "final_token", unique = true, length = 64) private String finalToken;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();
    @Column(name = "evaluated_at") private Instant evaluatedAt;
    protected RavenCoreOperation() {}
    public RavenCoreOperation(UserAccount owner) { this.owner = owner; }
    public UUID getId() { return id; } public UserAccount getOwner() { return owner; }
    public RavenCoreStatus getStatus() { return status; } public Integer getScore() { return score; }
    public String getResultLine() { return resultLine; } public SemiFinalPhase getRemediationPhase() { return remediationPhase; }
    public String getRemediation() { return remediation; } public String getFinalToken() { return finalToken; }
    public Instant getCreatedAt() { return createdAt; } public Instant getEvaluatedAt() { return evaluatedAt; }
    public void clear(int score, String line, Instant at) {
        this.status = RavenCoreStatus.CLEARED; this.score = score; this.resultLine = line;
        this.finalToken = "RAVEN-" + UUID.randomUUID(); this.evaluatedAt = at;
    }
    public void fail(int score, String line, SemiFinalPhase phase, String remediation, Instant at) {
        this.status = RavenCoreStatus.FAILED; this.score = score; this.resultLine = line;
        this.remediationPhase = phase; this.remediation = remediation; this.evaluatedAt = at;
    }
}
