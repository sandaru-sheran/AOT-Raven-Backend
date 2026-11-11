package com.aotr.service;

import com.aotr.dto.request.TestAiConfigRequest;
import com.aotr.dto.request.UpdateAiConfigRequest;
import com.aotr.dto.request.UpdateCurrencyRequest;
import com.aotr.dto.request.UpdateInputModeRequest;
import com.aotr.dto.request.UpdatePreferencesRequest;
import com.aotr.dto.response.PreferencesResponse;
import com.aotr.entity.UserPreferences;
import com.aotr.entity.UserPreferences.AiProviderType;
import com.aotr.entity.UserPreferences.ExecutionMode;
import com.aotr.entity.UserPreferences.InputMode;
import com.aotr.entity.UserPreferences.SpeechRecognition;
import com.aotr.repository.UserPreferencesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PreferencesService {
    private final UserPreferencesRepository preferencesRepository;

    public PreferencesService(UserPreferencesRepository preferencesRepository) {
        this.preferencesRepository = preferencesRepository;
    }

    @Transactional(readOnly = true)
    public PreferencesResponse getPreferences(UUID userId) {
        UserPreferences prefs = findOrCreate(userId);
        return PreferencesResponse.from(prefs);
    }

    @Transactional
    public void updatePreferences(UUID userId, UpdatePreferencesRequest request) {
        UserPreferences prefs = findOrCreate(userId);
        if (request.executionMode() != null) {
            prefs.setExecutionMode(ExecutionMode.valueOf(request.executionMode()));
        }
        if (request.speechRecognition() != null) {
            prefs.setSpeechRecognition(SpeechRecognition.valueOf(request.speechRecognition()));
        }
        preferencesRepository.save(prefs);
    }

    @Transactional
    public void updateCurrency(UUID userId, UpdateCurrencyRequest request) {
        UserPreferences prefs = findOrCreate(userId);
        prefs.setCurrency(request.currency());
        preferencesRepository.save(prefs);
    }

    @Transactional
    public void updateInputMode(UUID userId, UpdateInputModeRequest request) {
        UserPreferences prefs = findOrCreate(userId);
        prefs.setInputMode(InputMode.valueOf(request.inputMode()));
        preferencesRepository.save(prefs);
    }

    @Transactional
    public void updateAiConfig(UUID userId, UpdateAiConfigRequest request) {
        UserPreferences prefs = findOrCreate(userId);
        if (request.providerType() != null) {
            prefs.setAiProviderType(AiProviderType.valueOf(request.providerType()));
        }
        prefs.setAiBaseUrl(request.baseUrl());
        prefs.setAiApiKey(request.apiKey());
        if (request.executionMode() != null) {
            prefs.setExecutionMode(ExecutionMode.valueOf(request.executionMode()));
        }
        preferencesRepository.save(prefs);
    }

    @Transactional
    public void testAiConfig(UUID userId, TestAiConfigRequest request) {
        // Placeholder: validate the AI config by attempting a lightweight connection check.
        // For now, we accept the request without error to satisfy the frontend contract.
        // The actual AI provider test will be implemented when the AI adapter layer supports it.
        if (request.providerType() == null || request.baseUrl() == null || request.apiKey() == null) {
            throw new IllegalArgumentException("providerType, baseUrl, and apiKey are required");
        }
    }

    private UserPreferences findOrCreate(UUID userId) {
        return preferencesRepository.findByUserId(userId).orElseGet(() -> {
            UserPreferences prefs = new UserPreferences(userId);
            return preferencesRepository.save(prefs);
        });
    }
}
