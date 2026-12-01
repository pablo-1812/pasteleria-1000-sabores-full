package com.duoc.pasteleria.usuario.service;

import com.duoc.pasteleria.usuario.config.security.AuthUser;
import com.duoc.pasteleria.usuario.config.security.JwtService;
import com.duoc.pasteleria.usuario.config.security.TokenInvalidoException;
import com.duoc.pasteleria.usuario.dto.AuthResponse;
import com.duoc.pasteleria.usuario.dto.LoginRequest;
import com.duoc.pasteleria.usuario.dto.RefreshRequest;
import com.duoc.pasteleria.usuario.dto.RegisterRequest;
import com.duoc.pasteleria.usuario.dto.UsuarioResponse;
import com.duoc.pasteleria.usuario.exception.ConflictException;
import com.duoc.pasteleria.usuario.exception.UnauthorizedException;
import com.duoc.pasteleria.usuario.model.Rol;
import com.duoc.pasteleria.usuario.model.Usuario;
import com.duoc.pasteleria.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    /** Mensaje único para cualquier fallo de login: no revela si el email existe ni si el usuario está inactivo. */
    static final String CREDENCIALES_INVALIDAS = "Credenciales inválidas";

    /** Hash BCrypt de relleno: se compara igual cuando el email no existe, para no delatarlo por el tiempo de respuesta. */
    private static final String HASH_RELLENO = "$2a$10$ZGA8DiRkIJ3srYEACYi1hOjv56MpAzN5JSs66D/.F4rsBqQHwKLr.";

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Registro público: SIEMPRE crea un CLIENTE activo, sin importar lo que envíe el cliente. */
    @Transactional
    public UsuarioResponse register(RegisterRequest request) {
        String email = normalizarEmail(request.email());
        String rut = normalizarRut(request.rut());
        if (repository.existsByEmail(email)) {
            throw new ConflictException("Ya existe un usuario con ese email");
        }
        if (rut != null && repository.existsByRut(rut)) {
            throw new ConflictException("Ya existe un usuario con ese RUT");
        }
        Usuario usuario = Usuario.builder()
                .rut(rut)
                .nombre(request.nombre().trim())
                .apellido(request.apellido().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .rol(Rol.CLIENTE.name())
                .activo(Boolean.TRUE)
                .build();
        try {
            return UsuarioMapper.toResponse(repository.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException e) {
            // Dos registros simultáneos con el mismo email: gana la restricción UNIQUE de la BDD.
            throw new ConflictException("Ya existe un usuario con ese email o RUT");
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = repository.findByEmail(normalizarEmail(request.email())).orElse(null);
        if (usuario == null) {
            passwordEncoder.matches(request.password(), HASH_RELLENO);
            throw new UnauthorizedException(CREDENCIALES_INVALIDAS);
        }
        if (!passwordEncoder.matches(request.password(), usuario.getPassword())
                || !Boolean.TRUE.equals(usuario.getActivo())) {
            throw new UnauthorizedException(CREDENCIALES_INVALIDAS);
        }
        return construirRespuesta(usuario);
    }

    /** Cambia un refreshToken válido por un par nuevo de tokens. Verifica que el usuario siga existiendo y activo. */
    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshRequest request) {
        AuthUser autenticado;
        try {
            autenticado = jwtService.validarRefreshToken(request.refreshToken());
        } catch (TokenInvalidoException e) {
            throw new UnauthorizedException("Refresh token inválido o vencido");
        }
        Usuario usuario = repository.findById(autenticado.id())
                .filter(u -> Boolean.TRUE.equals(u.getActivo()))
                .orElseThrow(() -> new UnauthorizedException("Refresh token inválido o vencido"));
        return construirRespuesta(usuario);
    }

    private AuthResponse construirRespuesta(Usuario u) {
        return new AuthResponse(
                jwtService.generarAccessToken(u.getId(), u.getEmail(), u.getRol()),
                jwtService.generarRefreshToken(u.getId(), u.getEmail(), u.getRol()),
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                UsuarioMapper.toResponse(u));
    }

    static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    static String normalizarRut(String rut) {
        return (rut == null || rut.isBlank()) ? null : rut.trim().toUpperCase();
    }
}
