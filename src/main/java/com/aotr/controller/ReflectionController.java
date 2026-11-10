package com.aotr.controller;

import com.aotr.dto.request.ReflectionRequest;
import com.aotr.dto.response.ReflectionResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.ReflectionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/verifications")
public class ReflectionController {
    private final ReflectionService reflections;
    private final OwnershipAuthorizationService ownership;

    public ReflectionController(ReflectionService reflections,
                                OwnershipAuthorizationService ownership) {
        this.reflections = reflections;
        this.ownership = ownership;
    }

    @GetMapping("/{verificationId}/reflection")
    ReflectionResponse get(Authentication authentication, @PathVariable UUID verificationId) {
        return reflections.get(ownership.requireUser(authentication), verificationId);
    }

    @PostMapping("/{verificationId}/reflection")
    ReflectionResponse submit(Authentication authentication, @PathVariable UUID verificationId,
                              @Valid @RequestBody ReflectionRequest request) {
        return reflections.submit(ownership.requireUser(authentication), verificationId, request.result());
    }
}
