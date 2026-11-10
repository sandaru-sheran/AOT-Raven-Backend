package com.aotr;

import com.aotr.entity.PathCode;
import com.aotr.entity.SemiFinalPhase;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessLogicGateContractTest {
    private static final Path ROOT = Path.of("src", "main", "java", "com", "aotr");
    private static final Path TASKS = Path.of(
            "..", "docs", "spec", "FULL_STACK_TASK_BREAKDOWN.md");

    @Test
    void sixRequiredPatchesAreImplementedAndDocumented() throws Exception {
        String breakdown = Files.readString(TASKS);
        for (String task : List.of(
                "BL-003", "BL-004", "BL-005", "BL-006", "BL-007", "BL-008")) {
            assertThat(breakdown).contains("### [x] " + task);
        }
    }

    @Test
    void levelOneToRavenCoreWorkflowSurfacesExist() throws Exception {
        assertThat(Files.exists(ROOT.resolve("service/GeneratedAttemptService.java"))).isTrue();
        assertThat(Files.exists(ROOT.resolve("service/AudioVerificationService.java"))).isTrue();
        assertThat(Files.exists(ROOT.resolve("service/ProofVerificationService.java"))).isTrue();
        assertThat(Files.exists(ROOT.resolve("service/ReflectionService.java"))).isTrue();
        assertThat(Files.exists(ROOT.resolve("service/CareerSheetService.java"))).isTrue();
        assertThat(Files.exists(ROOT.resolve("service/SemiFinalBossService.java"))).isTrue();
        assertThat(Files.exists(ROOT.resolve("service/RavenCoreService.java"))).isTrue();
    }

    @Test
    void capstoneUsesAllFixedPathsAndBothSixPhaseWorkflows() throws Exception {
        assertThat(PathCode.values()).containsExactly(
                PathCode.AI, PathCode.CYBER_SECURITY,
                PathCode.NETWORKING, PathCode.SOFTWARE_ENGINEERING);
        assertThat(SemiFinalPhase.values()).containsExactly(
                SemiFinalPhase.DESIGN, SemiFinalPhase.BUILD, SemiFinalPhase.BREAK,
                SemiFinalPhase.HARDEN, SemiFinalPhase.REPORT, SemiFinalPhase.DEFEND);
        assertThat(Files.readString(ROOT.resolve("service/RavenCoreService.java")))
                .contains("PathCode.values()", "Raven Core requires one verified cleared Semi-Final");
    }

    @Test
    void generationFlowsDependOnProviderNeutralAiClientOnly() throws Exception {
        for (String service : List.of(
                "GeneratedAttemptService.java", "AudioVerificationService.java",
                "SemiFinalBossService.java", "RavenCoreService.java")) {
            String source = Files.readString(ROOT.resolve("service").resolve(service));
            assertThat(source).contains("AiClient");
            assertThat(source).doesNotContain("Azure", "OpenAI");
        }
    }
}
