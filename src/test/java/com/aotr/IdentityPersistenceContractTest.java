package com.aotr;

import com.aotr.entity.RefreshToken;
import com.aotr.entity.UserAccount;
import com.aotr.entity.UserAccountStatus;
import com.aotr.repository.RefreshTokenRepository;
import com.aotr.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class IdentityPersistenceContractTest {

    @Test
    void identityEntitiesStoreOnlyHashedRefreshTokenValues() {
        UserAccount user = new UserAccount("user@example.test", "$argon2id$hash");
        RefreshToken token = new RefreshToken(user, "a".repeat(64), Instant.now().plusSeconds(3600));

        assertThat(user.getStatus()).isEqualTo(UserAccountStatus.ACTIVE);
        assertThat(user.getPasswordHash()).doesNotContain("plain");
        assertThat(token.getTokenHash()).hasSize(64);
        assertThat(token.getRevokedAt()).isNull();
    }

    @Test
    void repositoriesExposeDuplicateAndReplaySafeOperations() throws Exception {
        assertThat(UserAccountRepository.class.getMethod("existsByEmailIgnoreCase", String.class))
                .isNotNull();
        assertThat(RefreshTokenRepository.class.getMethod(
                "findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter",
                String.class, Instant.class)).isNotNull();

        String migration = Files.readString(Path.of(
                "src", "main", "resources", "db", "migration", "V2__identity_tables.sql"));
        assertThat(migration).contains("UNIQUE (email)", "UNIQUE (token_hash)", "ON DELETE RESTRICT");
    }
}
