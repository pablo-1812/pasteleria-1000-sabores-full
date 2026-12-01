-- =====================================================================
-- schema.sql  |  Pastelería 1000 Sabores  |  MySQL 8 (AWS RDS)
-- Integrante A. Ejecutar completo en MySQL Workbench contra la instancia RDS.
-- Contiene las 5 tablas: usuario, categoria, producto, boleta, detalle_boleta.
-- Los bloques categoria y producto son EXACTAMENTE los de B (db/schema-catalogo.sql).
-- El bloque boleta / detalle_boleta lo debe confirmar C (ver DOCUMENTACION_A.md).
-- Los servicios corren con ddl-auto=validate: las entidades JPA deben calzar con estas columnas.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS tienda DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tienda;

-- 1) usuario (usuario-service, A) -------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  rut VARCHAR(12) NULL,
  nombre VARCHAR(100) NOT NULL,
  apellido VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password VARCHAR(100) NOT NULL,              -- hash BCrypt (60 caracteres)
  rol VARCHAR(20) NOT NULL DEFAULT 'CLIENTE',
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT uk_usuario_email UNIQUE (email),
  CONSTRAINT uk_usuario_rut UNIQUE (rut),
  CONSTRAINT chk_usuario_rol CHECK (rol IN ('ADMIN', 'VENDEDOR', 'CLIENTE'))
) DEFAULT CHARSET = utf8mb4;

-- 2) categoria (categoria-service, B) ---------------------------------
CREATE TABLE IF NOT EXISTS categoria (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL UNIQUE,
  descripcion VARCHAR(255)
) DEFAULT CHARSET = utf8mb4;

-- 3) producto (producto-service, B) -----------------------------------
CREATE TABLE IF NOT EXISTS producto (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  nombre VARCHAR(150) NOT NULL,
  descripcion VARCHAR(500),
  categoria_id BIGINT NOT NULL,
  precio INT NOT NULL,
  stock INT NOT NULL,
  stock_critico INT NOT NULL DEFAULT 5,
  oferta BOOLEAN NOT NULL DEFAULT FALSE,
  precio_oferta INT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id),
  CONSTRAINT chk_producto_precio CHECK (precio > 0),
  CONSTRAINT chk_producto_stock CHECK (stock >= 0)
) DEFAULT CHARSET = utf8mb4;

-- 4) boleta (boleta-service, C)  *** PROPUESTA: C debe confirmar columnas ***
CREATE TABLE IF NOT EXISTS boleta (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  usuario_id BIGINT NOT NULL,
  fecha DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  total INT NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  CONSTRAINT fk_boleta_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
  CONSTRAINT chk_boleta_total CHECK (total >= 0)
) DEFAULT CHARSET = utf8mb4;

-- 5) detalle_boleta (boleta-service, C)  *** PROPUESTA: C debe confirmar columnas ***
CREATE TABLE IF NOT EXISTS detalle_boleta (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  boleta_id BIGINT NOT NULL,
  producto_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario INT NOT NULL,
  subtotal INT NOT NULL,
  CONSTRAINT fk_detalle_boleta FOREIGN KEY (boleta_id) REFERENCES boleta (id) ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
  CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0)
) DEFAULT CHARSET = utf8mb4;
