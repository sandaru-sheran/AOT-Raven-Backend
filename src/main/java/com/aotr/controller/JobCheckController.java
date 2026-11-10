package com.aotr.controller;

import com.aotr.dto.request.JobCheckRequest;
import com.aotr.dto.response.JobCheckResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.JobCheckService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/job-check")
public class JobCheckController {
    private final JobCheckService service;
    private final OwnershipAuthorizationService ownership;
    public JobCheckController(JobCheckService service, OwnershipAuthorizationService ownership) {
        this.service = service; this.ownership = ownership;
    }
    @GetMapping("/latest")
    org.springframework.http.ResponseEntity<JobCheckResponse> latest(Authentication authentication) {
        return service.latest(ownership.requireUser(authentication))
                .map(org.springframework.http.ResponseEntity::ok)
                .orElseGet(() -> org.springframework.http.ResponseEntity.noContent().build());
    }
    @PostMapping
    JobCheckResponse check(Authentication authentication, @Valid @RequestBody JobCheckRequest request) {
        UUID ownerId = ownership.requireUser(authentication);
        return service.check(ownerId, request);
    }
}
