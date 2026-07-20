package com.store.application.dto.response;

import lombok.*;

import java.util.List;

/**
 * Generic pagination wrapper for all paginated API responses
 * Provides consistent structure across all list endpoints
 * 
 * Example usage:
 * PageResponse<ProductResponse> products = productService.getAllProducts(pageable);
 * 
 * Response structure:
 * {
 *   "data": [...],
 *   "currentPage": 0,
 *   "totalPages": 5,
 *   "totalElements": 48,
 *   "pageSize": 10,
 *   "hasNext": true,
 *   "hasPrevious": false
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponse<T> {

    private List<T> data;               // List of items (generic type)
    private int currentPage;             // Current page number (0-indexed)
    private int totalPages;              // Total number of pages
    private long totalElements;          // Total number of items across all pages
    private int pageSize;                // Number of items per page
    private boolean hasNext;             // True if there's a next page
    private boolean hasPrevious;         // True if there's a previous page
    private boolean isFirst;             // True if this is the first page
    private boolean isLast;              // True if this is the last page

    /**
     * Factory method to create PageResponse from Spring Data Page object
     * @param page Spring Data Page object
     * @param <T> Type of items in the page
     * @return PageResponse wrapper
     */
    public static <T> PageResponse<T> of(org.springframework.data.domain.Page<T> page) {
        return PageResponse.<T>builder()
                .data(page.getContent())
                .currentPage(page.getNumber())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .pageSize(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .isFirst(page.isFirst())
                .isLast(page.isLast())
                .build();
    }
}
