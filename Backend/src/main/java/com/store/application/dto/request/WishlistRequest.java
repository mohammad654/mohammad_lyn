package com.store.application.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO for wishlist add/remove request
 * Used by: POST /api/v1/wishlist, DELETE /api/v1/wishlist/{productId}
 * User ID extracted from authenticated user context
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;
}
