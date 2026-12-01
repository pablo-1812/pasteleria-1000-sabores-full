package com.duoc.pasteleria.usuario.exception;

/** Credenciales o refreshToken inválidos (HTTP 401). */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
