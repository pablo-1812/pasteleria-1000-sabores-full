package com.duoc.pasteleria.usuario.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Protege /api/v1/internal/** (llamadas entre servicios): exige el header X-Internal-Key correcto.
 * Misma lógica que el filtro de producto-service; aquí se crea desde SecurityConfig (no es @Component)
 * para que quede una sola vez dentro de la cadena de Spring Security.
 */
public class InternalKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Internal-Key";
    public static final String PREFIJO = "/api/v1/internal/";

    private final String internalKey;

    public InternalKeyFilter(String internalKey) {
        this.internalKey = internalKey == null ? "" : internalKey;
    }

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
            JsonErrorWriter.escribir(request, response, HttpServletResponse.SC_FORBIDDEN, "Forbidden",
                    "Clave interna inválida o ausente");
            return;
        }
        chain.doFilter(request, response);
    }
}
