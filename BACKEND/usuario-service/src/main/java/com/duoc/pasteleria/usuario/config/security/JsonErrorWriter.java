package com.duoc.pasteleria.usuario.config.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

/** Escribe errores de seguridad con el mismo formato ApiError que usan los GlobalExceptionHandler. */
final class JsonErrorWriter {

    private JsonErrorWriter() {
    }

    static void escribir(HttpServletRequest request, HttpServletResponse response, int status, String error,
                         String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + status
                + ",\"error\":\"" + error + "\",\"message\":\"" + mensaje + "\",\"path\":\""
                + request.getRequestURI() + "\"}");
    }
}
