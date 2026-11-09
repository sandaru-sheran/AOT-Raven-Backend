package com.aotr;

import com.aotr.entity.PathCode;
import com.aotr.repository.SectionRepository;
import com.aotr.repository.SourcePackRepository;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class CurriculumPersistenceContractTest {
    @Test
    void definesExactlyFourPermanentPathCodes() {
        assertThat(PathCode.values()).containsExactly(
                PathCode.AI, PathCode.CYBER_SECURITY, PathCode.NETWORKING,
                PathCode.SOFTWARE_ENGINEERING);
    }

    @Test
    void repositoriesExposeDynamicOrderingAndPackRevisionQueries() throws Exception {
        assertThat(SectionRepository.class.getMethod(
                "findAllBySubjectIdOrderBySectionOrder", java.util.UUID.class)).isNotNull();
        assertThat(SourcePackRepository.class.getMethod(
                "findAllBySectionIdOrderByRevisionDesc", java.util.UUID.class)).isNotNull();
        String migration = Files.readString(Path.of(
                "src", "main", "resources", "db", "migration", "V3__curriculum_tables.sql"));
        assertThat(migration).contains(
                "uq_section_subject_order", "uq_source_entry_pack_source_id",
                "INSERT INTO learning_path", "ON DELETE RESTRICT");
    }
}
