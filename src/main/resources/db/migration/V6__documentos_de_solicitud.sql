CREATE TABLE application_attachments (
  id VARCHAR(36) NOT NULL PRIMARY KEY,
  application_id VARCHAR(36) NOT NULL,
  document_type VARCHAR(50) NOT NULL,
  file_name VARCHAR(180) NOT NULL,
  content_type VARCHAR(100) NOT NULL,
  content LONGBLOB NOT NULL,
  size BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_attachment_application FOREIGN KEY (application_id) REFERENCES school_applications(id),
  INDEX idx_attachment_application (application_id)
);
