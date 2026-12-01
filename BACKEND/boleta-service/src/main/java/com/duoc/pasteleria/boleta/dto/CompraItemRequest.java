package com.duoc.pasteleria.boleta.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CompraItemRequest(
        @NotNull(message = "El producto es obligatorio")
        @Positive(message = "El producto no es válido")
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        Integer cantidad) {
}
