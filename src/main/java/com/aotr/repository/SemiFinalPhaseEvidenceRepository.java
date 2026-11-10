package com.aotr.repository;

import com.aotr.entity.SemiFinalPhase;
import com.aotr.entity.SemiFinalPhaseEvidence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SemiFinalPhaseEvidenceRepository extends JpaRepository<SemiFinalPhaseEvidence, UUID> {
    List<SemiFinalPhaseEvidence> findAllByBossId(UUID bossId);
    Optional<SemiFinalPhaseEvidence> findByBossIdAndPhase(UUID bossId, SemiFinalPhase phase);
}
