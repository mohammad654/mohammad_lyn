package com.store.common.exception;

/**
 * Exception thrown when business validation rules are violated
 * Used for: Invalid parent category, invalid stock quantity, etc.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
