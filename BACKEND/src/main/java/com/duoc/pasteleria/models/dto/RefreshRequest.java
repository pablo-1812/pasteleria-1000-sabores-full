package com.duoc.pasteleria.models.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank(message = "El refreshToken es obligatorio") String refreshToken) {
}
