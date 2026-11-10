package com.aotr.controller;
import com.aotr.dto.request.SemiFinalPhaseEvidenceRequest;
import com.aotr.dto.response.RavenCoreResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.RavenCoreService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/raven-core")
public class RavenCoreController {
    private final RavenCoreService service; private final OwnershipAuthorizationService ownership;
    public RavenCoreController(RavenCoreService service, OwnershipAuthorizationService ownership) {
        this.service=service; this.ownership=ownership;
    }
    @PostMapping public RavenCoreResponse start(Authentication a) { return service.start(ownership.requireUser(a)); }
    @GetMapping public RavenCoreResponse get(Authentication a) { return service.get(ownership.requireUser(a)); }
    @PutMapping("/phases") public RavenCoreResponse phase(Authentication a,@Valid @RequestBody SemiFinalPhaseEvidenceRequest r) {
        return service.addPhaseEvidence(ownership.requireUser(a),r);
    }
    @PostMapping("/evaluate") public RavenCoreResponse evaluate(Authentication a) { return service.evaluate(ownership.requireUser(a)); }
}
