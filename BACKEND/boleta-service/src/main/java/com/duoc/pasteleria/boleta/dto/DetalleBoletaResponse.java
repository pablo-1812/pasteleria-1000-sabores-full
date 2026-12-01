package com.duoc.pasteleria.boleta.dto;

public record DetalleBoletaResponse(
        Long id,
        Long boletaId,
        Long productoId,
        Integer cantidad,
        Integer precioUnitario,
        Integer subtotal) {
}
