package com.aotr.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "learning_path")
public class Path {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "code", nullable = false, unique = true, length = 32)
    private PathCode code;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    protected Path() {}

    public Path(PathCode code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public UUID getId() { return id; }
    public PathCode getCode() { return code; }
    public String getDisplayName() { return displayName; }
}
