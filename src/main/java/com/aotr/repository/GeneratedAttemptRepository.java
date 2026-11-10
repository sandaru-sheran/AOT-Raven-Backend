package com.aotr.repository;

import com.aotr.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface GeneratedAttemptRepository extends JpaRepository<GeneratedAttempt, UUID> {
    Optional<GeneratedAttempt> findByIdAndSectionSubjectOwnerId(UUID id, UUID ownerId);
    boolean existsBySectionIdAndTypeAndState(UUID sectionId, GeneratedAttemptType type,
                                              GeneratedAttemptState state);
    java.util.List<GeneratedAttempt> findAllBySectionIdAndSectionSubjectOwnerIdOrderByCreatedAtDesc(UUID sectionId, UUID ownerId);
}
