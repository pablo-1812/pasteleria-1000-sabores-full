package com.duoc.pasteleria.integracion;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Pruebas de integración: levantan la aplicación completa (controladores + seguridad JWT + JPA)
 * sobre una base H2 en memoria cargada con data.sql, y prueban los endpoints como lo haría el frontend.
 */
@SpringBootTest
class ApiIntegracionTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    private String login(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    // ===== Autenticación =====

    @Test
    void loginCorrectoDevuelveTokensYExpiracionDe15Minutos() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@milsabores.cl\",\"password\":\"Admin123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.expiraEnMinutos").value(15))
                .andExpect(jsonPath("$.usuario.rol").value("ADMIN"));
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@milsabores.cl\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshTokenEntregaUnAccessTokenNuevo() throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"cliente@milsabores.cl\",\"password\":\"Cliente123!\"}"))
                .andReturn().getResponse().getContentAsString();
        String refresh = JsonPath.read(body, "$.refreshToken");

        mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void registroCreaSiempreUnCliente() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"apellido\":\"Pérez\",\"email\":\"ana.test@duocuc.cl\","
                                + "\"password\":\"Clave1234\",\"rol\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    // ===== Seguridad por rol =====

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(16)));
        mvc.perform(get("/api/v1/categorias")).andExpect(status().isOk());
    }

    @Test
    void sinTokenNoSePuedeCrearCategoria() throws Exception {
        mvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Sin token\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeListarUsuarios() throws Exception {
        String token = login("cliente@milsabores.cl", "Cliente123!");
        mvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorPuedeVerBoletasPeroNoCrearProductos() throws Exception {
        String token = login("vendedor@milsabores.cl", "Vendedor123!");
        mvc.perform(get("/api/v1/boletas").header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"X1\",\"nombre\":\"X\",\"categoriaId\":1,\"precio\":1000,\"stock\":1}"))
                .andExpect(status().isForbidden());
    }

    // ===== CRUD =====

    @Test
    void adminHaceCrudCompletoDeCategoria() throws Exception {
        String token = login("admin@milsabores.cl", "Admin123!");

        String creada = mvc.perform(post("/api/v1/categorias").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Galletas Test\",\"descripcion\":\"Prueba\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(creada, "$.id");

        mvc.perform(put("/api/v1/categorias/" + id).header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Galletas Test 2\",\"descripcion\":\"Editada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Galletas Test 2"));

        mvc.perform(delete("/api/v1/categorias/" + id).header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/categorias/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void noSePuedeEliminarCategoriaConProductos() throws Exception {
        String token = login("admin@milsabores.cl", "Admin123!");
        mvc.perform(delete("/api/v1/categorias/1").header("Authorization", bearer(token)))
                .andExpect(status().isConflict());
    }

    @Test
    void productoConDatosInvalidosDevuelve400() throws Exception {
        String token = login("admin@milsabores.cl", "Admin123!");
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"\",\"nombre\":\"\",\"categoriaId\":1,\"precio\":-5,\"stock\":1}"))
                .andExpect(status().isBadRequest());
    }

    // ===== Compra =====

    @Test
    void clienteCompraConCuponYMensajeYSeDescuentaStock() throws Exception {
        String token = login("cliente@milsabores.cl", "Cliente123!");
        String antes = mvc.perform(get("/api/v1/productos/5")).andReturn().getResponse().getContentAsString();
        int stockAntes = JsonPath.read(antes, "$.stock");

        // Producto 5 = Mousse de Chocolate, $5.000. 2 unidades = $10.000, con DULCE10 (10%) = $9.000
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productoId\":5,\"cantidad\":2,\"mensaje\":\"Feliz día\"}],"
                                + "\"cupon\":\"dulce10\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(10000))
                .andExpect(jsonPath("$.descuento").value(1000))
                .andExpect(jsonPath("$.total").value(9000))
                .andExpect(jsonPath("$.cupon").value("DULCE10"))
                .andExpect(jsonPath("$.detalles[0].mensaje").value("Feliz día"));

        mvc.perform(get("/api/v1/productos/5"))
                .andExpect(jsonPath("$.stock").value(stockAntes - 2));
        mvc.perform(get("/api/v1/boletas/mias").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void compraSinStockDevuelve409() throws Exception {
        String token = login("cliente@milsabores.cl", "Cliente123!");
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productoId\":16,\"cantidad\":99}]}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cuponInvalidoDevuelve400YCuponValidoSeConsulta() throws Exception {
        String token = login("cliente@milsabores.cl", "Cliente123!");
        mvc.perform(post("/api/v1/boletas").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productoId\":9,\"cantidad\":1}],\"cupon\":\"NOEXISTE\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/cupones/FELICES50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porcentaje").value(50));
        mvc.perform(get("/api/v1/cupones/NOEXISTE")).andExpect(status().isNotFound());
    }
}
