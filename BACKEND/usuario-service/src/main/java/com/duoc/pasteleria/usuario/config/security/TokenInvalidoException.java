package com.duoc.pasteleria.usuario.config.security;

/** El token no sirve: mal formado, firma incorrecta, vencido o de un tipo equivocado. */
public class TokenInvalidoException extends RuntimeException {

    private final boolean expirado;

    public TokenInvalidoException(String mensaje, boolean expirado) {
        super(mensaje);
        this.expirado = expirado;
    }

    public TokenInvalidoException(String mensaje) {
        this(mensaje, false);
    }

    public boolean isExpirado() {
        return expirado;
    }
}
