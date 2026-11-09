package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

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

    protected JobCheckRecord() {}
    public JobCheckRecord(UserAccount user, String runKey, Instant checkedAt) {
        this.user = user; this.runKey = runKey; this.checkedAt = checkedAt;
    }
    public UUID getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getRunKey() { return runKey; }
    public Instant getCheckedAt() { return checkedAt; }
    public String getLowestSalary() { return lowestSalary; }
    public String getSourceUrl() { return sourceUrl; }
}
