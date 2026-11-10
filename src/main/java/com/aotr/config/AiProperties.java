package com.aotr.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("aotr.ai")
public class AiProperties {
    private String provider = "azure";

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        if (provider == null || !"azure".equalsIgnoreCase(provider)) {
            throw new IllegalArgumentException("Only the Azure AI provider is enabled");
        }
        this.provider = provider.toLowerCase(java.util.Locale.ROOT);
    }
}
