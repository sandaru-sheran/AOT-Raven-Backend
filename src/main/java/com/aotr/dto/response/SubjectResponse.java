package com.aotr.dto.response;

import com.aotr.entity.Subject;
import com.aotr.entity.SubjectPathPlacement;
import java.util.UUID;

public record SubjectResponse(UUID id, UUID pathId, String name, String fusion,
                              String difficulty, Integer studyHours, SubjectPathPlacement pathPlacement) {
    public static SubjectResponse from(Subject subject) {
        return new SubjectResponse(subject.getId(), subject.getPath().getId(), subject.getName(),
                subject.getFusion(), subject.getDifficulty(), subject.getStudyHours(), subject.getPathPlacement());
    }
}
