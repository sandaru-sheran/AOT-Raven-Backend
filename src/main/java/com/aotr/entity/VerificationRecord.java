package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "verification_record", uniqueConstraints = @UniqueConstraint(
        name = "uq_verification_section", columnNames = "section_id"))
public class VerificationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 32)
    private VerificationState state;

    @Column(name = "cleared_at", nullable = false)
    private Instant clearedAt;

    @Column(name = "synced_at")
    private Instant syncedAt;

    protected VerificationRecord() {}

    public VerificationRecord(Section section) {
        this.section = section;
        this.state = VerificationState.CLEARED_PENDING_REFLECTION;
        this.clearedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Section getSection() { return section; }
    public VerificationState getState() { return state; }
    public Instant getClearedAt() { return clearedAt; }
    public Instant getSyncedAt() { return syncedAt; }

    public void markSynced(Instant syncedAt) {
        this.state = VerificationState.VERIFIED_AND_SYNCED;
        this.syncedAt = syncedAt;
    }
}
