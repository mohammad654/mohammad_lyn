package com.store.common.exception;

/**
 * Generic exception for business logic violations
 * Used when specific exception types don't apply
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
