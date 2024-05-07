INSERT INTO locations (name) VALUES ('La Matanza') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('La Plata') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Quilmes') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Adrogué') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Lanús') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Tigre') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Pilar') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Avellaneda') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Núñez, Belgrano, Colegiales') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Palermo') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Núñez, Belgrano, Colegiales') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Coghlan, Saavedra, Villa Urquiza, Villa Pueyrredón') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('La Boca, Barracas, Parque Patricios, Nueva Pompeya') ON CONFLICT (name) DO NOTHING;
INSERT INTO locations (name) VALUES ('Caballito') ON CONFLICT (name) DO NOTHING;

-- Insert migration 2 applied on migrations table
INSERT INTO migrations (id) VALUES (2);