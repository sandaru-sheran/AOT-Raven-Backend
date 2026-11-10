package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "raven_core_pack_provenance", uniqueConstraints = @UniqueConstraint(
        name = "uq_raven_core_pack", columnNames = {"operation_id", "source_pack_id"}))
public class RavenCorePackProvenance {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operation_id", nullable = false) private RavenCoreOperation operation;
    @Column(name = "source_pack_id", nullable = false) private UUID sourcePackId;
    @Column(name = "section_id", nullable = false) private UUID sectionId;
    @Column(name = "subject_id", nullable = false) private UUID subjectId;
    @Enumerated(EnumType.STRING) @Column(name = "path_code", nullable = false, length = 32) private PathCode pathCode;
    @Column(nullable = false) private int revision;
    @Column(name = "source_ids", nullable = false, length = 4000) private String sourceIds;
    @Column(name = "pack_content", nullable = false, columnDefinition = "LONGTEXT") private String packContent;
    protected RavenCorePackProvenance() {}
    public RavenCorePackProvenance(RavenCoreOperation op, SourcePack pack, String sourceIds) {
        operation = op; sourcePackId = pack.getId(); sectionId = pack.getSection().getId();
        subjectId = pack.getSection().getSubject().getId(); pathCode = pack.getSection().getSubject().getPath().getCode();
        revision = pack.getRevision(); this.sourceIds = sourceIds; packContent = pack.getContent();
    }
    public UUID getSourcePackId() { return sourcePackId; } public UUID getSectionId() { return sectionId; }
    public UUID getSubjectId() { return subjectId; } public PathCode getPathCode() { return pathCode; }
    public int getRevision() { return revision; } public String getSourceIds() { return sourceIds; }
    public String getPackContent() { return packContent; }
}
