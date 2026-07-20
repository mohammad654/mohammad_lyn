package com.store.domain.enums;

/**
 * Payment processing status enumeration
 */
public enum PaymentStatus {
    PENDING,   // Payment initiated, awaiting confirmation
    PAID,      // Payment successful
    FAILED,    // Payment declined/failed
    REFUNDED   // Payment returned to customer
}
