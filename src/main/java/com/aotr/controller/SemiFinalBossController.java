package com.aotr.controller;

import com.aotr.dto.request.SemiFinalPhaseEvidenceRequest;
import com.aotr.dto.response.SemiFinalResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.SemiFinalBossService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/subjects/{subjectId}/semi-final")
public class SemiFinalBossController {
    private final SemiFinalBossService service;
    private final OwnershipAuthorizationService ownership;

    public SemiFinalBossController(SemiFinalBossService service,
                                   OwnershipAuthorizationService ownership) {
        this.service = service;
        this.ownership = ownership;
    }

    @PostMapping
    SemiFinalResponse start(Authentication authentication, @PathVariable UUID subjectId) {
        return service.start(ownership.requireUser(authentication), subjectId);
    }

    @GetMapping
    SemiFinalResponse get(Authentication authentication, @PathVariable UUID subjectId) {
        return service.get(ownership.requireUser(authentication), subjectId);
    }

    @PutMapping("/phases")
    SemiFinalResponse phase(Authentication authentication, @PathVariable UUID subjectId,
                            @Valid @RequestBody SemiFinalPhaseEvidenceRequest request) {
        return service.addPhaseEvidence(ownership.requireUser(authentication), subjectId, request);
    }

    @PostMapping("/evaluate")
    SemiFinalResponse evaluate(Authentication authentication, @PathVariable UUID subjectId) {
        return service.evaluate(ownership.requireUser(authentication), subjectId);
    }
}
