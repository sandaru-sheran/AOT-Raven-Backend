package com.aotr;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigurationContractTest {
    @Test
    void securityConfigurationUsesStatelessProtectedDefaults() throws Exception {
        String source = Files.readString(Path.of(
                "src", "main", "java", "com", "aotr", "security",
                "SecurityConfiguration.java"));
        assertThat(source).contains("STATELESS", "anyRequest().authenticated()",
                "MacAlgorithm.HS256", "must contain at least 256 bits",
                "requestMatchers(\"/api/v1/health\", \"/api/v1/auth/**\").permitAll()");
    }
}
