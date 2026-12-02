package com.duoc.pasteleria.services;

import com.duoc.pasteleria.exception.ConflictException;
import com.duoc.pasteleria.exception.UnauthorizedException;
import com.duoc.pasteleria.models.dto.AuthResponse;
import com.duoc.pasteleria.models.dto.LoginRequest;
import com.duoc.pasteleria.models.dto.RefreshRequest;
import com.duoc.pasteleria.models.dto.RegisterRequest;
import com.duoc.pasteleria.models.dto.UsuarioResponse;
import com.duoc.pasteleria.models.entities.Rol;
import com.duoc.pasteleria.models.entities.Usuario;
import com.duoc.pasteleria.repository.UsuarioRepository;
import com.duoc.pasteleria.security.AuthUser;
import com.duoc.pasteleria.security.JwtService;
import com.duoc.pasteleria.security.TokenInvalidoException;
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

    /** Hash de relleno: se compara igual cuando el email no existe, para no delatarlo por el tiempo de respuesta. */
    private static final String HASH_RELLENO = "$2a$10$ZGA8DiRkIJ3srYEACYi1hOjv56MpAzN5JSs66D/.F4rsBqQHwKLr.";

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Registro público: SIEMPRE crea un CLIENTE activo, sin importar lo que envíe el frontend. */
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
            return Mapper.usuario(repository.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException e) {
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
                jwtService.generarAccessToken(u),
                jwtService.generarRefreshToken(u),
                "Bearer",
                jwtService.getExpiracionMinutos(),
                Mapper.usuario(u));
    }

    static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    static String normalizarRut(String rut) {
        return (rut == null || rut.isBlank()) ? null : rut.trim().toUpperCase();
    }
}
