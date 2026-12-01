package com.duoc.pasteleria.usuario.config.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

/** Sin token o token inválido en una ruta protegida: 401 en JSON. */
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        JsonErrorWriter.escribir(request, response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized",
                "Token ausente, inválido o vencido");
    }
}
