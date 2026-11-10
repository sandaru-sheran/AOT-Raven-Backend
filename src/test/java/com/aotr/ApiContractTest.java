package com.aotr;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ApiContractTest {

    @Test
    void versionedContractDocumentsEveryControllerSurface() throws Exception {
        String contract = Files.readString(Path.of("..", "docs", "API_SPECIFICATION.md"));

        assertThat(contract).contains(
                "## Versioned local REST contract (API-001)",
                "/api/v1/auth/register",
                "/api/v1/curriculum/paths",
                "/api/v1/sections/{sectionId}/packs/import",
                "/api/v1/sections/{sectionId}/quiz",
                "/api/v1/sections/{sectionId}/proof",
                "/api/v1/verifications/{verificationId}/reflection",
                "/api/v1/career-sheet/skills",
                "/api/v1/certificates",
                "/api/v1/job-check",
                "/api/v1/encounters/due",
                "/api/v1/subjects/{subjectId}/semi-final",
                "/api/v1/raven-core",
                "CLEARED_PENDING_REFLECTION",
                "VERIFIED_AND_SYNCED");
    }
}
