CREATE TABLE generated_attempt (
    id CHAR(36) NOT NULL,
    section_id CHAR(36) NOT NULL,
    attempt_type VARCHAR(20) NOT NULL,
    state VARCHAR(16) NOT NULL,
    current_item TEXT NOT NULL,
    result_line VARCHAR(512),
    evidence TEXT,
    created_at TIMESTAMP(6) NOT NULL,
    cleared_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_generated_attempt_section FOREIGN KEY (section_id)
        REFERENCES section (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
