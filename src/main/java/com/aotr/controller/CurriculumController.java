package com.aotr.controller;

import com.aotr.dto.request.SectionRequest;
import com.aotr.dto.request.SubjectRequest;
import com.aotr.dto.response.PathResponse;
import com.aotr.dto.response.SectionResponse;
import com.aotr.dto.response.SubjectResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.CurriculumService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/curriculum")
public class CurriculumController {
    private final CurriculumService curriculum;
    private final OwnershipAuthorizationService ownership;

    public CurriculumController(CurriculumService curriculum,
                                OwnershipAuthorizationService ownership) {
        this.curriculum = curriculum;
        this.ownership = ownership;
    }

    @GetMapping("/paths")
    List<PathResponse> paths() {
        return curriculum.listPaths();
    }

    @GetMapping("/subjects")
    List<SubjectResponse> subjects(Authentication authentication) {
        return curriculum.listSubjects(ownership.requireUser(authentication));
    }

    @PostMapping("/subjects/{pathCode}")
    SubjectResponse createSubject(Authentication authentication, @PathVariable String pathCode,
                                  @Valid @RequestBody SubjectRequest request) {
        return curriculum.createSubject(ownership.requireUser(authentication), pathCode, request);
    }

    @PatchMapping("/subjects/{subjectId}")
    SubjectResponse updateSubject(Authentication authentication, @PathVariable UUID subjectId,
                                  @Valid @RequestBody SubjectRequest request) {
        return curriculum.updateSubject(ownership.requireUser(authentication), subjectId, request);
    }

    @GetMapping("/subjects/{subjectId}/sections")
    List<SectionResponse> sections(Authentication authentication, @PathVariable UUID subjectId) {
        return curriculum.listSections(ownership.requireUser(authentication), subjectId);
    }

    @PostMapping("/subjects/{subjectId}/sections")
    SectionResponse createSection(Authentication authentication, @PathVariable UUID subjectId,
                                  @Valid @RequestBody SectionRequest request) {
        return curriculum.createSection(ownership.requireUser(authentication), subjectId, request);
    }

    @PatchMapping("/sections/{sectionId}")
    SectionResponse updateSection(Authentication authentication, @PathVariable UUID sectionId,
                                  @Valid @RequestBody SectionRequest request) {
        return curriculum.updateSection(ownership.requireUser(authentication), sectionId, request);
    }
}
