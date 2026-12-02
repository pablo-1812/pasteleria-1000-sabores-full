package com.duoc.pasteleria.security;

import com.duoc.pasteleria.models.entities.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Genera y valida los JWT.
 *  - accessToken: dura jwt.expiration-minutes (15 minutos). Se manda en cada request.
 *  - refreshToken: dura jwt.refresh-expiration-days (7 días). Solo sirve para pedir un accessToken nuevo.
 * El claim "tipo" impide usar un refreshToken como si fuera accessToken (y al revés).
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long expiracionMinutos;
    private final long refreshExpiracionDias;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-minutes}") long expiracionMinutos,
                      @Value("${jwt.refresh-expiration-days}") long refreshExpiracionDias) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("jwt.secret debe tener al menos 32 caracteres");
        }
        this.clave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiracionMinutos = expiracionMinutos;
        this.refreshExpiracionDias = refreshExpiracionDias;
    }

    public String generarAccessToken(Usuario usuario) {
        return generar(usuario, TIPO_ACCESS, Duration.ofMinutes(expiracionMinutos));
    }

    public String generarRefreshToken(Usuario usuario) {
        return generar(usuario, TIPO_REFRESH, Duration.ofDays(refreshExpiracionDias));
    }

    public AuthUser validarAccessToken(String token) {
        return validar(token, TIPO_ACCESS);
    }

    public AuthUser validarRefreshToken(String token) {
        return validar(token, TIPO_REFRESH);
    }

    /** Duración del accessToken en minutos (15). */
    public long getExpiracionMinutos() {
        return expiracionMinutos;
    }

    private String generar(Usuario usuario, String tipo, Duration duracion) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("rol", usuario.getRol())
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracion.toMillis()))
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
            throw new TokenInvalidoException("Token vencido");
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
