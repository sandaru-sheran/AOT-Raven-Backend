CREATE TABLE random_encounter (
    id CHAR(36) NOT NULL, user_account_id CHAR(36) NOT NULL, section_id CHAR(36) NOT NULL,
    due_at TIMESTAMP(6) NOT NULL, state VARCHAR(16) NOT NULL, PRIMARY KEY (id),
    CONSTRAINT fk_encounter_user FOREIGN KEY (user_account_id) REFERENCES user_account(id) ON DELETE RESTRICT,
    CONSTRAINT fk_encounter_section FOREIGN KEY (section_id) REFERENCES section(id) ON DELETE RESTRICT,
    INDEX ix_encounter_due (state, due_at)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE token_usage_record (
    id CHAR(36) NOT NULL, user_account_id CHAR(36) NOT NULL, feature VARCHAR(64) NOT NULL,
    input_tokens INT NOT NULL, output_tokens INT NOT NULL, correlation_id VARCHAR(128) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL, PRIMARY KEY (id),
    CONSTRAINT fk_usage_user FOREIGN KEY (user_account_id) REFERENCES user_account(id) ON DELETE RESTRICT,
    INDEX ix_usage_user_created (user_account_id, created_at)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE job_check_record (
    id CHAR(36) NOT NULL, user_account_id CHAR(36) NOT NULL, run_key VARCHAR(128) NOT NULL,
    checked_at TIMESTAMP(6) NOT NULL, lowest_salary VARCHAR(64), source_url VARCHAR(2048),
    PRIMARY KEY (id), CONSTRAINT uq_job_check_user_run UNIQUE (user_account_id, run_key),
    CONSTRAINT fk_job_check_user FOREIGN KEY (user_account_id) REFERENCES user_account(id) ON DELETE RESTRICT,
    INDEX ix_job_check_user_checked (user_account_id, checked_at)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE portfolio_sync_outbox (
    id CHAR(36) NOT NULL, user_account_id CHAR(36) NOT NULL, idempotency_key VARCHAR(128) NOT NULL,
    payload LONGTEXT NOT NULL, state VARCHAR(16) NOT NULL, attempt_count INT NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMP(6) NOT NULL, PRIMARY KEY (id),
    CONSTRAINT uq_outbox_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT fk_outbox_user FOREIGN KEY (user_account_id) REFERENCES user_account(id) ON DELETE RESTRICT,
    INDEX ix_outbox_retry (state, next_attempt_at)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE audit_event (
    id CHAR(36) NOT NULL, user_account_id CHAR(36), event_type VARCHAR(80) NOT NULL,
    correlation_id VARCHAR(128) NOT NULL, created_at TIMESTAMP(6) NOT NULL, PRIMARY KEY (id),
    CONSTRAINT fk_audit_user FOREIGN KEY (user_account_id) REFERENCES user_account(id) ON DELETE SET NULL,
    INDEX ix_audit_user_created (user_account_id, created_at)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
