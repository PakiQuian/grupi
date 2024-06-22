ALTER TABLE pools ADD COLUMN IF NOT EXISTS price DECIMAL(10,2) NOT NULL DEFAULT 0;
UPDATE pools SET price = (SELECT p.price FROM products p WHERE p.id = pools.product_id) WHERE price = 0;

INSERT INTO migrations (id) VALUES (6);