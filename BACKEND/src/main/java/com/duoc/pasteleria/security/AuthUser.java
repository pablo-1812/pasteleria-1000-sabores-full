package com.duoc.pasteleria.security;

/** Usuario autenticado que se obtiene del token (queda disponible con @AuthenticationPrincipal). */
public record AuthUser(Long id, String email, String rol) {
}
