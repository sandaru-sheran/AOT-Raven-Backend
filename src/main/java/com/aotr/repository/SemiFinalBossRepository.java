package com.aotr.repository;

import com.aotr.entity.SemiFinalBoss;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SemiFinalBossRepository extends JpaRepository<SemiFinalBoss, UUID> {
    Optional<SemiFinalBoss> findBySubjectId(UUID subjectId);
    Optional<SemiFinalBoss> findByIdAndSubjectOwnerId(UUID id, UUID ownerId);
}
