package com.duoc.pasteleria.usuario.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duoc.pasteleria.usuario.config.CorsConfig;
import com.duoc.pasteleria.usuario.config.security.JwtService;
import com.duoc.pasteleria.usuario.config.security.SecurityConfig;
import com.duoc.pasteleria.usuario.dto.AuthResponse;
import com.duoc.pasteleria.usuario.dto.UsuarioResponse;
import com.duoc.pasteleria.usuario.exception.GlobalExceptionHandler;
import com.duoc.pasteleria.usuario.exception.UnauthorizedException;
import com.duoc.pasteleria.usuario.service.AuthService;
import com.duoc.pasteleria.usuario.service.UsuarioService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {UsuarioController.class, AuthController.class})
@Import({SecurityConfig.class, JwtService.class, CorsConfig.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {
        "jwt.secret=clave-de-pruebas-con-mas-de-32-caracteres-123456",
        "app.internal-key=clave-interna-test",
        "cors.origins=http://localhost:5173"
})
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwt;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private AuthService authService;

    private String bearer(String rol) {
        return "Bearer " + jwt.generarAccessToken(1L, "x@x.cl", rol);
    }

    // ---------- 401: sin token ----------
    @Test
    void listarUsuarios_sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void listarUsuarios_conTokenInvalido_devuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer basura"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarUsuarios_conRefreshTokenComoAccess_devuelve401() throws Exception {
        String refresh = jwt.generarRefreshToken(1L, "x@x.cl", "ADMIN");
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + refresh))
                .andExpect(status().isUnauthorized());
    }

    // ---------- 403: rol incorrecto ----------
    @Test
    void listarUsuarios_comoCliente_devuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", bearer("CLIENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void listarUsuarios_comoVendedor_devuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", bearer("VENDEDOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void eliminarUsuario_comoCliente_devuelve403() throws Exception {
        mockMvc.perform(delete("/api/v1/usuarios/2").header("Authorization", bearer("CLIENTE")))
                .andExpect(status().isForbidden());
    }

    // ---------- 200: rol correcto ----------
    @Test
    void listarUsuarios_comoAdmin_devuelve200() throws Exception {
        when(usuarioService.listar()).thenReturn(List.of(
                new UsuarioResponse(1L, null, "Admin", "Mil Sabores", "admin@milsabores.cl", "ADMIN", true, null)));

        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", bearer("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("admin@milsabores.cl"));
    }

    // ---------- rutas públicas de auth ----------
    @Test
    void login_esPublico_yCredencialesInvalidasDevuelve401() throws Exception {
        when(authService.login(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new UnauthorizedException("Credenciales inválidas"));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@a.cl\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales inválidas"));
    }

    @Test
    void login_sinCuerpoValido_devuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_esPublico_yDevuelve201() throws Exception {
        when(authService.register(org.mockito.ArgumentMatchers.any())).thenReturn(
                new UsuarioResponse(10L, null, "Ana", "Pérez", "ana@correo.cl", "CLIENTE", true, null));

        mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"apellido\":\"Pérez\",\"email\":\"ana@correo.cl\","
                                + "\"password\":\"Clave1234\",\"rol\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }
}
