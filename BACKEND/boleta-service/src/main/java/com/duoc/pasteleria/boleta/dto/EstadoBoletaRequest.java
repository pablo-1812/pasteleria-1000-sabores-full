package com.duoc.pasteleria.boleta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EstadoBoletaRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "PAGADA|ANULADA", message = "El estado debe ser PAGADA o ANULADA")
        String estado) {
}
