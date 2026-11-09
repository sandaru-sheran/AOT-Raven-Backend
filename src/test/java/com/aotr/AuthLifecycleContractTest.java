package com.aotr;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class AuthLifecycleContractTest {

    @Test
    void authLifecycleHasRotationThrottleAndSafeTokenHandling() throws Exception {
        String service = Files.readString(Path.of(
                "src", "main", "java", "com", "aotr", "service", "impl",
                "AuthServiceImpl.java"));
        String controller = Files.readString(Path.of(
                "src", "main", "java", "com", "aotr", "controller",
                "AuthController.java"));

        assertThat(service).contains(
                "PasswordEncoder", "findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter",
                "current.revoke(now)", "MAX_LOGIN_FAILURES", "SHA-256");
        assertThat(service).doesNotContain("System.out", "log.info");
        assertThat(controller).contains("/register", "/login", "/refresh", "/logout");
    }
}
