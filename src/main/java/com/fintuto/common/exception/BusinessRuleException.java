package com.fintuto.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Regla de negocio violada (HTTP 422).
 */
public class BusinessRuleException extends FinTuToException {
    public BusinessRuleException(String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "BUSINESS_RULE_VIOLATION", message);
    }

    public BusinessRuleException(String errorCode, String message) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, errorCode, message);
    }
}
