-- Contraseña semilla de ejemplo para los 3 usuarios: Clave1234!
INSERT INTO usuario (nombre, email, password, rol, activo, fecha_creacion) VALUES
('Administrador Pastelería', 'admin@pasteleria.cl', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', TRUE, NOW()),
('Vendedor Pastelería', 'vendedor@pasteleria.cl', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'VENDEDOR', TRUE, NOW()),
('Cliente Pastelería', 'cliente@pasteleria.cl', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE', TRUE, NOW());