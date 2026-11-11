package com.aotr.controller;

import com.aotr.dto.request.TestAiConfigRequest;
import com.aotr.dto.request.UpdateAiConfigRequest;
import com.aotr.dto.request.UpdateCurrencyRequest;
import com.aotr.dto.request.UpdateInputModeRequest;
import com.aotr.dto.request.UpdatePreferencesRequest;
import com.aotr.dto.response.PreferencesResponse;
import com.aotr.security.OwnershipAuthorizationService;
import com.aotr.service.PreferencesService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/prefs")
public class PreferencesController {
    private final PreferencesService preferencesService;
    private final OwnershipAuthorizationService ownership;

    public PreferencesController(PreferencesService preferencesService,
                                 OwnershipAuthorizationService ownership) {
        this.preferencesService = preferencesService;
        this.ownership = ownership;
    }

    @GetMapping
    public PreferencesResponse getPreferences(Authentication authentication) {
        return preferencesService.getPreferences(ownership.requireUser(authentication));
    }

    @PutMapping
    public void updatePreferences(Authentication authentication,
                                  @RequestBody UpdatePreferencesRequest request) {
        preferencesService.updatePreferences(ownership.requireUser(authentication), request);
    }

    @PutMapping("/currency")
    public void updateCurrency(Authentication authentication,
                               @RequestBody UpdateCurrencyRequest request) {
        preferencesService.updateCurrency(ownership.requireUser(authentication), request);
    }

    @PutMapping("/input-mode")
    public void updateInputMode(Authentication authentication,
                                @RequestBody UpdateInputModeRequest request) {
        preferencesService.updateInputMode(ownership.requireUser(authentication), request);
    }

    @PutMapping("/ai-config")
    public void updateAiConfig(Authentication authentication,
                               @RequestBody UpdateAiConfigRequest request) {
        preferencesService.updateAiConfig(ownership.requireUser(authentication), request);
    }

    @PostMapping("/ai-config/test")
    public void testAiConfig(Authentication authentication,
                             @RequestBody TestAiConfigRequest request) {
        preferencesService.testAiConfig(ownership.requireUser(authentication), request);
    }
}
