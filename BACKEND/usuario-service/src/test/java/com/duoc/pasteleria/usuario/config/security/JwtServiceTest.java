package com.duoc.pasteleria.usuario.config.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "clave-de-pruebas-con-mas-de-32-caracteres-123456";
    private final JwtService jwt = new JwtService(SECRET, 900_000, 604_800_000);

    @Test
    void generaYValidaAccessToken() {
        String token = jwt.generarAccessToken(7L, "ana@correo.cl", "VENDEDOR");

        AuthUser usuario = jwt.validarAccessToken(token);

        assertEquals(7L, usuario.id());
        assertEquals("ana@correo.cl", usuario.email());
        assertEquals("VENDEDOR", usuario.rol());
    }

    @Test
    void generaYValidaRefreshToken() {
        String token = jwt.generarRefreshToken(7L, "ana@correo.cl", "CLIENTE");

        assertEquals(7L, jwt.validarRefreshToken(token).id());
    }

    @Test
    void tokenVencido_lanzaExcepcionMarcadaComoExpirada() {
        JwtService conExpiracionNegativa = new JwtService(SECRET, -1_000, -1_000);
        String vencido = conExpiracionNegativa.generarAccessToken(1L, "a@a.cl", "ADMIN");

        TokenInvalidoException ex = assertThrows(TokenInvalidoException.class, () -> jwt.validarAccessToken(vencido));

        assertTrue(ex.isExpirado());
    }

    @Test
    void refreshTokenUsadoComoAccessToken_esRechazado() {
        String refresh = jwt.generarRefreshToken(1L, "a@a.cl", "ADMIN");

        TokenInvalidoException ex = assertThrows(TokenInvalidoException.class, () -> jwt.validarAccessToken(refresh));

        assertFalse(ex.isExpirado());
        assertEquals("Tipo de token incorrecto", ex.getMessage());
    }

    @Test
    void accessTokenUsadoComoRefreshToken_esRechazado() {
        String access = jwt.generarAccessToken(1L, "a@a.cl", "ADMIN");

        assertThrows(TokenInvalidoException.class, () -> jwt.validarRefreshToken(access));
    }

    @Test
    void tokenFirmadoConOtraClave_esRechazado() {
        JwtService otro = new JwtService("otra-clave-distinta-con-mas-de-32-caracteres-999", 900_000, 900_000);
        String ajeno = otro.generarAccessToken(1L, "a@a.cl", "ADMIN");

        assertThrows(TokenInvalidoException.class, () -> jwt.validarAccessToken(ajeno));
    }

    @Test
    void tokenAlteradoOBasura_esRechazado() {
        String token = jwt.generarAccessToken(1L, "a@a.cl", "CLIENTE");
        String alterado = token.substring(0, token.length() - 3) + "abc";

        assertThrows(TokenInvalidoException.class, () -> jwt.validarAccessToken(alterado));
        assertThrows(TokenInvalidoException.class, () -> jwt.validarAccessToken("esto-no-es-un-jwt"));
        assertThrows(TokenInvalidoException.class, () -> jwt.validarAccessToken(null));
    }

    @Test
    void accessYRefreshSonTokensDistintos() {
        assertNotEquals(jwt.generarAccessToken(1L, "a@a.cl", "ADMIN"), jwt.generarRefreshToken(1L, "a@a.cl", "ADMIN"));
    }

    @Test
    void secretCorto_impideArrancar() {
        assertThrows(IllegalStateException.class, () -> new JwtService("corto", 1000, 1000));
    }
}
