package com.aotr.dto.response;

import com.aotr.entity.Section;
import java.util.UUID;

public record SectionResponse(UUID id, UUID subjectId, int sectionOrder, String skillKey,
                              String skillName, boolean cleared) {
    public static SectionResponse from(Section section) {
        return new SectionResponse(section.getId(), section.getSubject().getId(),
                section.getSectionOrder(), section.getSkillKey(), section.getSkillName(),
                section.isCleared());
    }
}
