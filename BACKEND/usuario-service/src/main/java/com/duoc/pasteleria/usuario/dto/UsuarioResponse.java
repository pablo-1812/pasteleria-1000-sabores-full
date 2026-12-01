package com.duoc.pasteleria.usuario.dto;

import java.time.LocalDateTime;

/** Nunca incluye la contraseña ni su hash. */
public record UsuarioResponse(Long id, String rut, String nombre, String apellido, String email, String rol,
                              Boolean activo, LocalDateTime fechaCreacion) {
}
