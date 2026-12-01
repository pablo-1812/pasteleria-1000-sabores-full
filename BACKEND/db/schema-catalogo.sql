-- Tablas del catálogo (MySQL 8). A integra este bloque en su schema.sql completo.
CREATE TABLE IF NOT EXISTS categoria (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL UNIQUE,
  descripcion VARCHAR(255)
) DEFAULT CHARSET = utf8mb4;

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
