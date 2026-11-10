package com.aotr.controller;

import com.aotr.dto.request.*;
import com.aotr.dto.response.GeneratedAttemptResponse;
import com.aotr.entity.GeneratedAttemptType;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.GeneratedAttemptService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sections")
public class GeneratedAttemptController {
    private final GeneratedAttemptService service;
    private final OwnershipAuthorizationService ownership;
    public GeneratedAttemptController(GeneratedAttemptService service, OwnershipAuthorizationService ownership) {
        this.service = service; this.ownership = ownership;
    }
    @GetMapping("/{sectionId}/attempts")
    java.util.List<GeneratedAttemptResponse> list(Authentication auth, @PathVariable UUID sectionId) {
        return service.list(ownership.requireUser(auth), sectionId);
    }
    @PostMapping("/{sectionId}/quiz")
    GeneratedAttemptResponse quiz(Authentication auth, @PathVariable UUID sectionId,
                                  @Valid @RequestBody(required = false) AttemptGenerationRequest request) {
        return service.generate(ownership.requireUser(auth), sectionId, GeneratedAttemptType.QUIZ, request);
    }
    @PostMapping("/{sectionId}/boss-fight")
    GeneratedAttemptResponse boss(Authentication auth, @PathVariable UUID sectionId,
                                  @Valid @RequestBody(required = false) AttemptGenerationRequest request) {
        return service.generate(ownership.requireUser(auth), sectionId, GeneratedAttemptType.BOSS_FIGHT, request);
    }
    @PostMapping("/attempts/{attemptId}/submit")
    GeneratedAttemptResponse submit(Authentication auth, @PathVariable UUID attemptId,
                                    @Valid @RequestBody AttemptSubmissionRequest request) {
        return service.submit(ownership.requireUser(auth), attemptId, request);
    }
}
