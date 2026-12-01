package com.duoc.pasteleria.detalleboleta.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class InternalKeyFilterTest {

    private MockHttpServletRequest request(String uri, String clave) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", uri);
        request.setRequestURI(uri);
        if (clave != null) {
            request.addHeader("X-Internal-Key", clave);
        }
        return request;
    }

    private MockHttpServletResponse ejecutar(InternalKeyFilter filtro, MockHttpServletRequest request,
            MockFilterChain cadena) throws ServletException, IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filtro.doFilter(request, response, cadena);
        return response;
    }

    @Test
    void rutaInternaConClaveCorrecta_pasa() throws Exception {
        MockFilterChain cadena = new MockFilterChain();

        MockHttpServletResponse response = ejecutar(new InternalKeyFilter("secreta"),
                request("/api/v1/internal/detalles-boleta", "secreta"), cadena);

        assertEquals(200, response.getStatus());
        assertNotNull(cadena.getRequest());
    }

    @Test
    void rutaInternaSinClave_devuelve403() throws Exception {
        MockFilterChain cadena = new MockFilterChain();

        MockHttpServletResponse response = ejecutar(new InternalKeyFilter("secreta"),
                request("/api/v1/internal/detalles-boleta", null), cadena);

        assertEquals(403, response.getStatus());
        assertNull(cadena.getRequest());
    }

    @Test
    void rutaInternaConClaveIncorrecta_devuelve403() throws Exception {
        MockFilterChain cadena = new MockFilterChain();

        MockHttpServletResponse response = ejecutar(new InternalKeyFilter("secreta"),
                request("/api/v1/internal/detalles-boleta", "otra"), cadena);

        assertEquals(403, response.getStatus());
        assertNull(cadena.getRequest());
    }

    @Test
    void sinClaveConfigurada_rechazaTodo() throws Exception {
        MockFilterChain cadena = new MockFilterChain();

        MockHttpServletResponse response = ejecutar(new InternalKeyFilter(""),
                request("/api/v1/internal/detalles-boleta", ""), cadena);

        assertEquals(403, response.getStatus());
    }

    @Test
    void rutaPublica_noExigeClaveInterna() throws Exception {
        MockFilterChain cadena = new MockFilterChain();

        MockHttpServletResponse response = ejecutar(new InternalKeyFilter("secreta"),
                request("/api/v1/detalles-boleta", null), cadena);

        assertEquals(200, response.getStatus());
        assertNotNull(cadena.getRequest());
    }
}
