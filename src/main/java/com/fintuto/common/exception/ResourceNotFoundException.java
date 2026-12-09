package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Recurso no encontrado (HTTP 404).
 */
public class ResourceNotFoundException extends FinTuToException {
    public ResourceNotFoundException(String resource, Object id) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                String.format("%s con id '%s' no fue encontrado.", resource, id));
    }

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", message);
    }
}
