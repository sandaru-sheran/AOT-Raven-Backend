package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "certificate_record", uniqueConstraints = @UniqueConstraint(
        name = "uq_certificate_user_fingerprint", columnNames = {"user_account_id", "evidence_fingerprint"}))
public class CertificateRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount user;

    @Column(name = "issuer", nullable = false, length = 200)
    private String issuer;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    @Column(name = "issued_on")
    private LocalDate issuedOn;

    @Column(name = "scope", length = 500)
    private String scope;

    @Column(name = "evidence_url", length = 2048)
    private String evidenceUrl;

    @Column(name = "cost_cents", nullable = false)
    private int costCents;

    @Column(name = "paywall", nullable = false)
    private boolean paywall;

    @Column(name = "evidence_fingerprint", nullable = false, length = 128)
    private String evidenceFingerprint;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 16)
    private CertificateState state = CertificateState.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected CertificateRecord() {}

    public CertificateRecord(UserAccount user, String issuer, String title, LocalDate issuedOn,
                             String scope, String evidenceUrl, int costCents, boolean paywall,
                             String evidenceFingerprint) {
        this.user = user;
        this.issuer = issuer;
        this.title = title;
        this.issuedOn = issuedOn;
        this.scope = scope;
        this.evidenceUrl = evidenceUrl;
        this.costCents = costCents;
        this.paywall = paywall;
        this.evidenceFingerprint = evidenceFingerprint;
    }

    public UUID getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getIssuer() { return issuer; }
    public String getTitle() { return title; }
    public LocalDate getIssuedOn() { return issuedOn; }
    public String getScope() { return scope; }
    public String getEvidenceUrl() { return evidenceUrl; }
    public int getCostCents() { return costCents; }
    public boolean isPaywall() { return paywall; }
    public String getEvidenceFingerprint() { return evidenceFingerprint; }
    public CertificateState getState() { return state; }
    public Instant getCreatedAt() { return createdAt; }

    public void verify() { state = CertificateState.VERIFIED; }
    public void revoke() { state = CertificateState.REVOKED; }
}
