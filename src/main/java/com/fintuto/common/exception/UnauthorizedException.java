package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * No autenticado (HTTP 401).
 */
public class UnauthorizedException extends FinTuToException {
    public UnauthorizedException() {
        super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "No autorizado. Token invalido o expirado.");
    }

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);
    }
}
