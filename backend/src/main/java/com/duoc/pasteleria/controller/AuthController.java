package com.duoc.pasteleria.controller;

import com.duoc.pasteleria.models.dto.AuthResponse;
import com.duoc.pasteleria.models.dto.LoginRequest;
import com.duoc.pasteleria.models.dto.RefreshRequest;
import com.duoc.pasteleria.models.dto.RegisterRequest;
import com.duoc.pasteleria.models.dto.UsuarioResponse;
import com.duoc.pasteleria.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro, login y renovación de tokens (público)")
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    @Operation(summary = "Registrar cliente (siempre rol CLIENTE). 409 si el email ya existe")
    public ResponseEntity<UsuarioResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión. Devuelve accessToken (15 min) y refreshToken (7 días)")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar tokens con un refreshToken válido")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return service.refresh(request);
    }
}
