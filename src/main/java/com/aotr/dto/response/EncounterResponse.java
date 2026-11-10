package com.aotr.dto.response;

import com.aotr.entity.RandomEncounter;
import java.time.Instant;
import java.util.UUID;

public record EncounterResponse(UUID id, UUID sectionId, String skillName, Instant dueAt, String state) {
    public static EncounterResponse from(RandomEncounter encounter) {
        return new EncounterResponse(encounter.getId(), encounter.getSection().getId(),
                encounter.getSection().getSkillName(), encounter.getDueAt(),
                encounter.getState().name());
    }
}
