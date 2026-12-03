package com.duoc.pasteleria.models.dto;

import java.time.LocalDateTime;

public record BoletaResumenResponse(
        Long id,
        Long usuarioId,
        String usuarioEmail,
        String usuarioNombre,
        LocalDateTime fecha,
        Integer subtotal,
        Integer descuento,
        String cupon,
        Integer total,
        String estado) {
}
