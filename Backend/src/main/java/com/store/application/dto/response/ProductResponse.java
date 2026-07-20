package com.store.application.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for product response (outbound data)
 * Includes nested category, provider, and image data
 * Used in: product lists, product details, search results
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private String shortDescription;
    private BigDecimal price;
    private BigDecimal compareAtPrice;
    private String sku;
    private Integer stockQuantity;
    private Integer lowStockThreshold;
    private BigDecimal weight;
    private Boolean isFeatured;
    private Boolean isActive;
    private Boolean inStock;  // Computed: stockQuantity > 0
    private Boolean isLowStock;  // Computed: stockQuantity <= lowStockThreshold

    // Nested data
    private CategoryResponse category;
    private ProviderSummaryResponse provider;
    private String primaryImageUrl;
    private List<ProductImageResponse> images;

    // Metadata
    private Long viewCount;  // Future: track product views
    private Long wishlistCount;  // Number of users who wishlisted
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
