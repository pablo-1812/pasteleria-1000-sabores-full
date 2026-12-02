package com.duoc.pasteleria.models.dto;

/**
 * Respuesta de login y refresh.
 * expiraEnMinutos: cuánto dura el accessToken (15 minutos, se configura en application.properties).
 */
public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiraEnMinutos,
                           UsuarioResponse usuario) {
}
