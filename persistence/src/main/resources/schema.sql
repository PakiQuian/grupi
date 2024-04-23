CREATE TABLE IF NOT EXISTS companies (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30) UNIQUE NOT NULL,
    address VARCHAR(100) NOT NULL,
    email VARCHAR(30) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS locations (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(30) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    first_name VARCHAR(30) NOT NULL DEFAULT '',
    last_name VARCHAR(30) NOT NULL DEFAULT '',
    company_id INTEGER REFERENCES companies(id) ON DELETE CASCADE,
    location_id INTEGER REFERENCES locations(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS images (
     id SERIAL PRIMARY KEY,
     bytes BYTEA NOT NULL
);

CREATE TABLE IF NOT EXISTS categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30),
    description VARCHAR(256) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    company_id INTEGER REFERENCES companies(id) ON DELETE CASCADE,
    image_id INTEGER REFERENCES images(id) ON DELETE CASCADE,
    category_id INTEGER REFERENCES categories(id) ON DELETE CASCADE,
    CONSTRAINT unique_product_for_company UNIQUE (company_id, name)
);

CREATE TABLE IF NOT EXISTS pools (
    id SERIAL PRIMARY KEY,
    min_quantity INTEGER NOT NULL,
    product_id INTEGER REFERENCES products(id) ON DELETE CASCADE,
    location_id INTEGER REFERENCES locations(id) ON DELETE CASCADE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS requests (
    id SERIAL PRIMARY KEY,
    quantity INTEGER NOT NULL,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    pool_id INTEGER REFERENCES pools(id) ON DELETE CASCADE
);

-- Insertar categorías por defecto
INSERT INTO categories (name) VALUES ('Comida')
ON CONFLICT (name) DO NOTHING;

INSERT INTO categories (name) VALUES ('Bebidas')
ON CONFLICT (name) DO NOTHING;

INSERT INTO categories (name) VALUES ('Alcohol')
ON CONFLICT (name) DO NOTHING;

INSERT INTO categories (name) VALUES ('Electro')
ON CONFLICT (name) DO NOTHING;

INSERT INTO categories (name) VALUES ('Mascotas')
ON CONFLICT (name) DO NOTHING;

INSERT INTO categories (name) VALUES ('Higiene')
ON CONFLICT (name) DO NOTHING;