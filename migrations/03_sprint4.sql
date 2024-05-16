ALTER TABLE requests ADD COLUMN IF NOT EXISTS accepted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE requests ADD COLUMN IF NOT EXISTS rejected BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE requests SET accepted = true WHERE delivered = true;

-- Insert migration 3 applied on migrations table
INSERT INTO migrations (id) VALUES (3);