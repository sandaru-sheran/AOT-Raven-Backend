package com.aotr.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties("aotr.ai.azure")
public class AzureProperties {

    private boolean enabled;
    private String endpoint;
    private String deployment;
    private String apiMode = "responses";
    private Duration connectTimeout = Duration.ofSeconds(5);
    private Duration readTimeout = Duration.ofSeconds(30);
    private Duration standardTaskTimeout = Duration.ofMinutes(15);
    private Duration complexTaskTimeout = Duration.ofMinutes(60);
    private int maximumRetries = 1;
    private int maximumOutputTokens = 4096;
    private String activeDeployment;
    private Map<String, AzureDeploymentProperties> deployments = new LinkedHashMap<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getDeployment() {
        return deployment;
    }

    public void setDeployment(String deployment) {
        this.deployment = deployment;
    }

    public String getApiMode() {
        return apiMode;
    }

    public void setApiMode(String apiMode) {
        this.apiMode = apiMode;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }

    public Duration getStandardTaskTimeout() {
        return standardTaskTimeout;
    }

    public void setStandardTaskTimeout(Duration standardTaskTimeout) {
        this.standardTaskTimeout = standardTaskTimeout;
    }

    public Duration getComplexTaskTimeout() {
        return complexTaskTimeout;
    }

    public void setComplexTaskTimeout(Duration complexTaskTimeout) {
        this.complexTaskTimeout = complexTaskTimeout;
    }

    public int getMaximumRetries() {
        return maximumRetries;
    }

    public void setMaximumRetries(int maximumRetries) {
        this.maximumRetries = maximumRetries;
    }

    public int getMaximumOutputTokens() {
        return maximumOutputTokens;
    }

    public void setMaximumOutputTokens(int maximumOutputTokens) {
        this.maximumOutputTokens = maximumOutputTokens;
    }

    public String getActiveDeployment() {
        return activeDeployment;
    }

    public void setActiveDeployment(String activeDeployment) {
        this.activeDeployment = activeDeployment;
    }

    public Map<String, AzureDeploymentProperties> getDeployments() {
        return deployments;
    }

    public void setDeployments(Map<String, AzureDeploymentProperties> deployments) {
        this.deployments = deployments == null ? new LinkedHashMap<>() : new LinkedHashMap<>(deployments);
    }

    public AzureDeploymentProperties getActiveDeploymentProperties() {
        if (activeDeployment == null || activeDeployment.isBlank()) {
            return null;
        }
        return deployments.get(activeDeployment);
    }
}
