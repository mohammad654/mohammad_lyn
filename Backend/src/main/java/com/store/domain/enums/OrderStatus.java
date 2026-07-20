package com.store.domain.enums;

/**
 * Order processing status enumeration
 * Workflow: PENDING ? CONFIRMED ? PROCESSING ? SHIPPED ? DELIVERED
 * Alternative: CANCELLED, REFUNDED
 */
public enum OrderStatus {
    PENDING,      // Order created, awaiting confirmation
    CONFIRMED,    // Payment verified, ready for processing
    PROCESSING,   // Order being prepared/packed
    SHIPPED,      // Order dispatched to customer
    DELIVERED,    // Order received by customer
    CANCELLED,    // Order cancelled before shipment
    REFUNDED      // Order returned, payment refunded
}
