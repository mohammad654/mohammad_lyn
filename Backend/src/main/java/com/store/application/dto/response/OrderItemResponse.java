package com.store.application.dto.response;

import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for order item response (line item)
 * Contains snapshot data (product name/price at time of purchase)
 * Used nested in OrderResponse
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponse {

    private Long id;
    private Long productId;
    private String productName;  // Snapshot: product name at purchase time
    private String productSku;   // Snapshot: SKU at purchase time
    private Integer quantity;
    private BigDecimal unitPrice;    // Snapshot: price at purchase time
    private BigDecimal totalPrice;   // quantity * unitPrice

    // Provider info (for revenue tracking)
    private ProviderSummaryResponse provider;

    // Optional: Link to current product (if not deleted)
    private String productSlug;  // For redirecting to product page
}
