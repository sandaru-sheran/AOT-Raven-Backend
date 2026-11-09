package com.aotr;

import com.aotr.entity.CertificateState;
import com.aotr.entity.VerificationState;
import com.aotr.repository.VerificationRecordRepository;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class VerificationPersistenceContractTest {
    @Test
    void keepsPendingAndSyncedProofStatesDistinct() {
        assertThat(VerificationState.values()).containsExactly(
                VerificationState.CLEARED_PENDING_REFLECTION,
                VerificationState.VERIFIED_AND_SYNCED);
        assertThat(CertificateState.values()).containsExactly(
                CertificateState.PENDING, CertificateState.VERIFIED, CertificateState.REVOKED);
    }

    @Test
    void migrationConstrainsReflectionAndPreservesVerifiedRecords() throws Exception {
        assertThat(VerificationRecordRepository.class.getMethod(
                "findBySectionId", java.util.UUID.class)).isNotNull();
        String migration = Files.readString(Path.of(
                "src", "main", "resources", "db", "migration",
                "V4__verification_career_certificate_tables.sql"));
        assertThat(migration).contains(
                "uq_reflection_verification", "uq_career_skill_user_section",
                "uq_certificate_user_fingerprint", "ON DELETE RESTRICT");
    }
}
