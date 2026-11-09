package com.aotr.repository;

import com.aotr.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SectionRepository extends JpaRepository<Section, UUID> {
    List<Section> findAllBySubjectIdOrderBySectionOrder(UUID subjectId);

    java.util.Optional<Section> findByIdAndSubjectOwnerId(UUID id, UUID ownerId);
}
