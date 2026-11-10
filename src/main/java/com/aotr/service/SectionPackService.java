package com.aotr.service;

import com.aotr.dto.response.SourcePackResponse;
import com.aotr.entity.Section;
import com.aotr.entity.SourceEntry;
import com.aotr.entity.SourcePack;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.SectionRepository;
import com.aotr.repository.SourceEntryRepository;
import com.aotr.repository.SourcePackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

@Service
public class SectionPackService {
    private final SectionRepository sections;
    private final SourcePackRepository packs;
    private final SourceEntryRepository entries;
    private final SectionPackParser parser;

    public SectionPackService(SectionRepository sections, SourcePackRepository packs,
                              SourceEntryRepository entries, SectionPackParser parser) {
        this.sections = sections;
        this.packs = packs;
        this.entries = entries;
        this.parser = parser;
    }

    @Transactional
    public SourcePackResponse importPack(UUID ownerId, UUID sectionId, String content) {
        Section section = sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        SectionPackParser.ParsedSectionPack parsed = parser.parse(content);
        int revision = packs.findAllBySectionIdOrderByRevisionDesc(sectionId).stream()
                .mapToInt(SourcePack::getRevision).max().orElse(0) + 1;
        SourcePack pack = packs.save(new SourcePack(section, revision, content));
        for (SectionPackParser.Source source : parsed.sources()) {
            entries.save(new SourceEntry(pack, source.sourceId(), source.title(), source.url()));
        }
        return SourcePackResponse.from(pack);
    }

    @Transactional(readOnly = true)
    public List<SourcePackResponse> list(UUID ownerId, UUID sectionId) {
        sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        return packs.findAllBySectionIdOrderByRevisionDesc(sectionId).stream()
                .map(SourcePackResponse::from).toList();
    }
}
