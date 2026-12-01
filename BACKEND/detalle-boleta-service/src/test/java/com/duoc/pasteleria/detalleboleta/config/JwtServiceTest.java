package com.duoc.pasteleria.detalleboleta.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.duoc.pasteleria.detalleboleta.exception.UnauthorizedException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-pruebas-con-al-menos-32-caracteres";

    private final JwtService service = new JwtService(SECRETO);

    private String token(String secreto, String tipo, long vencimientoMs) {
        SecretKey clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject("cliente@test.cl")
                .claim("uid", 7)
                .claim("rol", "CLIENTE")
                .claim("type", tipo)
                .expiration(new Date(System.currentTimeMillis() + vencimientoMs))
                .signWith(clave)
                .compact();
    }

    @Test
    void tokenValido_devuelveLaSesion() {
        SesionUsuario sesion = service.validarAccessToken(token(SECRETO, "access", 60000));

        assertEquals(7L, sesion.uid());
        assertEquals("CLIENTE", sesion.rol());
        assertEquals("cliente@test.cl", sesion.email());
    }

    @Test
    void refreshTokenUsadoComoAccess_seRechaza() {
        assertThrows(UnauthorizedException.class,
                () -> service.validarAccessToken(token(SECRETO, "refresh", 60000)));
    }

    @Test
    void tokenVencido_seRechaza() {
        assertThrows(UnauthorizedException.class,
                () -> service.validarAccessToken(token(SECRETO, "access", -60000)));
    }

    @Test
    void firmaDeOtraClave_seRechaza() {
        assertThrows(UnauthorizedException.class,
                () -> service.validarAccessToken(token("otra-clave-distinta-con-32-caracteres-o-mas", "access", 60000)));
    }

    @Test
    void textoQueNoEsToken_seRechaza() {
        assertThrows(UnauthorizedException.class, () -> service.validarAccessToken("no-es-un-token"));
    }
}
