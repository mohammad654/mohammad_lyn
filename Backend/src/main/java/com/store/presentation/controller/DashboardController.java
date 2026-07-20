package com.store.presentation.controller;

import com.store.application.service.*;
import com.store.domain.enums.OrderStatus;
import com.store.domain.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final ProductService productService;
    private final OrderService orderService;
    private final ProviderService providerService;
    private final WishlistService wishlistService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUsers", userService.getUserCountByRole(Role.USER));
        stats.put("totalProviders", providerService.getProviderCount(true));
        stats.put("totalOrders", orderService.getOrderCount(OrderStatus.DELIVERED));
        stats.put("pendingOrders", orderService.getOrderCount(OrderStatus.PENDING));
        stats.put("processingOrders", orderService.getOrderCount(OrderStatus.PROCESSING));
        stats.put("shippedOrders", orderService.getOrderCount(OrderStatus.SHIPPED));
        stats.put("totalRevenue", orderService.calculateTotalRevenue());
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/provider/{providerId}/stats")
    public ResponseEntity<Map<String, Object>> getProviderStats(@PathVariable Long providerId) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalProducts", productService.getProductCountByProvider(providerId));
        stats.put("lowStockProducts", productService.getLowStockProducts(providerId).size());
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/revenue/daily")
    public ResponseEntity<BigDecimal> getDailyRevenue() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = LocalDateTime.now();
        return ResponseEntity.ok(orderService.calculateRevenueByDateRange(startOfDay, endOfDay));
    }

    @GetMapping("/revenue/monthly")
    public ResponseEntity<BigDecimal> getMonthlyRevenue() {
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();
        LocalDateTime endOfMonth = LocalDateTime.now();
        return ResponseEntity.ok(orderService.calculateRevenueByDateRange(startOfMonth, endOfMonth));
    }

    @GetMapping("/popular-products")
    public ResponseEntity<Object> getMostWishlistedProducts(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(wishlistService.getMostWishlistedProducts(limit));
    }
}
