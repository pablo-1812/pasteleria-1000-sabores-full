package com.duoc.pasteleria.usuario.config.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class JwtService {

    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.access-expiration-ms:900000}") long accessExpirationMs,
                      @Value("${jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("jwt.secret debe tener al menos 32 caracteres");
        }
        this.clave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpirationMs = accessExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generarAccessToken(Long id, String email, String rol) {
        return generar(id, email, rol, TIPO_ACCESS, accessExpirationMs);
    }

    public String generarRefreshToken(Long id, String email, String rol) {
        return generar(id, email, rol, TIPO_REFRESH, refreshExpirationMs);
    }


    public AuthUser validarAccessToken(String token) {
        return validar(token, TIPO_ACCESS);
    }

    public AuthUser validarRefreshToken(String token) {
        return validar(token, TIPO_REFRESH);
    }

    public long getAccessExpirationSeconds() {
        return accessExpirationMs / 1000;
    }

    private String generar(Long id, String email, String rol, String tipo, long duracionMs) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(id))
                .claim("email", email)
                .claim("rol", rol)
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs))
                .signWith(clave)
                .compact();
    }

    private AuthUser validar(String token, String tipoEsperado) {
        if (token == null || token.isBlank()) {
            throw new TokenInvalidoException("Token ausente");
        }
        Claims claims;
        try {
            claims = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        } catch (ExpiredJwtException e) {
            throw new TokenInvalidoException("Token vencido", true);
        } catch (JwtException | IllegalArgumentException e) {
            throw new TokenInvalidoException("Token inválido");
        }
        if (!tipoEsperado.equals(claims.get("tipo", String.class))) {
            throw new TokenInvalidoException("Tipo de token incorrecto");
        }
        try {
            return new AuthUser(Long.valueOf(claims.getSubject()),
                    claims.get("email", String.class), claims.get("rol", String.class));
        } catch (NumberFormatException e) {
            throw new TokenInvalidoException("Token inválido");
        }
    }
}
