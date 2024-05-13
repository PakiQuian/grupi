DELETE FROM companies;
DELETE FROM images;

-- Insert default images if they do not exist
INSERT INTO images VALUES (1, '1234');
INSERT INTO images VALUES (2, '1234');

-- Insert default companies if they do not exist
INSERT INTO companies VALUES (1, 'Coca Cola', 'Av. Corrientes 1234', 'cocacola@email.com', '1234567890', TRUE, 1);
INSERT INTO companies VALUES (2, 'PepsiCo', 'Av. Un lugar 1234', 'pepsico@email.com', '1234567890', TRUE, 2);