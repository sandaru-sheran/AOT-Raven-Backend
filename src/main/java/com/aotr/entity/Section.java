package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "section", uniqueConstraints = {
        @UniqueConstraint(name = "uq_section_subject_order", columnNames = {"subject_id", "section_order"}),
        @UniqueConstraint(name = "uq_section_subject_skill", columnNames = {"subject_id", "skill_key"})
})
public class Section {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(name = "section_order", nullable = false)
    private int sectionOrder;

    @Column(name = "skill_key", nullable = false, length = 160)
    private String skillKey;

    @Column(name = "skill_name", nullable = false, length = 200)
    private String skillName;

    @Column(name = "cleared", nullable = false)
    private boolean cleared;

    protected Section() {}

    public Section(Subject subject, int sectionOrder, String skillKey, String skillName) {
        this.subject = subject;
        this.sectionOrder = sectionOrder;
        this.skillKey = skillKey;
        this.skillName = skillName;
    }

    public UUID getId() { return id; }
    public Subject getSubject() { return subject; }
    public int getSectionOrder() { return sectionOrder; }
    public String getSkillKey() { return skillKey; }
    public String getSkillName() { return skillName; }
    public boolean isCleared() { return cleared; }

    public void markCleared() { this.cleared = true; }

    public void renameSkill(String skillKey, String skillName) {
        this.skillKey = skillKey;
        this.skillName = skillName;
    }
}
