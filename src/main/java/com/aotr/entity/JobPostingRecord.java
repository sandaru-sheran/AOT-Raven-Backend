package com.aotr.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "job_posting_record")
public class JobPostingRecord {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_check_id", nullable = false)
    private JobCheckRecord jobCheck;
    @Column(nullable = false, length = 200) private String title;
    @Column(length = 200) private String company;
    @Column(length = 2048) private String sourceUrl;
    @Column(length = 32) private String currency;
    @Column(precision = 19, scale = 2) private BigDecimal explicitSalary;
    @Column(length = 16) private String salaryPeriod;
    @Column(length = 1000) private String missingSkills;

    protected JobPostingRecord() {}
    public JobPostingRecord(JobCheckRecord check, String title, String company, String sourceUrl,
                            String currency, BigDecimal salary, String salaryPeriod, String missingSkills) {
        this.jobCheck = check; this.title = title; this.company = company; this.sourceUrl = sourceUrl;
        this.currency = currency; this.explicitSalary = salary; this.salaryPeriod = salaryPeriod;
        this.missingSkills = missingSkills;
    }
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getSourceUrl() { return sourceUrl; }
    public String getCurrency() { return currency; }
    public BigDecimal getExplicitSalary() { return explicitSalary; }
    public String getSalaryPeriod() { return salaryPeriod; }
    public String getMissingSkills() { return missingSkills; }
}
