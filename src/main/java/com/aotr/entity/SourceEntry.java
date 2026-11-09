package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "source_entry", uniqueConstraints = @UniqueConstraint(
        name = "uq_source_entry_pack_source_id", columnNames = {"source_pack_id", "source_id"}))
public class SourceEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_pack_id", nullable = false)
    private SourcePack sourcePack;

    @Column(name = "source_id", nullable = false, length = 80)
    private String sourceId;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    protected SourceEntry() {}

    public SourceEntry(SourcePack sourcePack, String sourceId, String title, String url) {
        this.sourcePack = sourcePack;
        this.sourceId = sourceId;
        this.title = title;
        this.url = url;
    }

    public UUID getId() { return id; }
    public SourcePack getSourcePack() { return sourcePack; }
    public String getSourceId() { return sourceId; }
    public String getTitle() { return title; }
    public String getUrl() { return url; }
}
