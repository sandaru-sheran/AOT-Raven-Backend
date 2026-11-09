package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "portfolio_sync_outbox", uniqueConstraints = @UniqueConstraint(
        name = "uq_outbox_idempotency_key", columnNames = "idempotency_key"))
public class PortfolioSyncOutbox {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount user;
    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;
    @Column(name = "payload", nullable = false, columnDefinition = "LONGTEXT")
    private String payload;
    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 16)
    private OutboxState state = OutboxState.PENDING;
    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;
    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    protected PortfolioSyncOutbox() {}
    public PortfolioSyncOutbox(UserAccount user, String idempotencyKey, String payload,
                               Instant nextAttemptAt) {
        this.user = user; this.idempotencyKey = idempotencyKey; this.payload = payload;
        this.nextAttemptAt = nextAttemptAt;
    }
    public UUID getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getPayload() { return payload; }
    public OutboxState getState() { return state; }
    public int getAttemptCount() { return attemptCount; }
    public Instant getNextAttemptAt() { return nextAttemptAt; }
    public void markFailed(Instant nextAttemptAt) {
        state = OutboxState.FAILED; this.nextAttemptAt = nextAttemptAt; attemptCount++;
    }
}
