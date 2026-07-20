package com.store.presentation.controller;

import com.store.application.dto.request.OrderRequest;
import com.store.application.dto.response.OrderResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.service.OrderService;
import com.store.domain.enums.OrderStatus;
import com.store.domain.enums.PaymentStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request, @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id, @RequestParam Long userId) {
        return ResponseEntity.ok(orderService.getOrderById(id, userId));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderResponse> getOrderByOrderNumber(@PathVariable String orderNumber, @RequestParam Long userId) {
        return ResponseEntity.ok(orderService.getOrderByOrderNumber(orderNumber, userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<PageResponse<OrderResponse>> getUserOrders(@PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(orderService.getUserOrders(userId, pageable));
    }

    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<PageResponse<OrderResponse>> getUserOrdersByStatus(@PathVariable Long userId, @PathVariable OrderStatus status, Pageable pageable) {
        return ResponseEntity.ok(orderService.getUserOrdersByStatus(userId, status, pageable));
    }

    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> getAllOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<PageResponse<OrderResponse>> getOrdersByStatus(@PathVariable OrderStatus status, Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status, pageable));
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<PageResponse<OrderResponse>> getProviderOrders(@PathVariable Long providerId, Pageable pageable) {
        return ResponseEntity.ok(orderService.getProviderOrders(providerId, pageable));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }

    @PatchMapping("/{id}/payment-status")
    public ResponseEntity<OrderResponse> updatePaymentStatus(@PathVariable Long id, @RequestParam PaymentStatus status) {
        return ResponseEntity.ok(orderService.updatePaymentStatus(id, status));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id, @RequestParam Long userId) {
        orderService.cancelOrder(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/revenue/total")
    public ResponseEntity<BigDecimal> getTotalRevenue() {
        return ResponseEntity.ok(orderService.calculateTotalRevenue());
    }

    @GetMapping("/revenue/range")
    public ResponseEntity<BigDecimal> getRevenueByDateRange(@RequestParam LocalDateTime start, @RequestParam LocalDateTime end) {
        return ResponseEntity.ok(orderService.calculateRevenueByDateRange(start, end));
    }

    @GetMapping("/count/status/{status}")
    public ResponseEntity<Long> getOrderCountByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrderCount(status));
    }

    @GetMapping("/count/user/{userId}")
    public ResponseEntity<Long> getUserOrderCount(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrderCount(userId));
    }
}
