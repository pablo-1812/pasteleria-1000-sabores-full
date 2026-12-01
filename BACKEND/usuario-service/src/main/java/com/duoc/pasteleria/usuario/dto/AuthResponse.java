package com.duoc.pasteleria.usuario.dto;

public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn,
                           UsuarioResponse usuario) {
}
