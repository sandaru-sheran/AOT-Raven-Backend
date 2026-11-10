package com.aotr.repository;
import com.aotr.entity.RavenCorePhaseEvidence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RavenCorePhaseEvidenceRepository extends JpaRepository<RavenCorePhaseEvidence, UUID> {
    Optional<RavenCorePhaseEvidence> findByOperationIdAndPhase(UUID id, com.aotr.entity.SemiFinalPhase phase);
    List<RavenCorePhaseEvidence> findAllByOperationId(UUID id);
}
