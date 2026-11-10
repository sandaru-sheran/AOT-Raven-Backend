package com.aotr.repository;

import com.aotr.entity.AudioVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface AudioVerificationRepository extends JpaRepository<AudioVerification, UUID> {
    Optional<AudioVerification> findBySectionIdAndSectionSubjectOwnerId(UUID sectionId, UUID ownerId);
}
