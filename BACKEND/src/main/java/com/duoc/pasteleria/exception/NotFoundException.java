package com.duoc.pasteleria.exception;

/** Se traduce a HTTP 404 en ManejadorErrores. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
