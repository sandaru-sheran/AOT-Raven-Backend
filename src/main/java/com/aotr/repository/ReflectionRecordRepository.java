package com.aotr.repository;

import com.aotr.entity.ReflectionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ReflectionRecordRepository extends JpaRepository<ReflectionRecord, UUID> {
    Optional<ReflectionRecord> findByVerificationId(UUID verificationId);
}
