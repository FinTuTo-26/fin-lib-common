package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Acceso denegado (HTTP 403).
 */
public class ForbiddenException extends FinTuToException {
    public ForbiddenException() {
        super(HttpStatus.FORBIDDEN, "FORBIDDEN", "No tienes permisos para realizar esta accion.");
    }

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }
}
