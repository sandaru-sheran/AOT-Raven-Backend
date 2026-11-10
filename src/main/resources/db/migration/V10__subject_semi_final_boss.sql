CREATE TABLE semi_final_boss (
    id CHAR(36) NOT NULL,
    subject_id CHAR(36) NOT NULL,
    status VARCHAR(16) NOT NULL,
    score INT,
    result_line VARCHAR(64),
    remediation_phase VARCHAR(16),
    remediation VARCHAR(1000),
    created_at TIMESTAMP(6) NOT NULL,
    evaluated_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_semi_final_subject UNIQUE (subject_id),
    CONSTRAINT fk_semi_final_subject FOREIGN KEY (subject_id)
        REFERENCES subject (id) ON DELETE RESTRICT,
    CONSTRAINT ck_semi_final_score CHECK (score IS NULL OR (score >= 0 AND score <= 100))
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE semi_final_phase_evidence (
    id CHAR(36) NOT NULL,
    semi_final_id CHAR(36) NOT NULL,
    phase VARCHAR(16) NOT NULL,
    evidence VARCHAR(4000) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_semi_final_phase UNIQUE (semi_final_id, phase),
    CONSTRAINT fk_semi_final_phase_boss FOREIGN KEY (semi_final_id)
        REFERENCES semi_final_boss (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
