package com.duoc.pasteleria.detalleboleta.dto;

public record DetalleBoletaResponse(
        Long id,
        Long boletaId,
        Long productoId,
        Integer cantidad,
        Integer precioUnitario,
        Integer subtotal) {
}
