package com.store.application.dto.response;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for category response (outbound data)
 * Used in: category lists, product details, category tree
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponse {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private Long parentId;
    private String parentName;  // For breadcrumb navigation
    private Integer displayOrder;
    private Boolean isActive;
    private Long productCount;  // Number of products in this category
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
