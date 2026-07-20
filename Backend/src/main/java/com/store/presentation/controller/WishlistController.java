package com.store.presentation.controller;

import com.store.application.dto.response.WishlistResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/{productId}")
    public ResponseEntity<WishlistResponse> addToWishlist(@PathVariable Long productId, @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wishlistService.addToWishlist(productId, userId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long productId, @RequestParam Long userId) {
        wishlistService.removeFromWishlist(productId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageResponse<WishlistResponse>> getUserWishlist(@PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(wishlistService.getUserWishlist(userId, pageable));
    }

    @GetMapping("/user/{userId}/list")
    public ResponseEntity<List<WishlistResponse>> getUserWishlistList(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getUserWishlistList(userId));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<Boolean> isInWishlist(@PathVariable Long productId, @RequestParam Long userId) {
        return ResponseEntity.ok(wishlistService.isInWishlist(productId, userId));
    }

    @PostMapping("/toggle/{productId}")
    public ResponseEntity<WishlistResponse> toggleWishlist(@PathVariable Long productId, @RequestParam Long userId) {
        WishlistResponse response = wishlistService.toggleWishlist(productId, userId);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.noContent().build();
    }

    @DeleteMapping("/user/{userId}/clear")
    public ResponseEntity<Void> clearWishlist(@PathVariable Long userId) {
        wishlistService.clearWishlist(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count/{userId}")
    public ResponseEntity<Long> getWishlistCount(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getWishlistCount(userId));
    }
}
