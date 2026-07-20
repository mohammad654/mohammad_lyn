package com.store.application.service;

import com.store.application.dto.request.ProductRequest;
import com.store.application.dto.response.ProductResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.mapper.ProductMapper;
import com.store.common.exception.DuplicateResourceException;
import com.store.common.exception.ResourceNotFoundException;
import com.store.common.exception.UnauthorizedException;
import com.store.common.exception.ValidationException;
import com.store.domain.entity.Category;
import com.store.domain.entity.Product;
import com.store.domain.entity.ProductImage;
import com.store.domain.entity.Provider;
import com.store.domain.repository.CategoryRepository;
import com.store.domain.repository.ProductRepository;
import com.store.domain.repository.ProductImageRepository;
import com.store.domain.repository.ProviderRepository;
import com.store.domain.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service layer for Product entity operations
 * Handles product catalog management, inventory, pricing, and search
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProviderRepository providerRepository;
    private final CategoryRepository categoryRepository;
    private final ProductImageRepository productImageRepository;
    private final WishlistRepository wishlistRepository;
    private final ProductMapper productMapper;

    /**
     * Create new product (provider operation)
     * @param request Product creation request
     * @param providerId Provider ID (from authenticated user context)
     * @return Created product response
     * @throws ResourceNotFoundException if category or provider not found
     * @throws DuplicateResourceException if SKU already exists
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest request, Long providerId) {
        log.info("Creating new product: {} for provider ID: {}", request.getName(), providerId);

        // Validate provider exists
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));

        // Validate provider is verified
        if (!provider.getIsVerified()) {
            throw new ValidationException("Only verified providers can add products");
        }

        // Validate category exists and is active
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        
        if (!category.getIsActive()) {
            throw new ValidationException("Cannot add product to inactive category");
        }

        // Validate SKU uniqueness if provided
        if (request.getSku() != null && productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "SKU", request.getSku());
        }

        // Map DTO to entity
        Product product = productMapper.toEntity(request);
        product.setProvider(provider);
        product.setCategory(category);

        // Validate pricing
        validatePricing(product);

        // Save product
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return buildProductResponse(savedProduct);
    }

    /**
     * Get product by ID
     * @param productId Product ID
     * @return Product response with images and wishlist count
     * @throws ResourceNotFoundException if product not found or deleted
     */
    public ProductResponse getProductById(Long productId) {
        log.debug("Fetching product by ID: {}", productId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        // Check if product is deleted (soft delete)
        if (product.getIsDeleted()) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }
        
        return buildProductResponse(product);
    }

    /**
     * Get product by slug (for public product pages)
     * @param slug Product slug
     * @return Product response
     * @throws ResourceNotFoundException if product not found or deleted
     */
    public ProductResponse getProductBySlug(String slug) {
        log.debug("Fetching product by slug: {}", slug);
        
        Product product = productRepository.findBySlugAndIsDeletedFalse(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "slug", slug));
        
        return buildProductResponse(product);
    }

    /**
     * Get all products with pagination (admin view - includes inactive)
     * @param pageable Pagination parameters
     * @return Page of product responses
     */
    public PageResponse<ProductResponse> getAllProducts(Pageable pageable) {
        log.debug("Fetching all products - Page: {}, Size: {}", 
                  pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Product> products = productRepository.findAll(pageable);
        Page<ProductResponse> productResponses = products.map(this::buildProductResponse);
        
        return PageResponse.of(productResponses);
    }

    /**
     * Get products by category with pagination
     * @param categoryId Category ID
     * @param pageable Pagination parameters
     * @return Page of product responses
     */
    public PageResponse<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        log.debug("Fetching products by category ID: {} - Page: {}", categoryId, pageable.getPageNumber());
        
        // Validate category exists
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category", "id", categoryId);
        }
        
        Page<Product> products = productRepository.findByCategoryId(categoryId, pageable);
        Page<ProductResponse> productResponses = products.map(this::buildProductResponse);
        
        return PageResponse.of(productResponses);
    }

    /**
     * Get products by provider with pagination
     * @param providerId Provider ID
     * @param pageable Pagination parameters
     * @return Page of product responses
     */
    public PageResponse<ProductResponse> getProductsByProvider(Long providerId, Pageable pageable) {
        log.debug("Fetching products by provider ID: {} - Page: {}", providerId, pageable.getPageNumber());
        
        // Validate provider exists
        if (!providerRepository.existsById(providerId)) {
            throw new ResourceNotFoundException("Provider", "id", providerId);
        }
        
        Page<Product> products = productRepository.findByProviderId(providerId, pageable);
        Page<ProductResponse> productResponses = products.map(this::buildProductResponse);
        
        return PageResponse.of(productResponses);
    }

    /**
     * Get featured products (for homepage)
     * @param pageable Pagination parameters
     * @return Page of featured product responses
     */
    public PageResponse<ProductResponse> getFeaturedProducts(Pageable pageable) {
        log.debug("Fetching featured products - Page: {}", pageable.getPageNumber());
        
        Page<Product> products = productRepository.findFeaturedProducts(pageable);
        Page<ProductResponse> productResponses = products.map(this::buildProductResponse);
        
        return PageResponse.of(productResponses);
    }

    /**
     * Search products by name or description
     * @param searchTerm Search keyword
     * @param pageable Pagination parameters
     * @return Page of matching product responses
     */
    public PageResponse<ProductResponse> searchProducts(String searchTerm, Pageable pageable) {
        log.debug("Searching products with term: '{}' - Page: {}", searchTerm, pageable.getPageNumber());
        
        Page<Product> products = productRepository.searchProducts(searchTerm, pageable);
        Page<ProductResponse> productResponses = products.map(this::buildProductResponse);
        
        return PageResponse.of(productResponses);
    }

    /**
     * Filter products by price range
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @param pageable Pagination parameters
     * @return Page of product responses within price range
     */
    public PageResponse<ProductResponse> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, 
                                                                  Pageable pageable) {
        log.debug("Fetching products in price range: {} - {} - Page: {}", 
                  minPrice, maxPrice, pageable.getPageNumber());
        
        Page<Product> products = productRepository.findByPriceRange(minPrice, maxPrice, pageable);
        Page<ProductResponse> productResponses = products.map(this::buildProductResponse);
        
        return PageResponse.of(productResponses);
    }

    /**
     * Get low stock products for a provider (inventory alerts)
     * @param providerId Provider ID (null for all providers - admin only)
     * @return List of low stock products
     */
    public List<ProductResponse> getLowStockProducts(Long providerId) {
        log.debug("Fetching low stock products for provider ID: {}", providerId);
        
        List<Product> products = productRepository.findLowStockProducts(providerId);
        
        return products.stream()
                .map(this::buildProductResponse)
                .toList();
    }

    /**
     * Update product (provider can only update own products)
     * @param productId Product ID
     * @param request Updated product data
     * @param providerId Provider ID (from authenticated user context)
     * @return Updated product response
     * @throws ResourceNotFoundException if product not found
     * @throws UnauthorizedException if provider doesn't own the product
     */
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequest request, Long providerId) {
        log.info("Updating product ID: {} by provider ID: {}", productId, providerId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Verify ownership
        if (!product.getProvider().getId().equals(providerId)) {
            log.warn("Unauthorized product update attempt by provider ID: {}", providerId);
            throw new UnauthorizedException("You can only update your own products");
        }

        // Check SKU uniqueness if changed
        if (request.getSku() != null && !product.getSku().equals(request.getSku()) && 
            productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "SKU", request.getSku());
        }

        // Update category if changed
        if (!product.getCategory().getId().equals(request.getCategoryId())) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            
            if (!category.getIsActive()) {
                throw new ValidationException("Cannot move product to inactive category");
            }
            
            product.setCategory(category);
        }

        // Update other fields
        productMapper.updateEntityFromRequest(request, product);

        // Validate pricing
        validatePricing(product);

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully: {}", updatedProduct.getName());
        
        return buildProductResponse(updatedProduct);
    }

    /**
     * Delete product (soft delete - provider operation)
     * @param productId Product ID
     * @param providerId Provider ID (from authenticated user context)
     * @throws ResourceNotFoundException if product not found
     * @throws UnauthorizedException if provider doesn't own the product
     */
    @Transactional
    public void deleteProduct(Long productId, Long providerId) {
        log.info("Deleting (soft delete) product ID: {} by provider ID: {}", productId, providerId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Verify ownership
        if (!product.getProvider().getId().equals(providerId)) {
            log.warn("Unauthorized product deletion attempt by provider ID: {}", providerId);
            throw new UnauthorizedException("You can only delete your own products");
        }

        // Soft delete: mark as deleted
        product.setIsDeleted(true);
        product.setIsActive(false);
        productRepository.save(product);
        
        log.info("Product soft deleted successfully: {}", product.getName());
    }

    /**
     * Update product stock quantity
     * @param productId Product ID
     * @param quantity New stock quantity
     * @param providerId Provider ID (from authenticated user context)
     * @throws ResourceNotFoundException if product not found
     * @throws UnauthorizedException if provider doesn't own the product
     */
    @Transactional
    public void updateStock(Long productId, Integer quantity, Long providerId) {
        log.info("Updating stock for product ID: {} to quantity: {}", productId, quantity);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Verify ownership
        if (!product.getProvider().getId().equals(providerId)) {
            throw new UnauthorizedException("You can only update stock for your own products");
        }

        if (quantity < 0) {
            throw new ValidationException("Stock quantity cannot be negative");
        }

        product.setStockQuantity(quantity);
        productRepository.save(product);
        
        log.info("Stock updated successfully for product: {}", product.getName());
    }

    /**
     * Toggle product featured status (admin only)
     * @param productId Product ID
     * @param isFeatured Featured status
     * @throws ResourceNotFoundException if product not found
     */
    @Transactional
    public void toggleFeaturedStatus(Long productId, boolean isFeatured) {
        log.info("Setting featured status for product ID: {} to: {}", productId, isFeatured);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        product.setIsFeatured(isFeatured);
        productRepository.save(product);
        
        log.info("Featured status updated for product: {}", product.getName());
    }

    /**
     * Activate product (admin or provider)
     * @param productId Product ID
     * @param providerId Provider ID (null for admin)
     * @throws ResourceNotFoundException if product not found
     */
    @Transactional
    public void activateProduct(Long productId, Long providerId) {
        log.info("Activating product ID: {}", productId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // If providerId provided, verify ownership
        if (providerId != null && !product.getProvider().getId().equals(providerId)) {
            throw new UnauthorizedException("You can only activate your own products");
        }

        product.setIsActive(true);
        productRepository.save(product);
        
        log.info("Product activated: {}", product.getName());
    }

    /**
     * Deactivate product (admin or provider)
     * @param productId Product ID
     * @param providerId Provider ID (null for admin)
     * @throws ResourceNotFoundException if product not found
     */
    @Transactional
    public void deactivateProduct(Long productId, Long providerId) {
        log.info("Deactivating product ID: {}", productId);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // If providerId provided, verify ownership
        if (providerId != null && !product.getProvider().getId().equals(providerId)) {
            throw new UnauthorizedException("You can only deactivate your own products");
        }

        product.setIsActive(false);
        productRepository.save(product);
        
        log.info("Product deactivated: {}", product.getName());
    }

    /**
     * Get product count by provider
     * @param providerId Provider ID
     * @return Count of products
     */
    public long getProductCountByProvider(Long providerId) {
        return productRepository.countByProviderId(providerId);
    }

    /**
     * Get product count by category
     * @param categoryId Category ID
     * @return Count of active products
     */
    public long getProductCountByCategory(Long categoryId) {
        return productRepository.countByCategoryId(categoryId);
    }

    /**
     * Check if SKU exists
     * @param sku SKU to check
     * @return true if SKU exists
     */
    public boolean skuExists(String sku) {
        return productRepository.existsBySku(sku);
    }

    // ==================== PRIVATE HELPER METHODS ====================

    /**
     * Build complete ProductResponse with images and wishlist count
     * @param product Product entity
     * @return Complete product response
     */
    private ProductResponse buildProductResponse(Product product) {
        // Get product images
        List<ProductImage> images = productImageRepository.findByProductIdOrderByDisplayOrderAsc(product.getId());
        
        // Map to response (ProductMapper handles nested objects)
        ProductResponse response = productMapper.toResponse(product);
        
        // Set wishlist count
        response.setWishlistCount(wishlistRepository.countByProductId(product.getId()));
        
        return response;
    }

    /**
     * Validate product pricing rules
     * @param product Product to validate
     * @throws ValidationException if pricing rules violated
     */
    private void validatePricing(Product product) {
        // Price must be positive
        if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Product price must be greater than zero");
        }

        // Compare price must be greater than or equal to price
        if (product.getCompareAtPrice() != null && 
            product.getCompareAtPrice().compareTo(product.getPrice()) < 0) {
            throw new ValidationException("Compare price must be greater than or equal to selling price");
        }

        // Cost must not exceed price (profit validation)
        if (product.getCostPerItem() != null && 
            product.getCostPerItem().compareTo(product.getPrice()) > 0) {
            log.warn("Product cost exceeds selling price - potential loss scenario for: {}", product.getName());
            // Don't throw exception, just log warning (provider's choice)
        }
    }
}
