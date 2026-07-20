package com.store.presentation.controller;

import com.store.application.dto.request.ProductRequest;
import com.store.application.dto.response.ProductResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request, @RequestParam Long providerId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request, providerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductResponse> getProductBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(productService.getProductBySlug(slug));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> getAllProducts(Pageable pageable) {
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<PageResponse<ProductResponse>> getProductsByCategory(@PathVariable Long categoryId, Pageable pageable) {
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<PageResponse<ProductResponse>> getProductsByProvider(@PathVariable Long providerId, Pageable pageable) {
        return ResponseEntity.ok(productService.getProductsByProvider(providerId, pageable));
    }

    @GetMapping("/featured")
    public ResponseEntity<PageResponse<ProductResponse>> getFeaturedProducts(Pageable pageable) {
        return ResponseEntity.ok(productService.getFeaturedProducts(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(@RequestParam String term, Pageable pageable) {
        return ResponseEntity.ok(productService.searchProducts(term, pageable));
    }

    @GetMapping("/price-range")
    public ResponseEntity<PageResponse<ProductResponse>> getProductsByPriceRange(
            @RequestParam BigDecimal min, @RequestParam BigDecimal max, Pageable pageable) {
        return ResponseEntity.ok(productService.getProductsByPriceRange(min, max, pageable));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> getLowStockProducts(@RequestParam(required = false) Long providerId) {
        return ResponseEntity.ok(productService.getLowStockProducts(providerId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request, @RequestParam Long providerId) {
        return ResponseEntity.ok(productService.updateProduct(id, request, providerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id, @RequestParam Long providerId) {
        productService.deleteProduct(id, providerId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> updateStock(@PathVariable Long id, @RequestParam Integer quantity, @RequestParam Long providerId) {
        productService.updateStock(id, quantity, providerId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/featured")
    public ResponseEntity<Void> toggleFeaturedStatus(@PathVariable Long id, @RequestParam boolean isFeatured) {
        productService.toggleFeaturedStatus(id, isFeatured);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activateProduct(@PathVariable Long id, @RequestParam(required = false) Long providerId) {
        productService.activateProduct(id, providerId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long id, @RequestParam(required = false) Long providerId) {
        productService.deactivateProduct(id, providerId);
        return ResponseEntity.noContent().build();
    }
}
