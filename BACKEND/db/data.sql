-- =====================================================================
-- data.sql  |  Ejecutar DESPUÉS de schema.sql, UNA sola vez (tablas vacías).
-- Usuarios semilla (A) + categorías y productos de ejemplo (de B, sin cambios).
--
-- Credenciales de prueba (hash BCrypt, cost 10):
--   admin@milsabores.cl     / Admin123!      -> ADMIN
--   vendedor@milsabores.cl  / Vendedor123!   -> VENDEDOR
--   cliente@milsabores.cl   / Cliente123!    -> CLIENTE
-- =====================================================================
USE tienda;

INSERT INTO usuario (rut, nombre, apellido, email, password, rol, activo) VALUES
('11111111-1', 'Admin',    'Mil Sabores', 'admin@milsabores.cl',    '$2a$10$ZGA8DiRkIJ3srYEACYi1hOjv56MpAzN5JSs66D/.F4rsBqQHwKLr.', 'ADMIN',    TRUE),
('22222222-2', 'Vendedor', 'Mil Sabores', 'vendedor@milsabores.cl', '$2a$10$3mHIu.ze4j71fOv0WerusuzDldZGZ5YZjpzNA30x8OvZGze0e66Ki', 'VENDEDOR', TRUE),
('33333333-3', 'Cliente',  'Mil Sabores', 'cliente@milsabores.cl',  '$2a$10$GkpbB11vEpfvjXLVLN1zA.4LeiDFV2Xd0moSaOEQTTD1cpxolTA0C', 'CLIENTE',  TRUE);

INSERT INTO categoria (nombre, descripcion) VALUES
('Cuadradas', 'Tortas cuadradas para compartir'),
('Circulares', 'Tortas circulares clásicas'),
('Postres', 'Postres individuales'),
('Sin Azúcar', 'Productos endulzados sin azúcar'),
('Tradicional', 'Pastelería tradicional chilena'),
('Sin Gluten', 'Productos aptos para celíacos'),
('Vegana', 'Productos sin ingredientes de origen animal'),
('Especiales', 'Tortas para ocasiones especiales');

INSERT INTO producto (codigo, nombre, descripcion, categoria_id, precio, stock, stock_critico, oferta, precio_oferta, activo) VALUES
('TC001', 'Torta Cuadrada de Chocolate', 'Chocolate con ganache y avellanas tostadas. Bizcocho húmedo, nada seco. Es la que nunca falla cuando no sabís qué pedir.', 1, 45000, 12, 5, FALSE, NULL, TRUE),
('TC002', 'Torta Cuadrada de Frutas', 'Vainilla, crema y fruta fresca de la feria. Simple pero rica, como las que hacen en las casas de verano.', 1, 50000, 8, 5, TRUE, 45000, TRUE),
('TT001', 'Torta Circular de Vainilla', 'La torta de cumpleaños de siempre. Bizcochuelo esponjoso con crema pastelera casera, sin vueltas raras.', 2, 40000, 15, 5, FALSE, NULL, TRUE),
('TT002', 'Torta Circular de Manjar', 'Manjar hecho en paila, reducido de a poco, con nueces picadas. Un sabor que a mucha gente le recuerda al sur.', 2, 42000, 10, 5, FALSE, NULL, TRUE),
('P1001', 'Mousse de Chocolate', 'Chocolate amargo, textura liviana. Ideal para cerrar un almuerzo sin dejar a nadie muy empalagado.', 3, 5000, 40, 5, FALSE, NULL, TRUE),
('P1002', 'Tiramisú Clásico', 'Café cargado, mascarpone y cacao encima. El que uno pide para quedar bien en una cena.', 3, 5500, 3, 5, TRUE, 4500, TRUE),
('PSA001', 'Torta Sin Azúcar de Naranja', 'Jugo de naranja natural y bizcocho húmedo, endulzada sin azúcar. Buena opción para la once sin culpa.', 4, 48000, 6, 5, FALSE, NULL, TRUE),
('PSA002', 'Cheesecake Sin Azúcar', 'Base cremosa al horno, con mermelada casera de frutos rojos y sin azúcar añadida. Rinde harto.', 4, 47000, 9, 5, FALSE, NULL, TRUE),
('PT001', 'Empanada de Manzana', 'Hojaldre hecho a mano, relleno de manzana y un toque de canela. Como las de las picadas del sur cuando llueve.', 5, 3000, 50, 5, FALSE, NULL, TRUE),
('PT002', 'Tarta de Santiago', 'Almendra molida, huevo y ralladura de limón. Sin harina, receta de siempre.', 5, 6000, 4, 5, TRUE, 5000, TRUE),
('PG001', 'Brownie Sin Gluten', 'Denso y bien chocolatoso, hecho con frutos secos molidos en vez de harina. Nadie se da cuenta que es sin gluten.', 6, 4000, 25, 5, FALSE, NULL, TRUE),
('PG002', 'Pan Sin Gluten', 'Horneado día por medio, con almidones naturales y semillas. Rico tostado con mantequilla.', 6, 3500, 18, 5, FALSE, NULL, TRUE),
('PV001', 'Torta Vegana de Chocolate', 'Con leche vegetal y aceite de coco, pero igual de húmeda que la original. Para compartir sin restarle a nadie.', 7, 50000, 7, 5, FALSE, NULL, TRUE),
('PV002', 'Galletas Veganas de Avena', 'Avena entera, jarabe vegetal y vainilla. Las de siempre para el bolso, camino a la u o al trabajo.', 7, 4500, 30, 5, TRUE, 3800, TRUE),
('TE001', 'Torta Especial de Cumpleaños', 'Decorada a mano con merengue, una por una. Pensada para el momento de apagar las velas.', 8, 55000, 5, 5, FALSE, NULL, TRUE),
('TE002', 'Torta Especial de Boda', 'En pisos, bizcocho fino y rellenos a elección. La que se lleva las miradas en la fiesta.', 8, 60000, 2, 5, FALSE, NULL, TRUE);
