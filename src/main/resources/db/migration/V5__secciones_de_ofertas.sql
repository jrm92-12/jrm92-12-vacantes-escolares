ALTER TABLE academic_offers ADD COLUMN section_label VARCHAR(80) NULL;
UPDATE academic_offers SET section_label = 'General' WHERE section_label IS NULL;
ALTER TABLE academic_offers MODIFY section_label VARCHAR(80) NOT NULL DEFAULT 'General';
ALTER TABLE academic_offers DROP INDEX uk_offer_grade_year_campus;
ALTER TABLE academic_offers ADD CONSTRAINT uk_offer_grade_year_campus_section UNIQUE (grade, school_year, campus, section_label);
