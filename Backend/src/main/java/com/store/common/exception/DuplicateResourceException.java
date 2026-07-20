package com.store.common.exception;

/**
 * Exception thrown when attempting to create a resource that already exists
 * Used for: Duplicate email, duplicate SKU, duplicate slug, etc.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
