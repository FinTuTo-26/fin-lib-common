package com.fintuto.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Estructura estandar para respuestas de error (LC-07/LC-08).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private int status;
    private String errorCode;
    private String message;
    private String path;
    private Instant timestamp;
    private Map<String, String> validationErrors;

    public static ErrorResponse of(int status, String errorCode, String message, String path) {
        return new ErrorResponse(status, errorCode, message, path, Instant.now(), null);
    }

    public static ErrorResponse of(int status, String errorCode, String message, String path,
                                   Map<String, String> validationErrors) {
        return new ErrorResponse(status, errorCode, message, path, Instant.now(), validationErrors);
    }
}
