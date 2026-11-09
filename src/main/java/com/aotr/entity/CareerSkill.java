package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "career_skill", uniqueConstraints = @UniqueConstraint(
        name = "uq_career_skill_user_section", columnNames = {"user_account_id", "section_id"}))
public class CareerSkill {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Column(name = "verified", nullable = false)
    private boolean verified;

    @Column(name = "locked_baseline", nullable = false)
    private boolean lockedBaseline;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    protected CareerSkill() {}

    public CareerSkill(UserAccount user, Section section, boolean lockedBaseline) {
        this.user = user;
        this.section = section;
        this.lockedBaseline = lockedBaseline;
    }

    public UUID getId() { return id; }
    public UserAccount getUser() { return user; }
    public Section getSection() { return section; }
    public boolean isVerified() { return verified; }
    public boolean isLockedBaseline() { return lockedBaseline; }
    public Instant getVerifiedAt() { return verifiedAt; }

    public void verify(Instant verifiedAt) {
        this.verified = true;
        this.verifiedAt = verifiedAt;
    }
}
