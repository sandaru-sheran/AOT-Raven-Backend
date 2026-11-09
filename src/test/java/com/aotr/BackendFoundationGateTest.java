package com.aotr;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class BackendFoundationGateTest {

    @Test
    void buildDoesNotDeclareUnapprovedProviderArtifacts() throws Exception {
        String pom = Files.readString(Path.of("pom.xml")).toLowerCase();

        assertThat(pom).doesNotContain("qwen", "lm-studio", "spring-ai", "langchain");
    }

    @Test
    void foundationSourceAndConfigurationArePresent() {
        assertThat(Files.isRegularFile(Path.of(
                "src", "main", "java", "com", "aotr", "AotrApplication.java"))).isTrue();
        assertThat(Files.isRegularFile(Path.of(
                "src", "main", "java", "com", "aotr", "controller", "HealthController.java"))).isTrue();
        assertThat(Files.isRegularFile(Path.of("src", "main", "resources", "application.yml"))).isTrue();
    }
}
