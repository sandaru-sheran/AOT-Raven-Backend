package com.aotr;

import com.aotr.entity.PathCode;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseGateContractTest {
    private static final Path MIGRATION_ROOT = Path.of(
            "src", "main", "resources", "db", "migration");

    @Test
    void migrationsAreVersionedAndRebuildableInOrder() throws Exception {
        List<String> migrations;
        try (var files = Files.list(MIGRATION_ROOT)) {
            migrations = files.map(path -> path.getFileName().toString())
                    .filter(name -> name.matches("V\\d+__.+\\.sql"))
                    .sorted((left, right) -> Integer.compare(version(left), version(right)))
                    .toList();
        }

        assertThat(migrations).isNotEmpty();
        assertThat(migrations).startsWith(
                "V1__schema_management_baseline.sql",
                "V2__identity_tables.sql",
                "V3__curriculum_tables.sql",
                "V4__verification_career_certificate_tables.sql",
                "V5__operations_and_audit_tables.sql");
        for (String migration : migrations) {
            assertThat(Files.size(MIGRATION_ROOT.resolve(migration))).isGreaterThan(0);
        }
    }

    @Test
    void baselineSeedsExactlyTheFourPermanentPaths() throws Exception {
        String migration = Files.readString(
                MIGRATION_ROOT.resolve("V3__curriculum_tables.sql"));
        for (PathCode code : PathCode.values()) {
            assertThat(migration).contains("'" + code.name() + "',");
        }
        assertThat(PathCode.values()).hasSize(4);
    }

    @Test
    void destructiveDomainForeignKeysRestrictDeletion() throws Exception {
        for (String migrationName : List.of(
                "V2__identity_tables.sql",
                "V3__curriculum_tables.sql",
                "V4__verification_career_certificate_tables.sql",
                "V5__operations_and_audit_tables.sql")) {
            String migration = Files.readString(MIGRATION_ROOT.resolve(migrationName));
            assertThat(migration).contains("ON DELETE RESTRICT");
        }
    }

    private static int version(String filename) {
        return Integer.parseInt(filename.substring(1, filename.indexOf("__")));
    }
}
