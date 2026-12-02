package com.duoc.pasteleria.models.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CompraItemRequest(
        @NotNull(message = "El producto es obligatorio")
        @Positive(message = "El producto no es válido")
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        @Max(value = 100, message = "La cantidad máxima por producto es 100")
        Integer cantidad,

        @Size(max = 100, message = "El mensaje no puede superar los 100 caracteres")
        String mensaje) {
}
