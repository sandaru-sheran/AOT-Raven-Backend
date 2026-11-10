package com.aotr.repository;
import com.aotr.entity.RavenCoreOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface RavenCoreOperationRepository extends JpaRepository<RavenCoreOperation, UUID> {
    Optional<RavenCoreOperation> findByOwnerId(UUID ownerId);
}
