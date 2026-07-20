package com.store.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    private String name;

    @NotBlank(message = "Slug is required")
    @Size(max = 200, message = "Slug must not exceed 200 characters")
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", 
             message = "Slug must be lowercase with hyphens")
    private String slug;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @Size(max = 500, message = "Short description must not exceed 500 characters")
    private String shortDescription;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Price must have max 8 digits and 2 decimals")
    private BigDecimal price;

    @DecimalMin(value = "0.00", message = "Compare price must be positive")
    @Digits(integer = 8, fraction = 2, message = "Compare price must have max 8 digits and 2 decimals")
    private BigDecimal compareAtPrice;

    @DecimalMin(value = "0.00", message = "Cost must be positive")
    @Digits(integer = 8, fraction = 2, message = "Cost must have max 8 digits and 2 decimals")
    private BigDecimal costPerItem;

    @Size(max = 100, message = "SKU must not exceed 100 characters")
    private String sku;

    @Size(max = 100, message = "Barcode must not exceed 100 characters")
    private String barcode;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    @Min(value = 0, message = "Low stock threshold cannot be negative")
    private Integer lowStockThreshold;

    @DecimalMin(value = "0.00", message = "Weight must be positive")
    @Digits(integer = 6, fraction = 2, message = "Weight must have max 6 digits and 2 decimals")
    private BigDecimal weight;

    private Boolean isFeatured;

    private Boolean isActive;
}
