ALTER TABLE job_check_record
    ADD COLUMN source_checked_on DATE,
    ADD COLUMN confidence DECIMAL(5,4),
    ADD COLUMN manual_override BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT 'COMPLETED';

CREATE TABLE job_posting_record (
    id CHAR(36) NOT NULL,
    job_check_id CHAR(36) NOT NULL,
    title VARCHAR(200) NOT NULL,
    company VARCHAR(200),
    source_url VARCHAR(2048),
    currency VARCHAR(32),
    explicit_salary DECIMAL(19,2),
    salary_period VARCHAR(16),
    missing_skills VARCHAR(1000),
    PRIMARY KEY (id),
    CONSTRAINT fk_job_posting_check FOREIGN KEY (job_check_id)
        REFERENCES job_check_record(id) ON DELETE CASCADE,
    INDEX ix_job_posting_check (job_check_id)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
