ALTER TABLE users
    ADD COLUMN IF NOT EXISTS preferred_language VARCHAR(5) DEFAULT 'en';

UPDATE users
SET preferred_language = 'en'
WHERE preferred_language IS NULL;

ALTER TABLE users
    ALTER COLUMN preferred_language SET NOT NULL;

INSERT INTO migrations (id) VALUES (8);
