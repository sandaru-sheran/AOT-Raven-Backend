package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reflection_record", uniqueConstraints = @UniqueConstraint(
        name = "uq_reflection_verification", columnNames = "verification_id"))
public class ReflectionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verification_id", nullable = false)
    private VerificationRecord verification;

    @Column(name = "bullet_one", nullable = false, length = 500)
    private String bulletOne;

    @Column(name = "bullet_two", nullable = false, length = 500)
    private String bulletTwo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ReflectionRecord() {}

    public ReflectionRecord(VerificationRecord verification, String bulletOne, String bulletTwo) {
        this.verification = verification;
        this.bulletOne = bulletOne;
        this.bulletTwo = bulletTwo;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public VerificationRecord getVerification() { return verification; }
    public String getBulletOne() { return bulletOne; }
    public String getBulletTwo() { return bulletTwo; }
    public Instant getCreatedAt() { return createdAt; }
}
