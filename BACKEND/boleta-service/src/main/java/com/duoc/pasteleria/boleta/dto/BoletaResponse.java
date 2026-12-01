package com.duoc.pasteleria.boleta.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        Long usuarioId,
        LocalDateTime fecha,
        Integer total,
        String estado,
        List<DetalleBoletaResponse> detalles) {
}
