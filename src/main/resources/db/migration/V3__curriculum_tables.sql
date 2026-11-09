CREATE TABLE learning_path (
    id CHAR(36) NOT NULL,
    code VARCHAR(32) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_learning_path_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

INSERT INTO learning_path (id, code, display_name) VALUES
    (UUID(), 'AI', 'AI'),
    (UUID(), 'CYBER_SECURITY', 'Cyber Security'),
    (UUID(), 'NETWORKING', 'Networking'),
    (UUID(), 'SOFTWARE_ENGINEERING', 'Software Engineering');

CREATE TABLE subject (
    id CHAR(36) NOT NULL,
    user_account_id CHAR(36) NOT NULL,
    path_id CHAR(36) NOT NULL,
    name VARCHAR(160) NOT NULL,
    fusion VARCHAR(160),
    difficulty VARCHAR(32),
    study_hours INT,
    PRIMARY KEY (id),
    CONSTRAINT uq_subject_owner_name UNIQUE (user_account_id, name),
    CONSTRAINT fk_subject_user FOREIGN KEY (user_account_id) REFERENCES user_account (id) ON DELETE RESTRICT,
    CONSTRAINT fk_subject_path FOREIGN KEY (path_id) REFERENCES learning_path (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE section (
    id CHAR(36) NOT NULL,
    subject_id CHAR(36) NOT NULL,
    section_order INT NOT NULL,
    skill_key VARCHAR(160) NOT NULL,
    skill_name VARCHAR(200) NOT NULL,
    cleared BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT uq_section_subject_order UNIQUE (subject_id, section_order),
    CONSTRAINT uq_section_subject_skill UNIQUE (subject_id, skill_key),
    CONSTRAINT fk_section_subject FOREIGN KEY (subject_id) REFERENCES subject (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE source_pack (
    id CHAR(36) NOT NULL,
    section_id CHAR(36) NOT NULL,
    revision INT NOT NULL,
    retired BOOLEAN NOT NULL DEFAULT FALSE,
    content LONGTEXT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_source_pack_section_revision UNIQUE (section_id, revision),
    CONSTRAINT fk_source_pack_section FOREIGN KEY (section_id) REFERENCES section (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE source_entry (
    id CHAR(36) NOT NULL,
    source_pack_id CHAR(36) NOT NULL,
    source_id VARCHAR(80) NOT NULL,
    title VARCHAR(300) NOT NULL,
    url VARCHAR(2048) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_source_entry_pack_source_id UNIQUE (source_pack_id, source_id),
    CONSTRAINT fk_source_entry_pack FOREIGN KEY (source_pack_id) REFERENCES source_pack (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE stored_prompt (
    id CHAR(36) NOT NULL,
    section_id CHAR(36) NOT NULL,
    version INT NOT NULL,
    template LONGTEXT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_stored_prompt_section_version UNIQUE (section_id, version),
    CONSTRAINT fk_stored_prompt_section FOREIGN KEY (section_id) REFERENCES section (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
