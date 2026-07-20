package com.store.application.dto.response;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for wishlist response
 * Includes complete product details (not just ID)
 * Used in: GET /api/v1/wishlist (user's wishlist)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistResponse {

    private Long id;  // Wishlist entry ID
    private ProductResponse product;  // Full product details
    private LocalDateTime addedAt;  // When product was added to wishlist

    // Computed fields (for UI)
    private Boolean isInStock;  // product.stockQuantity > 0
    private Boolean isPriceChanged;  // Future: track if price changed since adding
}
