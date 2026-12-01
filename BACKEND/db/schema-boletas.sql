CREATE TABLE IF NOT EXISTS boleta (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  usuario_id BIGINT NOT NULL,
  fecha DATETIME NOT NULL,
  total INT NOT NULL,
  estado VARCHAR(10) NOT NULL DEFAULT 'PAGADA',
  CONSTRAINT fk_boleta_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
  CONSTRAINT chk_boleta_total CHECK (total >= 0),
  CONSTRAINT chk_boleta_estado CHECK (estado IN ('PAGADA', 'ANULADA'))
) DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS detalle_boleta (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  boleta_id BIGINT NOT NULL,
  producto_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario INT NOT NULL,
  subtotal INT NOT NULL,
  CONSTRAINT fk_detalle_boleta FOREIGN KEY (boleta_id) REFERENCES boleta (id),
  CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto (id),
  CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
  CONSTRAINT chk_detalle_precio CHECK (precio_unitario > 0),
  CONSTRAINT chk_detalle_subtotal CHECK (subtotal >= 0)
) DEFAULT CHARSET = utf8mb4;
