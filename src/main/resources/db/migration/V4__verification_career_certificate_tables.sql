CREATE TABLE verification_record (
    id CHAR(36) NOT NULL,
    section_id CHAR(36) NOT NULL,
    state VARCHAR(32) NOT NULL,
    cleared_at TIMESTAMP(6) NOT NULL,
    synced_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_verification_section UNIQUE (section_id),
    CONSTRAINT fk_verification_section FOREIGN KEY (section_id) REFERENCES section (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE reflection_record (
    id CHAR(36) NOT NULL,
    verification_id CHAR(36) NOT NULL,
    bullet_one VARCHAR(500) NOT NULL,
    bullet_two VARCHAR(500) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_reflection_verification UNIQUE (verification_id),
    CONSTRAINT fk_reflection_verification FOREIGN KEY (verification_id) REFERENCES verification_record (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE career_skill (
    id CHAR(36) NOT NULL,
    user_account_id CHAR(36) NOT NULL,
    section_id CHAR(36) NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    locked_baseline BOOLEAN NOT NULL DEFAULT FALSE,
    verified_at TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_career_skill_user_section UNIQUE (user_account_id, section_id),
    CONSTRAINT fk_career_skill_user FOREIGN KEY (user_account_id) REFERENCES user_account (id) ON DELETE RESTRICT,
    CONSTRAINT fk_career_skill_section FOREIGN KEY (section_id) REFERENCES section (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE certificate_record (
    id CHAR(36) NOT NULL,
    user_account_id CHAR(36) NOT NULL,
    issuer VARCHAR(200) NOT NULL,
    title VARCHAR(300) NOT NULL,
    evidence_fingerprint VARCHAR(128) NOT NULL,
    state VARCHAR(16) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_certificate_user_fingerprint UNIQUE (user_account_id, evidence_fingerprint),
    CONSTRAINT fk_certificate_user FOREIGN KEY (user_account_id) REFERENCES user_account (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
