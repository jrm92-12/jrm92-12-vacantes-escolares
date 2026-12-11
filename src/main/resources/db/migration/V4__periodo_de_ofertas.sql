ALTER TABLE academic_offers
  ADD COLUMN available_from DATETIME(6) NULL,
  ADD COLUMN available_until DATETIME(6) NULL;
