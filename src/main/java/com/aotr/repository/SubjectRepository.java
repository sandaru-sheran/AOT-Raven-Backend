package com.aotr.repository;

import com.aotr.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SubjectRepository extends JpaRepository<Subject, UUID> {
    List<Subject> findAllByOwnerIdOrderByName(UUID ownerId);

    java.util.Optional<Subject> findByIdAndOwnerId(UUID id, UUID ownerId);
}
