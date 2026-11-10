package com.aotr.controller;

import com.aotr.dto.response.EncounterResponse;
import com.aotr.entity.EncounterState;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.EncounterService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/encounters")
public class EncounterController {
    private final EncounterService encounters;
    private final OwnershipAuthorizationService ownership;

    public EncounterController(EncounterService encounters,
                               OwnershipAuthorizationService ownership) {
        this.encounters = encounters;
        this.ownership = ownership;
    }

    @GetMapping("/due")
    List<EncounterResponse> due(Authentication authentication) {
        return encounters.due(ownership.requireUser(authentication));
    }

    @PostMapping("/{encounterId}/{state}")
    EncounterResponse changeState(Authentication authentication, @PathVariable UUID encounterId,
                                  @PathVariable EncounterState state) {
        return encounters.changeState(ownership.requireUser(authentication), encounterId, state);
    }
}
