package com.aotr.repository;

import com.aotr.entity.SourceEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SourceEntryRepository extends JpaRepository<SourceEntry, UUID> {
    java.util.List<SourceEntry> findAllBySourcePackId(UUID sourcePackId);
}
