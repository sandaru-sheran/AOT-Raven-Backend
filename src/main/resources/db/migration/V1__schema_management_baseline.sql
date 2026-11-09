CREATE TABLE IF NOT EXISTS aotr_schema_metadata (
    schema_key VARCHAR(64) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (schema_key)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

INSERT INTO aotr_schema_metadata (schema_key)
VALUES ('aotr');
