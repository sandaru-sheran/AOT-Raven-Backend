package com.aotr;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BackendPackageStructureTest {

    private static final String[] REQUIRED_PACKAGES = {
            "config",
            "security",
            "entity",
            "repository",
            "dto.request",
            "dto.response",
            "mapper",
            "service",
            "service.impl",
            "controller",
            "client",
            "client.ai",
            "scheduler",
            "exception"
    };

    @Test
    void requiredBackendPackagesAreAvailable() {
        for (String packageName : REQUIRED_PACKAGES) {
            Path packageInfo = Path.of("src", "main", "java", "com", "aotr");
            for (String segment : packageName.split("\\.")) {
                packageInfo = packageInfo.resolve(segment);
            }
            packageInfo = packageInfo.resolve("package-info.java");
            assertTrue(Files.isRegularFile(packageInfo),
                    "Missing backend package boundary: " + packageInfo);
        }
    }
}
