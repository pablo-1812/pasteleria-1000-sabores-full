package com.duoc.pasteleria.usuario.config.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

/** Token válido pero rol insuficiente: 403 en JSON. */
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        JsonErrorWriter.escribir(request, response, HttpServletResponse.SC_FORBIDDEN, "Forbidden",
                "No tienes permisos para esta operación");
    }
}
