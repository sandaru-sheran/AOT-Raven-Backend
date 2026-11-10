package com.aotr.controller;

import com.aotr.dto.request.ProofRequest;
import com.aotr.dto.response.VerificationResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.ProofVerificationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sections")
public class ProofVerificationController {
    private final ProofVerificationService proofs;
    private final OwnershipAuthorizationService ownership;

    public ProofVerificationController(ProofVerificationService proofs,
                                       OwnershipAuthorizationService ownership) {
        this.proofs = proofs;
        this.ownership = ownership;
    }

    @GetMapping("/{sectionId}/proof")
    VerificationResponse get(Authentication authentication, @PathVariable UUID sectionId) {
        return proofs.get(ownership.requireUser(authentication), sectionId);
    }

    @PostMapping("/{sectionId}/proof")
    VerificationResponse checkProof(Authentication authentication, @PathVariable UUID sectionId,
                                    @Valid @RequestBody ProofRequest request) {
        return proofs.checkProof(ownership.requireUser(authentication), sectionId, request);
    }
}
