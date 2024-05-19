-- make companies email not unique
ALTER TABLE companies DROP CONSTRAINT IF EXISTS companies_email_key;

-- make companies image_id column a foreign key to the image table
ALTER TABLE companies ALTER COLUMN image_id INTEGER REFERENCES images(id) ON DELETE CASCADE;

-- POOL STATUS: 0 = PENDING, 1 = DELIVERING, 2 = PAUSED, 3 = CANCELED, 4 = FINISHED
ALTER TABLE pools ADD COLUMN IF NOT EXISTS status INTEGER NOT NULL DEFAULT 0;
UPDATE pools SET status = 3 WHERE canceled = true;
UPDATE pools SET status = 4 WHERE finished = true;

ALTER TABLE pools DROP COLUMN IF EXISTS canceled;
ALTER TABLE pools DROP COLUMN IF EXISTS finished;

-- REQUEST STATUS: 0 = PENDING, 1 = ACCEPTED, 2 = REJECTED, 3 = DELIVERED
ALTER TABLE requests ADD COLUMN IF NOT EXISTS status INTEGER NOT NULL DEFAULT 0;
UPDATE requests SET status = 3 WHERE delivered = true;

ALTER TABLE requests DROP COLUMN IF EXISTS delivered;

-- Insert migration 3 applied on migrations table
INSERT INTO migrations (id) VALUES (3);