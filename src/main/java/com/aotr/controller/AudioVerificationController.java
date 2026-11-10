package com.aotr.controller;

import com.aotr.dto.request.AudioVerificationRequest;
import com.aotr.dto.response.AudioVerificationResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.AudioVerificationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sections")
public class AudioVerificationController {
    private final AudioVerificationService service;
    private final OwnershipAuthorizationService ownership;

    public AudioVerificationController(AudioVerificationService service, OwnershipAuthorizationService ownership) {
        this.service = service;
        this.ownership = ownership;
    }

    @PostMapping("/{sectionId}/audio")
    AudioVerificationResponse verify(Authentication auth, @PathVariable UUID sectionId,
                                     @Valid @RequestBody AudioVerificationRequest request) {
        return service.verify(ownership.requireUser(auth), sectionId, request);
    }

    @GetMapping("/{sectionId}/audio")
    AudioVerificationResponse get(Authentication auth, @PathVariable UUID sectionId) {
        return service.get(ownership.requireUser(auth), sectionId);
    }

    @PostMapping("/{sectionId}/audio/penalty-lab")
    AudioVerificationResponse completePenaltyLab(Authentication auth, @PathVariable UUID sectionId) {
        return service.completePenaltyLab(ownership.requireUser(auth), sectionId);
    }
}
