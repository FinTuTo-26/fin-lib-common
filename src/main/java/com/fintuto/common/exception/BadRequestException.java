package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Solicitud invalida (HTTP 400).
 */
public class BadRequestException extends FinTuToException {
    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, "BAD_REQUEST", message);
    }
}
