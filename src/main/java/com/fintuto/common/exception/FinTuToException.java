package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepcion base de negocio para FinTuTo.
 * NOTA: usa @Getter/constructores (no @Data) porque no conviene generar equals/hashCode en excepciones.
 */
public class FinTuToException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public FinTuToException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public FinTuToException(HttpStatus status, String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
