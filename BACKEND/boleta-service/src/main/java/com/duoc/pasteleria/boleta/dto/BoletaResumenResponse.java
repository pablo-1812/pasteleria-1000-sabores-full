package com.duoc.pasteleria.boleta.dto;

import java.time.LocalDateTime;

public record BoletaResumenResponse(
        Long id,
        Long usuarioId,
        LocalDateTime fecha,
        Integer total,
        String estado) {
}
