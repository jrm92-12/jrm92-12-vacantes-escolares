CREATE TABLE application_quotes (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, application_id VARCHAR(36) NOT NULL UNIQUE,
 enrollment_amount DECIMAL(10,2) NOT NULL, monthly_amount DECIMAL(10,2) NOT NULL,
 monthly_installments INT NOT NULL, additional_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
 notes VARCHAR(1200), acceptance_deadline DATE NOT NULL, status VARCHAR(20) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 CONSTRAINT fk_quote_application FOREIGN KEY (application_id) REFERENCES school_applications(id),
 CONSTRAINT ck_quote_amounts CHECK (enrollment_amount >= 0 AND monthly_amount >= 0 AND additional_amount >= 0)
);
