CREATE TABLE raven_core_operation (
    id CHAR(36) NOT NULL,
    user_account_id CHAR(36) NOT NULL,
    status VARCHAR(16) NOT NULL,
    score INT,
    result_line VARCHAR(64),
    remediation_phase VARCHAR(16),
    remediation VARCHAR(1000),
    final_token VARCHAR(64) UNIQUE,
    created_at TIMESTAMP(6) NOT NULL,
    evaluated_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_raven_core_owner UNIQUE (user_account_id),
    CONSTRAINT fk_raven_core_owner FOREIGN KEY (user_account_id)
        REFERENCES user_account (id) ON DELETE RESTRICT,
    CONSTRAINT ck_raven_core_score CHECK (score IS NULL OR (score >= 0 AND score <= 100))
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE raven_core_phase_evidence (
    id CHAR(36) NOT NULL,
    operation_id CHAR(36) NOT NULL,
    phase VARCHAR(16) NOT NULL,
    evidence VARCHAR(4000) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_raven_core_phase UNIQUE (operation_id, phase),
    CONSTRAINT fk_raven_core_phase_operation FOREIGN KEY (operation_id)
        REFERENCES raven_core_operation (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE raven_core_pack_provenance (
    id CHAR(36) NOT NULL,
    operation_id CHAR(36) NOT NULL,
    source_pack_id CHAR(36) NOT NULL,
    section_id CHAR(36) NOT NULL,
    subject_id CHAR(36) NOT NULL,
    path_code VARCHAR(32) NOT NULL,
    revision INT NOT NULL,
    source_ids VARCHAR(4000) NOT NULL,
    pack_content LONGTEXT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_raven_core_pack UNIQUE (operation_id, source_pack_id),
    CONSTRAINT fk_raven_core_pack_operation FOREIGN KEY (operation_id)
        REFERENCES raven_core_operation (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
