package com.aotr.repository;
import com.aotr.entity.RandomEncounter;
import com.aotr.entity.EncounterState;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public interface RandomEncounterRepository extends JpaRepository<RandomEncounter, UUID> {
    List<RandomEncounter> findAllByStateAndDueAtBefore(EncounterState state, Instant now);

    List<RandomEncounter> findAllByUserIdAndStateAndDueAtBefore(
            UUID userId, EncounterState state, Instant now);
}
