package com.duoc.pasteleria.usuario.config.security;

/** Datos del usuario autenticado, extraídos del JWT. Es el "principal" de Spring Security. */
public record AuthUser(Long id, String email, String rol) {
}
