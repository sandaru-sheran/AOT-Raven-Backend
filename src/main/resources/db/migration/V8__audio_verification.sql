CREATE TABLE audio_verification (
    id CHAR(36) NOT NULL,
    section_id CHAR(36) NOT NULL,
    access_tokens_remaining INT NOT NULL DEFAULT 3,
    transcript VARCHAR(12000),
    transcript_expires_at TIMESTAMP(6),
    result_line VARCHAR(512),
    passed BOOLEAN NOT NULL DEFAULT FALSE,
    tier VARCHAR(16),
    hardening_module_awarded BOOLEAN NOT NULL DEFAULT FALSE,
    penalty_lab_required BOOLEAN NOT NULL DEFAULT FALSE,
    penalty_lab_completed_at TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_audio_verification_section UNIQUE (section_id),
    CONSTRAINT fk_audio_verification_section FOREIGN KEY (section_id)
        REFERENCES section (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
