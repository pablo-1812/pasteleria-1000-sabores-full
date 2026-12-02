package com.duoc.pasteleria.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.duoc.pasteleria.models.entities.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-32-caracteres-123";

    private final JwtService jwtService = new JwtService(SECRETO, 15, 7);

    private Usuario usuario() {
        return Usuario.builder().id(5L).email("cliente@milsabores.cl").rol("CLIENTE").build();
    }

    private Claims leer(String token) {
        return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .build().parseSignedClaims(token).getPayload();
    }

    @Test
    void elAccessTokenDura15Minutos() {
        Claims claims = leer(jwtService.generarAccessToken(usuario()));
        long duracionMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertEquals(15 * 60 * 1000L, duracionMs);
        assertEquals(15, jwtService.getExpiracionMinutos());
    }

    @Test
    void elRefreshTokenDura7Dias() {
        Claims claims = leer(jwtService.generarRefreshToken(usuario()));
        long duracionMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertEquals(7L * 24 * 60 * 60 * 1000, duracionMs);
    }

    @Test
    void validaElAccessTokenYDevuelveElUsuario() {
        AuthUser user = jwtService.validarAccessToken(jwtService.generarAccessToken(usuario()));
        assertEquals(5L, user.id());
        assertEquals("cliente@milsabores.cl", user.email());
        assertEquals("CLIENTE", user.rol());
    }

    @Test
    void noAceptaUnRefreshTokenComoAccessToken() {
        String refresh = jwtService.generarRefreshToken(usuario());
        assertThrows(TokenInvalidoException.class, () -> jwtService.validarAccessToken(refresh));
    }

    @Test
    void rechazaTokenFirmadoConOtraClave() {
        JwtService otro = new JwtService("otra-clave-distinta-tambien-de-32-caracteres!", 15, 7);
        String token = otro.generarAccessToken(usuario());
        assertThrows(TokenInvalidoException.class, () -> jwtService.validarAccessToken(token));
    }

    @Test
    void rechazaTokenVencido() {
        JwtService vencido = new JwtService(SECRETO, -1, 7); // expira hace 1 minuto
        String token = vencido.generarAccessToken(usuario());
        TokenInvalidoException e = assertThrows(TokenInvalidoException.class,
                () -> jwtService.validarAccessToken(token));
        assertTrue(e.getMessage().contains("vencido"));
    }
}
