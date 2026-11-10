package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "generated_attempt")
public class GeneratedAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Enumerated(EnumType.STRING)
    @Column(name = "attempt_type", nullable = false, length = 20)
    private GeneratedAttemptType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 16)
    private GeneratedAttemptState state = GeneratedAttemptState.ACTIVE;

    @Column(name = "current_item", nullable = false, length = 12000)
    private String currentItem;

    @Column(name = "result_line", length = 512)
    private String resultLine;

    @Column(name = "evidence", length = 12000)
    private String evidence;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "cleared_at")
    private Instant clearedAt;

    protected GeneratedAttempt() {}

    public GeneratedAttempt(Section section, GeneratedAttemptType type, String currentItem) {
        this.section = section;
        this.type = type;
        this.currentItem = currentItem;
    }

    public UUID getId() { return id; }
    public Section getSection() { return section; }
    public GeneratedAttemptType getType() { return type; }
    public GeneratedAttemptState getState() { return state; }
    public String getCurrentItem() { return currentItem; }
    public String getResultLine() { return resultLine; }
    public String getEvidence() { return evidence; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getClearedAt() { return clearedAt; }

    public void clear(String resultLine, String evidence) {
        if (state != GeneratedAttemptState.ACTIVE) throw new IllegalStateException("Attempt is not active");
        this.resultLine = resultLine;
        this.evidence = evidence;
        this.state = GeneratedAttemptState.CLEARED;
        this.clearedAt = Instant.now();
    }

    public void recordFailure(String resultLine, String evidence) {
        if (state != GeneratedAttemptState.ACTIVE) throw new IllegalStateException("Attempt is not active");
        this.resultLine = resultLine;
        this.evidence = evidence;
    }
}
