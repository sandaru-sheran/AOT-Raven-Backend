package com.aotr.repository;
import com.aotr.entity.TokenUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface TokenUsageRecordRepository extends JpaRepository<TokenUsageRecord, UUID> {
    long countByUserId(UUID userId);
}
