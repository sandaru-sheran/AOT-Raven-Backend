package com.aotr.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("aotr.outbound")
public class OutboundProperties {

    private int maximumResponseBytes = 1_048_576;
    private int maximumRedirects = 0;
    private Duration requestTimeout = Duration.ofSeconds(30);

    public int getMaximumResponseBytes() {
        return maximumResponseBytes;
    }

    public void setMaximumResponseBytes(int maximumResponseBytes) {
        this.maximumResponseBytes = maximumResponseBytes;
    }

    public int getMaximumRedirects() {
        return maximumRedirects;
    }

    public void setMaximumRedirects(int maximumRedirects) {
        this.maximumRedirects = maximumRedirects;
    }

    public Duration getRequestTimeout() {
        return requestTimeout;
    }

    public void setRequestTimeout(Duration requestTimeout) {
        this.requestTimeout = requestTimeout;
    }
}
