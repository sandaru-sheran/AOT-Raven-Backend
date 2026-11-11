ALTER TABLE subject
    ADD COLUMN path_placement VARCHAR(7) NOT NULL DEFAULT 'INSIDE',
    ADD CONSTRAINT chk_subject_path_placement CHECK (path_placement IN ('INSIDE', 'OUTSIDE'));