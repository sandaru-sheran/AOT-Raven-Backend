package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audio_verification", uniqueConstraints = @UniqueConstraint(
        name = "uq_audio_verification_section", columnNames = "section_id"))
public class AudioVerification {
    public static final int MAX_TOKENS = 3;
    public static final int TRANSCRIPT_RETENTION_DAYS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Column(name = "access_tokens_remaining", nullable = false)
    private int accessTokensRemaining = MAX_TOKENS;
    @Column(name = "transcript", length = 12000)
    private String transcript;
    @Column(name = "transcript_expires_at")
    private Instant transcriptExpiresAt;
    @Column(name = "result_line", length = 512)
    private String resultLine;
    @Column(name = "passed", nullable = false)
    private boolean passed;
    @Enumerated(EnumType.STRING)
    @Column(name = "tier", length = 16)
    private AudioTier tier;
    @Column(name = "hardening_module_awarded", nullable = false)
    private boolean hardeningModuleAwarded;
    @Column(name = "penalty_lab_required", nullable = false)
    private boolean penaltyLabRequired;
    @Column(name = "penalty_lab_completed_at")
    private Instant penaltyLabCompletedAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected AudioVerification() {}

    public AudioVerification(Section section) { this.section = section; }

    public UUID getId() { return id; }
    public Section getSection() { return section; }
    public int getAccessTokensRemaining() { return accessTokensRemaining; }
    public String getTranscript() { return transcript; }
    public Instant getTranscriptExpiresAt() { return transcriptExpiresAt; }
    public String getResultLine() { return resultLine; }
    public boolean isPassed() { return passed; }
    public AudioTier getTier() { return tier; }
    public boolean isHardeningModuleAwarded() { return hardeningModuleAwarded; }
    public boolean isPenaltyLabRequired() { return penaltyLabRequired; }
    public Instant getPenaltyLabCompletedAt() { return penaltyLabCompletedAt; }

    public void deleteExpiredTranscript(Instant now) {
        if (transcriptExpiresAt != null && !transcriptExpiresAt.isAfter(now)) {
            transcript = null;
            transcriptExpiresAt = null;
        }
    }

    public void record(String transcript, String resultLine, boolean passed, AudioTier tier, Instant now) {
        if (this.passed) throw new IllegalStateException("Audio verification already passed");
        this.transcript = transcript;
        this.transcriptExpiresAt = now.plusSeconds(TRANSCRIPT_RETENTION_DAYS * 24L * 60L * 60L);
        this.resultLine = resultLine;
        this.passed = passed;
        this.tier = tier;
        if (!passed) {
            accessTokensRemaining = Math.max(0, accessTokensRemaining - 1);
            penaltyLabRequired = accessTokensRemaining == 0;
        }
        if (passed && tier == AudioTier.FLAWLESS && accessTokensRemaining == MAX_TOKENS)
            hardeningModuleAwarded = true;
        updatedAt = now;
    }

    public void completePenaltyLab(Instant now) {
        if (!penaltyLabRequired) throw new IllegalStateException("Penalty Lab is not required");
        accessTokensRemaining = MAX_TOKENS;
        penaltyLabRequired = false;
        penaltyLabCompletedAt = now;
        updatedAt = now;
    }
}
