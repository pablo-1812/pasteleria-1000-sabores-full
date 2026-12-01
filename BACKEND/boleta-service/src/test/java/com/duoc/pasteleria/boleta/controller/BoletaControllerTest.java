package com.duoc.pasteleria.boleta.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duoc.pasteleria.boleta.config.JwtInterceptor;
import com.duoc.pasteleria.boleta.config.JwtService;
import com.duoc.pasteleria.boleta.dto.BoletaResponse;
import com.duoc.pasteleria.boleta.dto.BoletaResumenResponse;
import com.duoc.pasteleria.boleta.exception.ConflictException;
import com.duoc.pasteleria.boleta.exception.ForbiddenException;
import com.duoc.pasteleria.boleta.exception.GlobalExceptionHandler;
import com.duoc.pasteleria.boleta.service.BoletaService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class BoletaControllerTest {

    private static final String SECRETO = "clave-de-pruebas-con-al-menos-32-caracteres";
    private static final String COMPRA = "{\"items\":[{\"productoId\":1,\"cantidad\":2}]}";

    private BoletaService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(BoletaService.class);
        mvc = MockMvcBuilders.standaloneSetup(new BoletaController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .addMappedInterceptors(new String[] {"/api/v1/**"}, new JwtInterceptor(new JwtService(SECRETO)))
                .build();
    }

    private String bearer(long uid, String rol, String tipo) {
        String token = Jwts.builder()
                .subject("usuario@test.cl")
                .claim("uid", uid)
                .claim("rol", rol)
                .claim("type", tipo)
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .compact();
        return "Bearer " + token;
    }

    private BoletaResumenResponse resumen() {
        return new BoletaResumenResponse(1L, 7L, LocalDateTime.now(), 9000, "PAGADA");
    }

    @Test
    void comprar_sinToken_devuelve401() throws Exception {
        mvc.perform(post("/api/v1/boletas").contentType(MediaType.APPLICATION_JSON).content(COMPRA))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void comprar_conRefreshToken_devuelve401() throws Exception {
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(7, "CLIENTE", "refresh"))
                        .contentType(MediaType.APPLICATION_JSON).content(COMPRA))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void comprar_comoVendedor_devuelve403() throws Exception {
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(8, "VENDEDOR", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content(COMPRA))
                .andExpect(status().isForbidden());
    }

    @Test
    void comprar_comoCliente_usaElUidDelToken() throws Exception {
        when(service.comprar(any(), eq(7L))).thenReturn(
                new BoletaResponse(1L, 7L, LocalDateTime.now(), 9000, "PAGADA", List.of()));

        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(7, "CLIENTE", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content(COMPRA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(9000))
                .andExpect(jsonPath("$.usuarioId").value(7));
    }

    @Test
    void comprar_sinProductos_devuelve400ConMensaje() throws Exception {
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(7, "CLIENTE", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Debe incluir al menos un producto"));
    }

    @Test
    void comprar_conCantidadCero_devuelve400() throws Exception {
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(7, "CLIENTE", "access"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productoId\":1,\"cantidad\":0}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La cantidad debe ser mayor a 0"));
    }

    @Test
    void comprar_conStockInsuficiente_devuelve409() throws Exception {
        when(service.comprar(any(), eq(7L))).thenThrow(new ConflictException("Stock insuficiente"));

        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(7, "CLIENTE", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content(COMPRA))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Stock insuficiente"));
    }

    @Test
    void listar_comoCliente_devuelve403() throws Exception {
        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(7, "CLIENTE", "access")))
                .andExpect(status().isForbidden());
    }

    @Test
    void listar_comoVendedor_devuelve200() throws Exception {
        when(service.listarTodas()).thenReturn(List.of(resumen()));

        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(8, "VENDEDOR", "access")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].total").value(9000));
    }

    @Test
    void mias_comoCliente_filtraPorElUidDelToken() throws Exception {
        when(service.listarDeUsuario(7L)).thenReturn(List.of(resumen()));

        mvc.perform(get("/api/v1/boletas/mias").header("Authorization", bearer(7, "CLIENTE", "access")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usuarioId").value(7));
    }

    @Test
    void mias_comoVendedor_devuelve403() throws Exception {
        mvc.perform(get("/api/v1/boletas/mias").header("Authorization", bearer(8, "VENDEDOR", "access")))
                .andExpect(status().isForbidden());
    }

    @Test
    void obtener_clienteConBoletaAjena_devuelve403() throws Exception {
        when(service.obtener(5L, 7L, "CLIENTE")).thenThrow(new ForbiddenException("No tiene permisos para ver esta boleta"));

        mvc.perform(get("/api/v1/boletas/5").header("Authorization", bearer(7, "CLIENTE", "access")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void cambiarEstado_comoVendedor_devuelve403() throws Exception {
        mvc.perform(put("/api/v1/boletas/5").header("Authorization", bearer(8, "VENDEDOR", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ANULADA\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cambiarEstado_conEstadoInvalido_devuelve400() throws Exception {
        mvc.perform(put("/api/v1/boletas/5").header("Authorization", bearer(1, "ADMIN", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"OTRO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El estado debe ser PAGADA o ANULADA"));
    }

    @Test
    void cambiarEstado_comoAdmin_devuelve200() throws Exception {
        when(service.cambiarEstado(5L, "ANULADA")).thenReturn(
                new BoletaResumenResponse(5L, 7L, LocalDateTime.now(), 9000, "ANULADA"));

        mvc.perform(put("/api/v1/boletas/5").header("Authorization", bearer(1, "ADMIN", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ANULADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ANULADA"));
    }

    @Test
    void eliminar_comoAdmin_devuelve204() throws Exception {
        mvc.perform(delete("/api/v1/boletas/5").header("Authorization", bearer(1, "ADMIN", "access")))
                .andExpect(status().isNoContent());

        verify(service).eliminar(5L);
    }

    @Test
    void eliminar_comoCliente_devuelve403() throws Exception {
        mvc.perform(delete("/api/v1/boletas/5").header("Authorization", bearer(7, "CLIENTE", "access")))
                .andExpect(status().isForbidden());
    }
}
