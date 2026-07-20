package com.store.application.dto.response;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for product image response
 * Used in product details (image gallery)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImageResponse {

    private Long id;
    private String imageUrl;
    private String altText;
    private Integer displayOrder;
    private Boolean isPrimary;
    private LocalDateTime createdAt;
}
