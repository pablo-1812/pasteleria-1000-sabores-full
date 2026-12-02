package com.duoc.pasteleria.exception;

/** Se traduce a HTTP 400 en ManejadorErrores. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
