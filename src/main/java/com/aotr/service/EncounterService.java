package com.aotr.service;

import com.aotr.dto.response.EncounterResponse;
import com.aotr.entity.EncounterState;
import com.aotr.entity.RandomEncounter;
import com.aotr.exception.ResourceNotFoundException;
import com.aotr.repository.RandomEncounterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EncounterService {
    private final RandomEncounterRepository encounters;
    private final Clock clock;

    @Autowired
    public EncounterService(RandomEncounterRepository encounters) {
        this(encounters, Clock.systemUTC());
    }

    EncounterService(RandomEncounterRepository encounters, Clock clock) {
        this.encounters = encounters;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<EncounterResponse> due(UUID ownerId) {
        return encounters.findAllByUserIdAndStateAndDueAtBefore(
                        ownerId, EncounterState.DUE, clock.instant()).stream()
                .filter(encounter -> encounter.getSection().isCleared())
                .map(EncounterResponse::from).toList();
    }

    @Transactional
    public EncounterResponse changeState(UUID ownerId, UUID encounterId, EncounterState state) {
        RandomEncounter encounter = encounters.findById(encounterId)
                .filter(value -> value.getUser().getId().equals(ownerId))
                .orElseThrow(() -> new ResourceNotFoundException("Encounter not found"));
        if (state == EncounterState.DUE) {
            throw new IllegalArgumentException("Encounter cannot be reset to due");
        }
        encounter.changeState(state);
        return EncounterResponse.from(encounter);
    }
}
