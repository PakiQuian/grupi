ALTER TABLE pools ADD COLUMN IF NOT EXISTS price DECIMAL(10,2) NOT NULL DEFAULT 0;
UPDATE pools SET price = (SELECT p.price FROM products p WHERE p.id = pools.product_id) WHERE price = 0;

DELETE FROM reviews r1 WHERE id NOT IN (SELECT id FROM reviews r2 WHERE r2.reviewer_id = r1.reviewer_id AND r1.product_id = r2.product_id LIMIT 1);

INSERT INTO migrations (id) VALUES (6);