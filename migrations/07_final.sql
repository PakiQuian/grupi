ALTER TABLE users RENAME COLUMN token TO validation_token;
ALTER TABLE users ADD COLUMN password_token VARCHAR(70);

INSERT INTO migrations (id) VALUES (7);