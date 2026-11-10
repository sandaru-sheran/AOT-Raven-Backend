package com.aotr.repository;
import com.aotr.entity.RavenCorePackProvenance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RavenCorePackProvenanceRepository extends JpaRepository<RavenCorePackProvenance, UUID> {
    List<RavenCorePackProvenance> findAllByOperationId(UUID operationId);
}
