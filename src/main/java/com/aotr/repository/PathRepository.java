package com.aotr.repository;

import com.aotr.entity.Path;
import com.aotr.entity.PathCode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface PathRepository extends JpaRepository<Path, UUID> {
    Optional<Path> findByCode(PathCode code);
}
