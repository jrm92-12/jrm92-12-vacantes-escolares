ALTER TABLE academic_offers ADD COLUMN education_level VARCHAR(25) NULL;

UPDATE academic_offers SET education_level = 'INICIAL' WHERE grade IN ('INICIAL_4', 'INICIAL_5');
UPDATE academic_offers SET education_level = 'PRIMARIA' WHERE grade LIKE 'PRIMARIA_%';
UPDATE academic_offers SET education_level = 'SECUNDARIA' WHERE grade LIKE 'SECUNDARIA_%';

ALTER TABLE academic_offers MODIFY education_level VARCHAR(25) NOT NULL;
