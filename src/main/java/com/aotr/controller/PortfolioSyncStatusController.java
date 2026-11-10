package com.aotr.controller;

import com.aotr.dto.response.PortfolioSyncStatusResponse;
import com.aotr.repository.PortfolioSyncOutboxRepository;
import com.aotr.security.OwnershipAuthorizationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/v1/portfolio-sync/status")
public class PortfolioSyncStatusController {
    private final PortfolioSyncOutboxRepository outbox;
    private final OwnershipAuthorizationService ownership;

    public PortfolioSyncStatusController(PortfolioSyncOutboxRepository outbox,
                                         OwnershipAuthorizationService ownership) {
        this.outbox = outbox;
        this.ownership = ownership;
    }

    @GetMapping
    List<PortfolioSyncStatusResponse> list(Authentication authentication) {
        return outbox.findAllByUserId(ownership.requireUser(authentication)).stream()
                .map(PortfolioSyncStatusResponse::from).toList();
    }
}