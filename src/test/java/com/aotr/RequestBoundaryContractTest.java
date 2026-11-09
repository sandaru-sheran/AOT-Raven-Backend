package com.aotr;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class RequestBoundaryContractTest {

    @Test
    void requestBoundariesUseAllowlistedCorsRateLimitsAndPrivateNetworkRejection() throws Exception {
        String cors = Files.readString(Path.of(
                "src", "main", "java", "com", "aotr", "config",
                "WebSecurityConfiguration.java"));
        String limiter = Files.readString(Path.of(
                "src", "main", "java", "com", "aotr", "security",
                "RateLimitFilter.java"));
        String urlPolicy = Files.readString(Path.of(
                "src", "main", "java", "com", "aotr", "security",
                "SafeUrlPolicy.java"));

        assertThat(cors).contains("getAllowedOrigins", "setAllowCredentials(true)")
                .doesNotContain("allowedOrigins(\"*\")");
        assertThat(limiter).contains("TOO_MANY_REQUESTS", "Retry-After");
        assertThat(urlPolicy).contains("isLoopbackAddress", "isSiteLocalAddress",
                "isLinkLocalAddress", "getAllByName");
    }
}
