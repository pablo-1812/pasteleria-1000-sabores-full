package com.duoc.pasteleria.usuario.controller;

import com.duoc.pasteleria.usuario.config.security.AuthUser;
import com.duoc.pasteleria.usuario.dto.UsuarioCreateRequest;
import com.duoc.pasteleria.usuario.dto.UsuarioResponse;
import com.duoc.pasteleria.usuario.dto.UsuarioUpdateRequest;
import com.duoc.pasteleria.usuario.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "CRUD de usuarios (solo ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService service;

    @GetMapping
    @Operation(summary = "Listar usuarios (ADMIN)")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un usuario por id (ADMIN)")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear usuario con rol a elección (ADMIN). 409 si el email ya existe")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario (ADMIN). La contraseña es opcional")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest request,
                                      @AuthenticationPrincipal AuthUser actual) {
        return service.actualizar(id, request, actual == null ? null : actual.id());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario (ADMIN). 409 si es el propio usuario o tiene boletas")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal AuthUser actual) {
        service.eliminar(id, actual == null ? null : actual.id());
        return ResponseEntity.noContent().build();
    }
}
