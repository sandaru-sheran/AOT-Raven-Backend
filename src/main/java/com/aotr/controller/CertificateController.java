package com.aotr.controller;

import com.aotr.dto.request.CertificateSubmissionRequest;
import com.aotr.dto.response.CertificateResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.CertificateService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/certificates")
public class CertificateController {
    private final CertificateService certificates;
    private final OwnershipAuthorizationService ownership;

    public CertificateController(CertificateService certificates,
                                 OwnershipAuthorizationService ownership) {
        this.certificates = certificates;
        this.ownership = ownership;
    }

    @GetMapping
    List<CertificateResponse> verified(Authentication authentication) {
        return certificates.verified(ownership.requireUser(authentication));
    }

    @GetMapping("/evidence")
    List<CertificateResponse> all(Authentication authentication) {
        return certificates.all(ownership.requireUser(authentication));
    }

    @PostMapping
    CertificateResponse submit(Authentication authentication,
                               @Valid @RequestBody CertificateSubmissionRequest request) {
        return certificates.submit(ownership.requireUser(authentication), request);
    }

    @PostMapping("/{certificateId}/verify")
    CertificateResponse verify(Authentication authentication, @PathVariable UUID certificateId) {
        return certificates.verify(ownership.requireUser(authentication), certificateId);
    }

    @PostMapping("/{certificateId}/revoke")
    CertificateResponse revoke(Authentication authentication, @PathVariable UUID certificateId) {
        return certificates.revoke(ownership.requireUser(authentication), certificateId);
    }
}
