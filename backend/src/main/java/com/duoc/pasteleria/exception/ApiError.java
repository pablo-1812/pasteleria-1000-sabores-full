package com.duoc.pasteleria.exception;

import java.time.LocalDateTime;

/** Formato JSON de todos los errores de la API. */
public record ApiError(LocalDateTime timestamp, int status, String error, String message, String path) {
}
