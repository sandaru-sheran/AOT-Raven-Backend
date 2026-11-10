package com.aotr.repository;

import com.aotr.entity.CareerSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CareerSkillRepository extends JpaRepository<CareerSkill, UUID> {
    List<CareerSkill> findAllByUserIdAndVerifiedTrue(UUID userId);

    java.util.Optional<CareerSkill> findByIdAndUserId(UUID id, UUID userId);

    java.util.Optional<CareerSkill> findByUserIdAndSectionId(UUID userId, UUID sectionId);
}
