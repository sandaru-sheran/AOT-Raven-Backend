package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "source_pack", uniqueConstraints = @UniqueConstraint(
        name = "uq_source_pack_section_revision", columnNames = {"section_id", "revision"}))
public class SourcePack {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Column(name = "revision", nullable = false)
    private int revision;

    @Column(name = "retired", nullable = false)
    private boolean retired;

    @Column(name = "content", nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    protected SourcePack() {}

    public SourcePack(Section section, int revision, String content) {
        this.section = section;
        this.revision = revision;
        this.content = content;
    }

    public UUID getId() { return id; }
    public Section getSection() { return section; }
    public int getRevision() { return revision; }
    public boolean isRetired() { return retired; }
    public String getContent() { return content; }

    public void retire() { this.retired = true; }
}
