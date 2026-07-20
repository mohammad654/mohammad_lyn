package com.store.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Product entity - Core product catalog with inventory management
 * Each product belongs to one Provider and one Category
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_provider", columnList = "provider_id"),
    @Index(name = "idx_category", columnList = "category_id"),
    @Index(name = "idx_slug", columnList = "slug"),
    @Index(name = "idx_sku", columnList = "sku"),
    @Index(name = "idx_active_featured", columnList = "is_active, is_featured"),
    @Index(name = "idx_price", columnList = "price")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false, 
                foreignKey = @ForeignKey(name = "fk_product_provider"))
    private Provider provider;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false, 
                foreignKey = @ForeignKey(name = "fk_product_category"))
    private Category category;

    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    @Column(nullable = false, length = 200)
    private String name;

    @NotBlank(message = "Slug is required")
    @Size(max = 200, message = "Slug must not exceed 200 characters")
    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 500, message = "Short description must not exceed 500 characters")
    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00", message = "Price must be positive")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @DecimalMin(value = "0.00", message = "Compare price must be positive")
    @Column(name = "compare_at_price", precision = 10, scale = 2)
    private BigDecimal compareAtPrice;

    @DecimalMin(value = "0.00", message = "Cost must be positive")
    @Column(name = "cost_per_item", precision = 10, scale = 2)
    private BigDecimal costPerItem;

    @Size(max = 100, message = "SKU must not exceed 100 characters")
    @Column(unique = true, length = 100)
    private String sku;

    @Size(max = 100, message = "Barcode must not exceed 100 characters")
    @Column(length = 100)
    private String barcode;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    @Column(name = "stock_quantity", nullable = false)
    @Builder.Default
    private Integer stockQuantity = 0;

    @Min(value = 0, message = "Low stock threshold cannot be negative")
    @Column(name = "low_stock_threshold", nullable = false)
    @Builder.Default
    private Integer lowStockThreshold = 10;

    @DecimalMin(value = "0.00", message = "Weight must be positive")
    @Column(precision = 8, scale = 2)
    private BigDecimal weight;

    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;
}
