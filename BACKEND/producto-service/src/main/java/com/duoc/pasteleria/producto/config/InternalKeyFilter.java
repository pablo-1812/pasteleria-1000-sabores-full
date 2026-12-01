package com.duoc.pasteleria.producto.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Protege las rutas /api/v1/internal/** (llamadas entre servicios).
 * Solo deja pasar las solicitudes con el header X-Internal-Key correcto.
 */
@Component
public class InternalKeyFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-Internal-Key";
    private static final String PREFIJO = "/api/v1/internal/";

    @Value("${app.internal-key}")
    private String internalKey;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith(PREFIJO);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String enviada = request.getHeader(HEADER);
        boolean valida = enviada != null && !internalKey.isBlank()
                && MessageDigest.isEqual(enviada.getBytes(StandardCharsets.UTF_8),
                        internalKey.getBytes(StandardCharsets.UTF_8));
        if (!valida) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"status\":403,\"error\":\"Forbidden\","
                    + "\"message\":\"Clave interna inválida o ausente\",\"path\":\""
                    + request.getRequestURI() + "\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
