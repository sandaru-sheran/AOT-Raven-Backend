package com.aotr.repository;

import com.aotr.entity.StoredPrompt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface StoredPromptRepository extends JpaRepository<StoredPrompt, UUID> {
    Optional<StoredPrompt> findTopBySectionIdOrderByVersionDesc(UUID sectionId);
}
