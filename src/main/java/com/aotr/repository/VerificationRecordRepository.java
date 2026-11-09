package com.aotr.repository;

import com.aotr.entity.VerificationRecord;
import com.aotr.entity.VerificationState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface VerificationRecordRepository extends JpaRepository<VerificationRecord, UUID> {
    Optional<VerificationRecord> findBySectionId(UUID sectionId);
    long countByState(VerificationState state);
}
