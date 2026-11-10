package com.aotr.repository;

import com.aotr.entity.CertificateRecord;
import com.aotr.entity.CertificateState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CertificateRecordRepository extends JpaRepository<CertificateRecord, UUID> {
    java.util.List<CertificateRecord> findAllByUserId(UUID userId);
    List<CertificateRecord> findAllByUserIdAndState(UUID userId, CertificateState state);

    java.util.Optional<CertificateRecord> findByIdAndUserId(UUID id, UUID userId);
}
