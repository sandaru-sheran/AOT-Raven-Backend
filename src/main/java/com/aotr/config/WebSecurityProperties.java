package com.aotr.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties("aotr.web")
public class WebSecurityProperties {

    private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:4200"));
    private int requestsPerMinute = 60;
    private int authenticationRequestsPerMinute = 10;

    public List<String> getAllowedOrigins() {
        return allowedOrigins;
    }

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    public int getRequestsPerMinute() {
        return requestsPerMinute;
    }

    public void setRequestsPerMinute(int requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }

    public int getAuthenticationRequestsPerMinute() {
        return authenticationRequestsPerMinute;
    }

    public void setAuthenticationRequestsPerMinute(int authenticationRequestsPerMinute) {
        this.authenticationRequestsPerMinute = authenticationRequestsPerMinute;
    }
}
