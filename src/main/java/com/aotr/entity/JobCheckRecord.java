package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_check_record", uniqueConstraints = @UniqueConstraint(
        name = "uq_job_check_user_run", columnNames = {"user_account_id", "run_key"}))
public class JobCheckRecord {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount user;
    @Column(name = "run_key", nullable = false, length = 128)
    private String runKey;
    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;
    @Column(name = "lowest_salary", length = 64)
    private String lowestSalary;
    @Column(name = "source_url", length = 2048)
    private String sourceUrl;
    @Column(name = "source_checked_on")
    private LocalDate sourceCheckedOn;
    @Column(name = "confidence", precision = 5, scale = 4)
    private BigDecimal confidence;
    @Column(name = "manual_override", nullable = false)
    private boolean manualOverride;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private JobCheckStatus status;
    @OneToMany(mappedBy = "jobCheck", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JobPostingRecord> postings = new ArrayList<>();

    protected JobCheckRecord() {}
    public JobCheckRecord(UserAccount user, String runKey, Instant checkedAt) {
        this(user, runKey, checkedAt, JobCheckStatus.COMPLETED, false);
    }
    public JobCheckRecord(UserAccount user, String runKey, Instant checkedAt,
                          JobCheckStatus status, boolean manualOverride) {
        this.user = user; this.runKey = runKey; this.checkedAt = checkedAt;
        this.status = status; this.manualOverride = manualOverride;
    }
    public UUID getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getRunKey() { return runKey; }
    public Instant getCheckedAt() { return checkedAt; }
    public String getLowestSalary() { return lowestSalary; }
    public String getSourceUrl() { return sourceUrl; }
    public LocalDate getSourceCheckedOn() { return sourceCheckedOn; }
    public BigDecimal getConfidence() { return confidence; }
    public boolean isManualOverride() { return manualOverride; }
    public JobCheckStatus getStatus() { return status; }
    public List<JobPostingRecord> getPostings() { return List.copyOf(postings); }
    public void setSourceMetadata(String sourceUrl, LocalDate sourceCheckedOn, BigDecimal confidence) {
        this.sourceUrl = sourceUrl; this.sourceCheckedOn = sourceCheckedOn; this.confidence = confidence;
    }
    public void addPosting(JobPostingRecord posting) { postings.add(posting); }
}
