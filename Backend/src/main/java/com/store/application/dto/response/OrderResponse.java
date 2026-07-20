package com.store.application.dto.response;

import com.store.domain.enums.OrderStatus;
import com.store.domain.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for order response (outbound data)
 * Includes complete order details, line items, and addresses
 * Used in: order details, order history, admin order management
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private Long id;
    private String orderNumber;
    private OrderStatus orderStatus;
    private PaymentStatus paymentStatus;
    private String paymentMethod;

    // Financial breakdown
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal shippingCost;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;

    // Addresses
    private AddressResponse shippingAddress;
    private AddressResponse billingAddress;

    // Line items (snapshot data)
    private List<OrderItemResponse> items;

    // Customer info (for admin/provider views)
    private UserResponse customer;

    // Notes and timestamps
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime updatedAt;
}
