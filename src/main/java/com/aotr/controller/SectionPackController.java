package com.aotr.controller;

import com.aotr.dto.request.SectionPackImportRequest;
import com.aotr.dto.response.SourcePackResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.SectionPackService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sections")
public class SectionPackController {
    private final SectionPackService packs;
    private final OwnershipAuthorizationService ownership;

    public SectionPackController(SectionPackService packs, OwnershipAuthorizationService ownership) {
        this.packs = packs;
        this.ownership = ownership;
    }

    @GetMapping("/{sectionId}/packs")
    java.util.List<SourcePackResponse> list(Authentication authentication, @PathVariable UUID sectionId) {
        return packs.list(ownership.requireUser(authentication), sectionId);
    }

    @PostMapping("/{sectionId}/packs/import")
    SourcePackResponse importPack(Authentication authentication, @PathVariable UUID sectionId,
                                  @Valid @RequestBody SectionPackImportRequest request) {
        return packs.importPack(ownership.requireUser(authentication), sectionId, request.content());
    }
}
