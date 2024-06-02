CREATE TABLE IF NOT EXISTS reviews (
                                       id SERIAL PRIMARY KEY,
                                       reviewer_id INTEGER REFERENCES  users(id) ON DELETE CASCADE,
                                       product_id INTEGER REFERENCES products(id) ON DELETE CASCADE,
                                       company_id INTEGER REFERENCES companies(id) ON DELETE CASCADE,
                                       rating DECIMAL(10,2) NOT NULL,
                                       description VARCHAR(256) NOT NULL
);

ALTER TABLE products ADD COLUMN IF NOT EXISTS active boolean DEFAULT TRUE NOT NULL;

ALTER TABLE pools ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL;

-- Insert migration 4 applied on migrations table
INSERT INTO migrations (id) VALUES (4);