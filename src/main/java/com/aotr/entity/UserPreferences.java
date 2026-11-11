package com.aotr.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_preferences")
public class UserPreferences {

    @Id
    @UuidGenerator
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "char(36)")
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true, columnDefinition = "char(36)")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "execution_mode", nullable = false, length = 32)
    private ExecutionMode executionMode = ExecutionMode.EXTERNAL_CHATBOT_FREE;

    @Column(name = "currency", nullable = false, length = 8)
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(name = "input_mode", nullable = false, length = 16)
    private InputMode inputMode = InputMode.MOUSE_ENABLED;

    @Enumerated(EnumType.STRING)
    @Column(name = "speech_recognition", nullable = false, length = 9)
    private SpeechRecognition speechRecognition = SpeechRecognition.DISABLED;

    @Column(name = "background_effect", length = 10)
    private String backgroundEffect;

    @Column(name = "encounter_preference", length = 8)
    private String encounterPreference;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_provider_type", length = 16)
    private AiProviderType aiProviderType;

    @Column(name = "ai_base_url", length = 512)
    private String aiBaseUrl;

    @Column(name = "ai_api_key", length = 512)
    private String aiApiKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserPreferences() {
    }

    public UserPreferences(UUID userId) {
        this.userId = userId;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public ExecutionMode getExecutionMode() {
        return executionMode;
    }

    public void setExecutionMode(ExecutionMode executionMode) {
        this.executionMode = executionMode;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public InputMode getInputMode() {
        return inputMode;
    }

    public void setInputMode(InputMode inputMode) {
        this.inputMode = inputMode;
    }

    public SpeechRecognition getSpeechRecognition() {
        return speechRecognition;
    }

    public void setSpeechRecognition(SpeechRecognition speechRecognition) {
        this.speechRecognition = speechRecognition;
    }

    public String getBackgroundEffect() {
        return backgroundEffect;
    }

    public void setBackgroundEffect(String backgroundEffect) {
        this.backgroundEffect = backgroundEffect;
    }

    public String getEncounterPreference() {
        return encounterPreference;
    }

    public void setEncounterPreference(String encounterPreference) {
        this.encounterPreference = encounterPreference;
    }

    public AiProviderType getAiProviderType() {
        return aiProviderType;
    }

    public void setAiProviderType(AiProviderType aiProviderType) {
        this.aiProviderType = aiProviderType;
    }

    public String getAiBaseUrl() {
        return aiBaseUrl;
    }

    public void setAiBaseUrl(String aiBaseUrl) {
        this.aiBaseUrl = aiBaseUrl;
    }

    public String getAiApiKey() {
        return aiApiKey;
    }

    public void setAiApiKey(String aiApiKey) {
        this.aiApiKey = aiApiKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public enum ExecutionMode {
        EXTERNAL_CHATBOT_FREE, DIRECT_API
    }

    public enum InputMode {
        MOUSE_ENABLED, KEYBOARD_ONLY
    }

    public enum SpeechRecognition {
        ENABLED, DISABLED
    }

    public enum AiProviderType {
        AZURE_OPENAI, OPENAI_COMPATIBLE, LOCAL_LLM, ANTHROPIC, GEMINI
    }
}
