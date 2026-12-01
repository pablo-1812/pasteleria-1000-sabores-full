-- Solo para el perfil "local" (H2 en memoria). En RDS se usa BACKEND/db/data.sql.
INSERT INTO usuario (rut, nombre, apellido, email, password, rol, activo) VALUES
('11111111-1', 'Admin',    'Mil Sabores', 'admin@milsabores.cl',    '$2a$10$ZGA8DiRkIJ3srYEACYi1hOjv56MpAzN5JSs66D/.F4rsBqQHwKLr.', 'ADMIN',    TRUE),
('22222222-2', 'Vendedor', 'Mil Sabores', 'vendedor@milsabores.cl', '$2a$10$3mHIu.ze4j71fOv0WerusuzDldZGZ5YZjpzNA30x8OvZGze0e66Ki', 'VENDEDOR', TRUE),
('33333333-3', 'Cliente',  'Mil Sabores', 'cliente@milsabores.cl',  '$2a$10$GkpbB11vEpfvjXLVLN1zA.4LeiDFV2Xd0moSaOEQTTD1cpxolTA0C', 'CLIENTE',  TRUE);
