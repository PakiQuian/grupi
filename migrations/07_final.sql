ALTER TABLE users RENAME COLUMN token TO validation_token;
ALTER TABLE users ADD COLUMN password_token VARCHAR(70);
ALTER TABLE users ADD COLUMN is_company BOOLEAN DEFAULT FALSE;

UPDATE users SET is_company = TRUE WHERE EXISTS(
    SELECT 1 FROM companies WHERE companies.owner_id = users.id
);

INSERT INTO migrations (id) VALUES (7);