package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "subject", uniqueConstraints = @UniqueConstraint(
        name = "uq_subject_owner_name", columnNames = {"user_account_id", "name"}))
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "path_id", nullable = false)
    private Path path;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "fusion", length = 160)
    private String fusion;

    @Column(name = "difficulty", length = 32)
    private String difficulty;

    @Column(name = "study_hours")
    private Integer studyHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "path_placement", nullable = false, length = 7)
    private SubjectPathPlacement pathPlacement = SubjectPathPlacement.INSIDE;

    protected Subject() {}

    public Subject(UserAccount owner, Path path, String name) {
        this.owner = owner;
        this.path = path;
        this.name = name;
    }

    public UUID getId() { return id; }
    public UserAccount getOwner() { return owner; }
    public Path getPath() { return path; }
    public String getName() { return name; }
    public String getFusion() { return fusion; }
    public String getDifficulty() { return difficulty; }
    public Integer getStudyHours() { return studyHours; }
    public SubjectPathPlacement getPathPlacement() { return pathPlacement; }

    public void updateMetadata(String name, String fusion, String difficulty, Integer studyHours,
                               SubjectPathPlacement pathPlacement) {
        this.name = name;
        this.fusion = fusion;
        this.difficulty = difficulty;
        this.studyHours = studyHours;
        this.pathPlacement = pathPlacement == null ? SubjectPathPlacement.INSIDE : pathPlacement;
    }
}
