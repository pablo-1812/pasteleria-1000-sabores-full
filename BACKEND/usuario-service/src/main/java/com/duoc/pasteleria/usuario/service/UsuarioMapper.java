package com.duoc.pasteleria.usuario.service;

import com.duoc.pasteleria.usuario.dto.UsuarioResponse;
import com.duoc.pasteleria.usuario.model.Usuario;

final class UsuarioMapper {

    private UsuarioMapper() {
    }

    static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRut(), u.getNombre(), u.getApellido(), u.getEmail(),
                u.getRol(), u.getActivo(), u.getFechaCreacion());
    }
}
