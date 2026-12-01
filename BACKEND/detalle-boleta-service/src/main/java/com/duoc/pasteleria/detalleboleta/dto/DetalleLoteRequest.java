package com.duoc.pasteleria.detalleboleta.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record DetalleLoteRequest(
        @NotNull(message = "La boleta es obligatoria")
        @Positive(message = "La boleta no es válida")
        Long boletaId,

        @NotEmpty(message = "Debe enviar al menos un detalle")
        List<@Valid DetalleItemRequest> items) {
}
