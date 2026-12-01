package com.duoc.pasteleria.detalleboleta.config;

import com.duoc.pasteleria.detalleboleta.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {

    private static final String MENSAJE = "Token ausente, inválido o vencido";

    private final SecretKey clave;

    public JwtService(@Value("${jwt.secret}") String secreto) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    public SesionUsuario validarAccessToken(String token) {
        Claims claims;
        try {
            claims = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException(MENSAJE);
        }
        Object uid = claims.get("uid");
        Object rol = claims.get("rol");
        if (!"access".equals(claims.get("type")) || !(uid instanceof Number) || !(rol instanceof String)) {
            throw new UnauthorizedException(MENSAJE);
        }
        return new SesionUsuario(((Number) uid).longValue(), claims.getSubject(), (String) rol);
    }
}
