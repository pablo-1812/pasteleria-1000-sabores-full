package com.duoc.pasteleria.models.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Carrito que envía el frontend al comprar. El precio NO viene del frontend: lo pone el servidor. */
public record CompraRequest(
        @NotEmpty(message = "Debe incluir al menos un producto")
        List<@Valid CompraItemRequest> items,

        /** Código de cupón opcional (FELICES50, DULCE10, MILSABORES). */
        String cupon) {
}
