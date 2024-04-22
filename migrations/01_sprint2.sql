-- Add category table if not exists
CREATE TABLE IF NOT EXISTS category (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30) UNIQUE NOT NULL
);

-- Add category_id column to product table if not exists
ALTER TABLE IF EXISTS product ADD COLUMN IF NOT EXISTS category_id INTEGER;

-- Add foreign key constraint to category_id column
ALTER TABLE IF EXISTS product ADD CONSTRAINT IF NOT EXISTS fk_product_category
FOREIGN KEY (category_id) REFERENCES category(id)
ON DELETE CASCADE;

-- Insert default categories if they do not exist
INSERT INTO category (name) VALUES ('Otros') ON CONFLICT (name) DO NOTHING;
INSERT INTO category (name) VALUES ('Comida') ON CONFLICT (name) DO NOTHING;
INSERT INTO category (name) VALUES ('Bebidas') ON CONFLICT (name) DO NOTHING;
INSERT INTO category (name) VALUES ('Alcohol') ON CONFLICT (name) DO NOTHING;
INSERT INTO category (name) VALUES ('Electro') ON CONFLICT (name) DO NOTHING;
INSERT INTO category (name) VALUES ('Mascotas') ON CONFLICT (name) DO NOTHING;
INSERT INTO category (name) VALUES ('Higiene') ON CONFLICT (name) DO NOTHING;

-- Update existing products to assign them a default category if they don't have one
UPDATE product
SET category_id = (SELECT id FROM category WHERE name = 'Otros')
WHERE category_id IS NULL;