package com.duoc.pasteleria.detalleboleta.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duoc.pasteleria.detalleboleta.config.InternalKeyFilter;
import com.duoc.pasteleria.detalleboleta.config.JwtInterceptor;
import com.duoc.pasteleria.detalleboleta.config.JwtService;
import com.duoc.pasteleria.detalleboleta.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.detalleboleta.exception.GlobalExceptionHandler;
import com.duoc.pasteleria.detalleboleta.exception.NotFoundException;
import com.duoc.pasteleria.detalleboleta.service.DetalleBoletaService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class DetalleBoletaControllerTest {

    private static final String SECRETO = "clave-de-pruebas-con-al-menos-32-caracteres";
    private static final String CLAVE_INTERNA = "clave-interna-test";

    private DetalleBoletaService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(DetalleBoletaService.class);
        JwtInterceptor jwt = new JwtInterceptor(new JwtService(SECRETO));
        mvc = MockMvcBuilders
                .standaloneSetup(new DetalleBoletaController(service), new DetalleBoletaInternoController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .addMappedInterceptors(new String[] {"/api/v1/detalles-boleta/**"}, jwt)
                .addFilters(new InternalKeyFilter(CLAVE_INTERNA))
                .build();
    }

    private String bearer(String rol, String tipo) {
        String token = Jwts.builder()
                .subject("usuario@test.cl")
                .claim("uid", 1)
                .claim("rol", rol)
                .claim("type", tipo)
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .compact();
        return "Bearer " + token;
    }

    @Test
    void listar_sinToken_devuelve401() throws Exception {
        mvc.perform(get("/api/v1/detalles-boleta"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listar_conRefreshToken_devuelve401() throws Exception {
        mvc.perform(get("/api/v1/detalles-boleta").header("Authorization", bearer("ADMIN", "refresh")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listar_comoCliente_devuelve403() throws Exception {
        mvc.perform(get("/api/v1/detalles-boleta").header("Authorization", bearer("CLIENTE", "access")))
                .andExpect(status().isForbidden());
    }

    @Test
    void listar_comoVendedor_devuelve200() throws Exception {
        when(service.listar()).thenReturn(List.of(new DetalleBoletaResponse(1L, 5L, 2L, 2, 5000, 10000)));

        mvc.perform(get("/api/v1/detalles-boleta").header("Authorization", bearer("VENDEDOR", "access")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subtotal").value(10000));
    }

    @Test
    void crear_comoVendedor_devuelve403() throws Exception {
        String body = "{\"boletaId\":1,\"productoId\":2,\"cantidad\":1,\"precioUnitario\":1000}";

        mvc.perform(post("/api/v1/detalles-boleta").header("Authorization", bearer("VENDEDOR", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void crear_conCantidadCero_devuelve400ConMensaje() throws Exception {
        String body = "{\"boletaId\":1,\"productoId\":2,\"cantidad\":0,\"precioUnitario\":1000}";

        mvc.perform(post("/api/v1/detalles-boleta").header("Authorization", bearer("ADMIN", "access"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La cantidad debe ser mayor a 0"));
    }

    @Test
    void obtener_inexistente_devuelve404() throws Exception {
        when(service.obtener(99L)).thenThrow(new NotFoundException("Detalle de boleta no encontrado: 99"));

        mvc.perform(get("/api/v1/detalles-boleta/99").header("Authorization", bearer("ADMIN", "access")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void interno_sinClave_devuelve403() throws Exception {
        mvc.perform(get("/api/v1/internal/detalles-boleta/boleta/5"))
                .andExpect(status().isForbidden());
    }

    @Test
    void interno_crearLoteConClave_devuelve201() throws Exception {
        when(service.crearLote(any())).thenReturn(List.of(new DetalleBoletaResponse(1L, 5L, 2L, 2, 5000, 10000)));
        String body = "{\"boletaId\":5,\"items\":[{\"productoId\":2,\"cantidad\":2,\"precioUnitario\":5000}]}";

        mvc.perform(post("/api/v1/internal/detalles-boleta").header("X-Internal-Key", CLAVE_INTERNA)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].subtotal").value(10000));
    }

    @Test
    void interno_loteSinItems_devuelve400() throws Exception {
        mvc.perform(post("/api/v1/internal/detalles-boleta").header("X-Internal-Key", CLAVE_INTERNA)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"boletaId\":5,\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Debe enviar al menos un detalle"));
    }

    @Test
    void interno_borrarPorBoletaConClave_devuelve204() throws Exception {
        mvc.perform(delete("/api/v1/internal/detalles-boleta/boleta/5").header("X-Internal-Key", CLAVE_INTERNA))
                .andExpect(status().isNoContent());

        verify(service).eliminarPorBoleta(5L);
    }
}
