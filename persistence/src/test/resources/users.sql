DELETE FROM users;
DELETE FROM companies;
DELETE FROM locations;
DELETE FROM images;

-- Insert default locations if they do not exist
INSERT INTO locations VALUES (1, 'La Matanza');

-- Insert default images if they do not exist
INSERT INTO images VALUES (1, '1234');

-- Insert default companies if they do not exist
INSERT INTO companies VALUES (1, 'Coca Cola', 'Av. Corrientes 1234', 'cocacola@email.com', '1234567890', TRUE, 1);

-- Insert default users if they do not exist
INSERT INTO users VALUES (1, 'testuser@email.com', 'password', 'Test', 'User', NULL, 1);
INSERT INTO users VALUES (2, 'testcompany@email.com', 'password', 'Test', 'Company', 1, 1);