package com.duoc.pasteleria.exception;

/** Se traduce a HTTP 409 en ManejadorErrores. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
