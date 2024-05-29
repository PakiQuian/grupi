ALTER TABLE products ADD COLUMN IF NOT EXISTS active boolean DEFAULT TRUE NOT NULL;

-- Insert migration 4 applied on migrations table
INSERT INTO migrations (id) VALUES (4);