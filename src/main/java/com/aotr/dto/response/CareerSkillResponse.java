package com.aotr.dto.response;

import com.aotr.entity.CareerSkill;
import java.time.Instant;
import java.util.UUID;

public record CareerSkillResponse(UUID id, UUID sectionId, String skillName, String path,
                                  boolean verified, boolean lockedBaseline, Instant verifiedAt) {
    public static CareerSkillResponse from(CareerSkill skill) {
        return new CareerSkillResponse(skill.getId(), skill.getSection().getId(),
                skill.getSection().getSkillName(),
                skill.getSection().getSubject().getPath().getCode().name(),
                skill.isVerified(), skill.isLockedBaseline(), skill.getVerifiedAt());
    }
}
