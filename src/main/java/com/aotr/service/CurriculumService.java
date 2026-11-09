package com.aotr.service;

import com.aotr.dto.request.SectionRequest;
import com.aotr.dto.request.SubjectRequest;
import com.aotr.dto.response.PathResponse;
import com.aotr.dto.response.SectionResponse;
import com.aotr.dto.response.SubjectResponse;

import java.util.List;
import java.util.UUID;

public interface CurriculumService {
    List<PathResponse> listPaths();
    List<SubjectResponse> listSubjects(UUID ownerId);
    SubjectResponse createSubject(UUID ownerId, String pathCode, SubjectRequest request);
    SubjectResponse updateSubject(UUID ownerId, UUID subjectId, SubjectRequest request);
    List<SectionResponse> listSections(UUID ownerId, UUID subjectId);
    SectionResponse createSection(UUID ownerId, UUID subjectId, SectionRequest request);
    SectionResponse updateSection(UUID ownerId, UUID sectionId, SectionRequest request);
}
