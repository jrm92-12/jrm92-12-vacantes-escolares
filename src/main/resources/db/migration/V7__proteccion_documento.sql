ALTER TABLE school_applications MODIFY student_document VARCHAR(255) NOT NULL;
ALTER TABLE school_applications ADD COLUMN student_document_hash VARCHAR(64) NULL;
CREATE INDEX idx_application_document_hash ON school_applications(guardian_id, student_document_hash);
