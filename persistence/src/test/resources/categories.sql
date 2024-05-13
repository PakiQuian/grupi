DELETE FROM categories;

-- Insert default categories if they do not exist
INSERT INTO categories VALUES (1, 'Comida', 'food');
INSERT INTO categories VALUES (2, 'Bebida', 'drink');
INSERT INTO categories VALUES (3, 'Electro', 'electric');
INSERT INTO categories VALUES (4, 'Mascotas', 'pets');
INSERT INTO categories VALUES (5, 'Higiene', 'hygiene');
INSERT INTO categories VALUES (6, 'Limpieza', 'cleaning');