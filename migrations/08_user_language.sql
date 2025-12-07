ALTER TABLE users
    ADD COLUMN preferred_language VARCHAR(5) NOT NULL DEFAULT 'en';

INSERT INTO migrations (id) VALUES (8);
