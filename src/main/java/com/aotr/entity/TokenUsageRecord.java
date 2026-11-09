package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "token_usage_record")
public class TokenUsageRecord {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount user;
    @Column(name = "feature", nullable = false, length = 64)
    private String feature;
    @Column(name = "input_tokens", nullable = false)
    private int inputTokens;
    @Column(name = "output_tokens", nullable = false)
    private int outputTokens;
    @Column(name = "correlation_id", nullable = false, length = 128)
    private String correlationId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected TokenUsageRecord() {}
    public TokenUsageRecord(UserAccount user, String feature, int inputTokens,
                            int outputTokens, String correlationId) {
        this.user = user; this.feature = feature; this.inputTokens = inputTokens;
        this.outputTokens = outputTokens; this.correlationId = correlationId;
    }
    public UUID getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getFeature() { return feature; }
    public int getInputTokens() { return inputTokens; }
    public int getOutputTokens() { return outputTokens; }
    public String getCorrelationId() { return correlationId; }
    public Instant getCreatedAt() { return createdAt; }
}
