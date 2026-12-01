package com.duoc.pasteleria.detalleboleta.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DetalleBoletaRequest(
        @NotNull(message = "La boleta es obligatoria")
        @Positive(message = "La boleta no es válida")
        Long boletaId,

        @NotNull(message = "El producto es obligatorio")
        @Positive(message = "El producto no es válido")
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        Integer cantidad,

        @NotNull(message = "El precio unitario es obligatorio")
        @Positive(message = "El precio unitario debe ser mayor a 0")
        Integer precioUnitario) {
}
