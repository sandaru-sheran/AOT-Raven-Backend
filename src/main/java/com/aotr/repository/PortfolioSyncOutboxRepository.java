package com.aotr.repository;
import com.aotr.entity.PortfolioSyncOutbox;
import com.aotr.entity.OutboxState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public interface PortfolioSyncOutboxRepository extends JpaRepository<PortfolioSyncOutbox, UUID> {
    List<PortfolioSyncOutbox> findAllByUserId(UUID userId);
    List<PortfolioSyncOutbox> findAllByStateAndNextAttemptAtBefore(OutboxState state, Instant now);

    java.util.Optional<PortfolioSyncOutbox> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
