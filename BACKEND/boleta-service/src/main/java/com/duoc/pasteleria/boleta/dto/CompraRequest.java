package com.duoc.pasteleria.boleta.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CompraRequest(
        @NotEmpty(message = "Debe incluir al menos un producto")
        List<@Valid CompraItemRequest> items) {
}
