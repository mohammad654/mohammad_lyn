package com.store.application.service;

import com.store.application.dto.response.WishlistResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.mapper.WishlistMapper;
import com.store.common.exception.DuplicateResourceException;
import com.store.common.exception.ResourceNotFoundException;
import com.store.domain.entity.Product;
import com.store.domain.entity.User;
import com.store.domain.entity.Wishlist;
import com.store.domain.repository.ProductRepository;
import com.store.domain.repository.UserRepository;
import com.store.domain.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for Wishlist entity operations
 * Handles wishlist management for authenticated users
 * Note: Guest wishlist handled in session (application layer - future feature)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final WishlistMapper wishlistMapper;

    /**
     * Add product to wishlist
     * @param productId Product ID
     * @param userId User ID (from authenticated user context)
     * @return Created wishlist response
     * @throws ResourceNotFoundException if user or product not found
     * @throws DuplicateResourceException if product already in wishlist
     */
    @Transactional
    public WishlistResponse addToWishlist(Long productId, Long userId) {
        log.info("Adding product ID: {} to wishlist for user ID: {}", productId, userId);

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate product exists and is not deleted
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        if (product.getIsDeleted()) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }

        // Check if already in wishlist
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            log.warn("Product ID: {} already in wishlist for user ID: {}", productId, userId);
            throw new DuplicateResourceException("This product is already in your wishlist");
        }

        // Create wishlist entry
        Wishlist wishlist = Wishlist.builder()
                .user(user)
                .product(product)
                .build();

        Wishlist savedWishlist = wishlistRepository.save(wishlist);
        log.info("Product added to wishlist successfully - Wishlist ID: {}", savedWishlist.getId());

        return wishlistMapper.toResponse(savedWishlist);
    }

    /**
     * Remove product from wishlist
     * @param productId Product ID
     * @param userId User ID (from authenticated user context)
     * @throws ResourceNotFoundException if product not in wishlist
     */
    @Transactional
    public void removeFromWishlist(Long productId, Long userId) {
        log.info("Removing product ID: {} from wishlist for user ID: {}", productId, userId);

        // Check if product is in wishlist
        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            log.warn("Product ID: {} not found in wishlist for user ID: {}", productId, userId);
            throw new ResourceNotFoundException("Wishlist entry not found for this product");
        }

        // Delete wishlist entry
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
        log.info("Product removed from wishlist successfully");
    }

    /**
     * Get user's wishlist with pagination
     * @param userId User ID
     * @param pageable Pagination parameters
     * @return Page of wishlist responses
     */
    public PageResponse<WishlistResponse> getUserWishlist(Long userId, Pageable pageable) {
        log.debug("Fetching wishlist for user ID: {} - Page: {}", userId, pageable.getPageNumber());

        Page<Wishlist> wishlist = wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        Page<WishlistResponse> wishlistResponses = wishlist.map(wishlistMapper::toResponse);

        return PageResponse.of(wishlistResponses);
    }

    /**
     * Get user's wishlist (no pagination - for quick access)
     * @param userId User ID
     * @return List of wishlist responses
     */
    public java.util.List<WishlistResponse> getUserWishlistList(Long userId) {
        log.debug("Fetching complete wishlist for user ID: {}", userId);

        return wishlistRepository.findByUserId(userId).stream()
                .map(wishlistMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Check if product is in user's wishlist
     * @param productId Product ID
     * @param userId User ID
     * @return true if product is wishlisted
     */
    public boolean isInWishlist(Long productId, Long userId) {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId);
    }

    /**
     * Toggle product in wishlist (add if not present, remove if present)
     * @param productId Product ID
     * @param userId User ID
     * @return WishlistResponse if added, null if removed
     */
    @Transactional
    public WishlistResponse toggleWishlist(Long productId, Long userId) {
        log.info("Toggling wishlist for product ID: {} and user ID: {}", productId, userId);

        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            // Remove from wishlist
            removeFromWishlist(productId, userId);
            return null;
        } else {
            // Add to wishlist
            return addToWishlist(productId, userId);
        }
    }

    /**
     * Clear user's wishlist
     * @param userId User ID
     */
    @Transactional
    public void clearWishlist(Long userId) {
        log.info("Clearing wishlist for user ID: {}", userId);
        
        wishlistRepository.deleteByUserId(userId);
        log.info("Wishlist cleared successfully for user ID: {}", userId);
    }

    /**
     * Get wishlist item count for user
     * @param userId User ID
     * @return Count of wishlist items
     */
    public long getWishlistCount(Long userId) {
        return wishlistRepository.countByUserId(userId);
    }

    /**
     * Get users who wishlisted a product (for marketing/analytics)
     * @param productId Product ID
     * @return List of wishlist entries
     */
    public java.util.List<WishlistResponse> getProductWishlisters(Long productId) {
        log.debug("Fetching users who wishlisted product ID: {}", productId);

        return wishlistRepository.findByProductId(productId).stream()
                .map(wishlistMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Get most wishlisted products (popularity metric)
     * @param limit Number of products to return
     * @return List of product IDs with wishlist counts
     */
    public java.util.List<java.util.Map<String, Object>> getMostWishlistedProducts(int limit) {
        log.debug("Fetching top {} most wishlisted products", limit);

        java.util.List<Object[]> results = wishlistRepository.findMostWishlistedProducts(limit);
        
        return results.stream()
                .map(row -> java.util.Map.of(
                    "productId", row[0],
                    "wishlistCount", row[1]
                ))
                .collect(java.util.stream.Collectors.toList());
    }
}
