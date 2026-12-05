-- Human-readable case numbers (CASE-2026-001001). The UUID stays the API key;
-- the case number is what people read, say on the phone, and search for.
CREATE SEQUENCE case_number_seq START WITH 1001;

ALTER TABLE determination ADD COLUMN case_number VARCHAR(20);

-- Backfill rows created before this migration
UPDATE determination
SET case_number = 'CASE-' || to_char(created_at AT TIME ZONE 'UTC', 'YYYY') || '-'
                  || lpad(nextval('case_number_seq')::text, 6, '0');

ALTER TABLE determination ALTER COLUMN case_number SET NOT NULL;
ALTER TABLE determination ADD CONSTRAINT uq_determination_case_number UNIQUE (case_number);
