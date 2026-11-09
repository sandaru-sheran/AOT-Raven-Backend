package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "stored_prompt", uniqueConstraints = @UniqueConstraint(
        name = "uq_stored_prompt_section_version", columnNames = {"section_id", "version"}))
public class StoredPrompt {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "template", nullable = false, columnDefinition = "LONGTEXT")
    private String template;

    protected StoredPrompt() {}

    public StoredPrompt(Section section, int version, String template) {
        this.section = section;
        this.version = version;
        this.template = template;
    }

    public UUID getId() { return id; }
    public Section getSection() { return section; }
    public int getVersion() { return version; }
    public String getTemplate() { return template; }
}
