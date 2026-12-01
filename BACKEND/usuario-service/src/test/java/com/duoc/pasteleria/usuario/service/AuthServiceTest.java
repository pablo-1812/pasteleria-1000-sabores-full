package com.duoc.pasteleria.usuario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.duoc.pasteleria.usuario.config.security.JwtService;
import com.duoc.pasteleria.usuario.dto.AuthResponse;
import com.duoc.pasteleria.usuario.dto.LoginRequest;
import com.duoc.pasteleria.usuario.dto.RefreshRequest;
import com.duoc.pasteleria.usuario.dto.RegisterRequest;
import com.duoc.pasteleria.usuario.dto.UsuarioResponse;
import com.duoc.pasteleria.usuario.exception.ConflictException;
import com.duoc.pasteleria.usuario.exception.UnauthorizedException;
import com.duoc.pasteleria.usuario.model.Usuario;
import com.duoc.pasteleria.usuario.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository repository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwt = new JwtService("clave-de-pruebas-con-mas-de-32-caracteres-123456", 900_000, 604_800_000);
    private AuthService service;

    @BeforeEach
    void preparar() {
        service = new AuthService(repository, encoder, jwt);
    }

    private Usuario usuario(boolean activo) {
        return Usuario.builder().id(5L).nombre("Ana").apellido("Pérez").email("ana@correo.cl")
                .password(encoder.encode("Clave1234")).rol("CLIENTE").activo(activo).build();
    }

    // ---------- login ----------
    @Test
    void login_correcto_devuelveTokensYUsuario() {
        when(repository.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario(true)));

        AuthResponse r = service.login(new LoginRequest("  Ana@Correo.cl ", "Clave1234"));

        assertNotNull(r.accessToken());
        assertNotNull(r.refreshToken());
        assertEquals("Bearer", r.tokenType());
        assertEquals("CLIENTE", r.usuario().rol());
        assertEquals(5L, jwt.validarAccessToken(r.accessToken()).id());
    }

    @Test
    void login_contrasenaIncorrecta_lanza401Generico() {
        when(repository.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario(true)));

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequest("ana@correo.cl", "otra-clave")));

        assertEquals("Credenciales inválidas", ex.getMessage());
    }

    @Test
    void login_emailInexistente_lanzaElMismoMensajeGenerico() {
        when(repository.findByEmail("nadie@correo.cl")).thenReturn(Optional.empty());

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequest("nadie@correo.cl", "Clave1234")));

        assertEquals("Credenciales inválidas", ex.getMessage());
    }

    @Test
    void login_usuarioInactivo_noPuedeEntrarAunqueLaClaveSeaCorrecta() {
        when(repository.findByEmail("ana@correo.cl")).thenReturn(Optional.of(usuario(false)));

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> service.login(new LoginRequest("ana@correo.cl", "Clave1234")));

        assertEquals("Credenciales inválidas", ex.getMessage());
    }

    // ---------- register ----------
    @Test
    void register_emailDuplicado_lanzaConflicto() {
        when(repository.existsByEmail("ana@correo.cl")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.register(
                new RegisterRequest(null, "Ana", "Pérez", "ana@correo.cl", "Clave1234")));

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void register_siempreCreaClienteActivoConContrasenaEnBcrypt() {
        when(repository.existsByEmail("nuevo@correo.cl")).thenReturn(false);
        when(repository.saveAndFlush(any(Usuario.class))).thenAnswer(i -> {
            Usuario u = i.getArgument(0);
            u.setId(9L);
            return u;
        });

        UsuarioResponse r = service.register(new RegisterRequest(null, "Luis", "Soto", "Nuevo@Correo.cl", "Clave1234"));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).saveAndFlush(captor.capture());
        Usuario guardado = captor.getValue();
        assertEquals("CLIENTE", guardado.getRol());
        assertEquals(Boolean.TRUE, guardado.getActivo());
        assertEquals("nuevo@correo.cl", guardado.getEmail());
        assertNotEquals("Clave1234", guardado.getPassword());
        assertEquals(true, encoder.matches("Clave1234", guardado.getPassword()));
        assertEquals("CLIENTE", r.rol());
    }

    // ---------- refresh ----------
    @Test
    void refresh_conRefreshTokenValido_entregaTokensNuevos() {
        String refresh = jwt.generarRefreshToken(5L, "ana@correo.cl", "CLIENTE");
        when(repository.findById(5L)).thenReturn(Optional.of(usuario(true)));

        AuthResponse r = service.refresh(new RefreshRequest(refresh));

        assertNotNull(r.accessToken());
    }

    @Test
    void refresh_conAccessToken_esRechazado() {
        String access = jwt.generarAccessToken(5L, "ana@correo.cl", "CLIENTE");

        assertThrows(UnauthorizedException.class, () -> service.refresh(new RefreshRequest(access)));
    }

    @Test
    void refresh_deUsuarioQueYaFueDesactivado_esRechazado() {
        String refresh = jwt.generarRefreshToken(5L, "ana@correo.cl", "CLIENTE");
        when(repository.findById(5L)).thenReturn(Optional.of(usuario(false)));

        assertThrows(UnauthorizedException.class, () -> service.refresh(new RefreshRequest(refresh)));
    }
}
