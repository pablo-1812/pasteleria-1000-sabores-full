package com.duoc.pasteleria.models.dto;

public record DetalleBoletaResponse(
        Long id,
        Long boletaId,
        Long productoId,
        String productoNombre,
        Integer cantidad,
        Integer precioUnitario,
        Integer subtotal,
        String mensaje) {
}
