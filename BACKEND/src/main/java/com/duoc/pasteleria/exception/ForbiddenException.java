package com.duoc.pasteleria.exception;

/** Se traduce a HTTP 403 en ManejadorErrores. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
