package com.duoc.pasteleria.exception;

/** Se traduce a HTTP 401 en ManejadorErrores. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
