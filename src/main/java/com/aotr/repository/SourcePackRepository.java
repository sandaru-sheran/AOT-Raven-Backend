package com.aotr.repository;

import com.aotr.entity.SourcePack;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SourcePackRepository extends JpaRepository<SourcePack, UUID> {
    List<SourcePack> findAllBySectionIdOrderByRevisionDesc(UUID sectionId);
}
