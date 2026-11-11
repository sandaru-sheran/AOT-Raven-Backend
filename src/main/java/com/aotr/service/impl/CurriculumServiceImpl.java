package com.aotr.service.impl;

import com.aotr.dto.request.SectionRequest;
import com.aotr.dto.request.SubjectRequest;
import com.aotr.dto.response.PathResponse;
import com.aotr.dto.response.SectionResponse;
import com.aotr.dto.response.SubjectResponse;
import com.aotr.entity.PathCode;
import com.aotr.entity.Section;
import com.aotr.entity.Subject;
import com.aotr.entity.UserAccount;
import com.aotr.exception.BusinessRuleException;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.PathRepository;
import com.aotr.repository.SectionRepository;
import com.aotr.repository.SubjectRepository;
import com.aotr.repository.UserAccountRepository;
import com.aotr.service.CurriculumService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CurriculumServiceImpl implements CurriculumService {
    private final PathRepository paths;
    private final SubjectRepository subjects;
    private final SectionRepository sections;
    private final UserAccountRepository users;

    public CurriculumServiceImpl(PathRepository paths, SubjectRepository subjects,
                                 SectionRepository sections, UserAccountRepository users) {
        this.paths = paths;
        this.subjects = subjects;
        this.sections = sections;
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PathResponse> listPaths() {
        return paths.findAll().stream()
                .sorted(java.util.Comparator.comparing(path -> path.getCode().name()))
                .map(PathResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectResponse> listSubjects(UUID ownerId) {
        return subjects.findAllByOwnerIdOrderByName(ownerId).stream()
                .map(SubjectResponse::from).toList();
    }

    @Override
    @Transactional
    public SubjectResponse createSubject(UUID ownerId, String pathCode, SubjectRequest request) {
        UserAccount owner = users.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        PathCode code = parsePathCode(pathCode);
        var path = paths.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Path not found"));
        Subject subject = new Subject(owner, path, normalize(request.name()));
        subject.updateMetadata(normalize(request.name()), normalizeOptional(request.fusion()),
                normalizeOptional(request.difficulty()), request.studyHours(), request.pathPlacement());
        return SubjectResponse.from(subjects.save(subject));
    }

    @Override
    @Transactional
    public SubjectResponse updateSubject(UUID ownerId, UUID subjectId, SubjectRequest request) {
        Subject subject = ownedSubject(ownerId, subjectId);
        subject.updateMetadata(normalize(request.name()), normalizeOptional(request.fusion()),
                normalizeOptional(request.difficulty()), request.studyHours(), request.pathPlacement());
        return SubjectResponse.from(subject);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionResponse> listSections(UUID ownerId, UUID subjectId) {
        ownedSubject(ownerId, subjectId);
        return sections.findAllBySubjectIdOrderBySectionOrder(subjectId).stream()
                .map(SectionResponse::from).toList();
    }

    @Override
    @Transactional
    public SectionResponse createSection(UUID ownerId, UUID subjectId, SectionRequest request) {
        Subject subject = ownedSubject(ownerId, subjectId);
        Section section = new Section(subject, request.sectionOrder(), normalize(request.skillKey()),
                normalize(request.skillName()));
        return SectionResponse.from(sections.save(section));
    }

    @Override
    @Transactional
    public SectionResponse updateSection(UUID ownerId, UUID sectionId, SectionRequest request) {
        Section section = sections.findByIdAndSubjectOwnerId(sectionId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        String skillKey = normalize(request.skillKey());
        String skillName = normalize(request.skillName());
        if (section.isCleared() && (!section.getSkillKey().equals(skillKey)
                || !section.getSkillName().equals(skillName)
                || section.getSectionOrder() != request.sectionOrder())) {
            throw new BusinessRuleException("Cleared Section identity cannot be changed");
        }
        if (!section.isCleared()) {
            section.renameSkill(skillKey, skillName);
        }
        return SectionResponse.from(section);
    }

    private Subject ownedSubject(UUID ownerId, UUID subjectId) {
        return subjects.findByIdAndOwnerId(subjectId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    private static PathCode parsePathCode(String value) {
        try {
            return PathCode.valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (RuntimeException exception) {
            throw new ResourceNotFoundException("Path not found");
        }
    }

    private static String normalize(String value) {
        return value.trim();
    }

    private static String normalizeOptional(String value) {
        return value == null ? null : value.trim();
    }
}
