package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * No autenticado (HTTP 401).
 * El mensaje por defecto es deliberadamente generico (CU03 3.A / RNF06): no revela
 * si el problema fue token ausente, expirado, malformado o con firma invalida.
 */
public class UnauthorizedException extends FinTuToException {

    public static final String DEFAULT_MESSAGE = "No autorizado.";

    public UnauthorizedException() {
        super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", DEFAULT_MESSAGE);
    }

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", message);
    }
}
