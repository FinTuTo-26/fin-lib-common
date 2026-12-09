package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Recurso duplicado (HTTP 409).
 */
public class DuplicateResourceException extends FinTuToException {
    public DuplicateResourceException(String resource, String field, Object value) {
        super(HttpStatus.CONFLICT, "DUPLICATE_RESOURCE",
                String.format("%s con %s '%s' ya existe.", resource, field, value));
    }

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, "DUPLICATE_RESOURCE", message);
    }
}
