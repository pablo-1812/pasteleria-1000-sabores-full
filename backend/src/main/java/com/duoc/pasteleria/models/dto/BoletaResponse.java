package com.duoc.pasteleria.models.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        Long usuarioId,
        String usuarioEmail,
        String usuarioNombre,
        LocalDateTime fecha,
        Integer subtotal,
        Integer descuento,
        String cupon,
        Integer total,
        String estado,
        List<DetalleBoletaResponse> detalles) {
}
