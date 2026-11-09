package com.aotr.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "random_encounter")
public class RandomEncounter {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;
    @Column(name = "due_at", nullable = false)
    private Instant dueAt;
    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 16)
    private EncounterState state = EncounterState.DUE;

    protected RandomEncounter() {}
    public RandomEncounter(UserAccount user, Section section, Instant dueAt) {
        this.user = user; this.section = section; this.dueAt = dueAt;
    }
    public UUID getId() { return id; }
    public UserAccount getUser() { return user; }
    public Section getSection() { return section; }
    public Instant getDueAt() { return dueAt; }
    public EncounterState getState() { return state; }
    public void changeState(EncounterState state) { this.state = state; }
}
