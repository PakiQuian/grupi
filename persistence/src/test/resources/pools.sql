DELETE FROM pools;
DELETE FROM products;
DELETE FROM categories;
DELETE FROM companies;
DELETE FROM images;
DELETE FROM locations;

-- Insert default categories if they do not exist
INSERT INTO categories VALUES (1, 'Comida', 'food');

-- Insert default images if they do not exist
INSERT INTO images VALUES (1, '1234');
INSERT INTO images VALUES (2, '1234');

-- Insert default companies if they do not exist
INSERT INTO companies VALUES (1, 'Coca Cola', 'Av. Corrientes 1234', 'cocacola@email.com', '1234567890', TRUE, 1);
INSERT INTO companies VALUES (2, 'PepsiCo', 'Av. Un lugar 1234', 'pepsico@email.com', '1234567890', TRUE, 2);

-- Insert default products if they do not exist
INSERT INTO products VALUES (1, 'Coca Cola', 'Bebida gaseosa', 100, 1, 1, 1);
INSERT INTO products VALUES (2, 'Sprite', 'Bebida gaseosa', 100, 1, 2, 1);

-- Insert default locations if they do not exist
INSERT INTO locations VALUES (1, 'Casa Central');

-- Insert default pools if they do not exist
INSERT INTO pools VALUES (1, 10, 1, 1, FALSE, FALSE);