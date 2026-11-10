package com.aotr.repository;
import com.aotr.entity.JobCheckRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
public interface JobCheckRecordRepository extends JpaRepository<JobCheckRecord, UUID> {
    Optional<JobCheckRecord> findTopByUserIdOrderByCheckedAtDesc(UUID userId);
    boolean existsByUserIdAndCheckedAtAfter(UUID userId, Instant cutoff);

    Optional<JobCheckRecord> findByIdAndUserId(UUID id, UUID userId);
    Optional<JobCheckRecord> findTopByUserIdAndStatusOrderByCheckedAtDesc(UUID userId,
                                                                            com.aotr.entity.JobCheckStatus status);
}
