package com.store.application.service;

import com.store.application.dto.request.OrderRequest;
import com.store.application.dto.response.OrderResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.mapper.OrderMapper;
import com.store.application.mapper.OrderItemMapper;
import com.store.common.exception.*;
import com.store.domain.entity.*;
import com.store.domain.enums.OrderStatus;
import com.store.domain.enums.PaymentStatus;
import com.store.domain.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.08);
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = BigDecimal.valueOf(50.00);
    private static final BigDecimal STANDARD_SHIPPING_COST = BigDecimal.valueOf(9.99);

    @Transactional
    public OrderResponse createOrder(OrderRequest request, Long userId) {
        log.info("Creating order for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Address shippingAddress = addressRepository.findById(request.getShippingAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getShippingAddressId()));

        if (!shippingAddress.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only use your own addresses");
        }

        Address billingAddress = request.getBillingAddressId() != null
                ? addressRepository.findById(request.getBillingAddressId())
                    .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getBillingAddressId()))
                : shippingAddress;

        Order order = orderMapper.toEntity(request);
        order.setUser(user);
        order.setShippingAddress(shippingAddress);
        order.setBillingAddress(billingAddress);
        order.setOrderNumber(generateOrderNumber());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemRequest.getProductId()));

            if (product.getIsDeleted() || !product.getIsActive()) {
                throw new ValidationException("Product is not available: " + product.getName());
            }

            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                    product.getName(),
                    itemRequest.getQuantity(),
                    product.getStockQuantity()
                );
            }

            OrderItem orderItem = orderItemMapper.createFromProduct(product, itemRequest.getQuantity());
            orderItem.setOrder(order);
            orderItems.add(orderItem);

            product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());
            productRepository.save(product);

            subtotal = subtotal.add(orderItem.getTotalPrice());
        }

        order.setOrderItems(orderItems);
        order.setSubtotal(subtotal);
        order.setTaxAmount(subtotal.multiply(TAX_RATE));
        order.setShippingCost(calculateShippingCost(subtotal));
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setTotalAmount(
            subtotal
                .add(order.getTaxAmount())
                .add(order.getShippingCost())
                .subtract(order.getDiscountAmount())
        );

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully: {}", savedOrder.getOrderNumber());

        return orderMapper.toResponse(savedOrder);
    }

    public OrderResponse getOrderById(Long orderId, Long userId) {
        log.debug("Fetching order ID: {} for user ID: {}", orderId, userId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only access your own orders");
        }

        return orderMapper.toResponse(order);
    }

    public OrderResponse getOrderByOrderNumber(String orderNumber, Long userId) {
        log.debug("Fetching order by number: {} for user ID: {}", orderNumber, userId);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));

        if (!order.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only access your own orders");
        }

        return orderMapper.toResponse(order);
    }

    public PageResponse<OrderResponse> getUserOrders(Long userId, Pageable pageable) {
        log.debug("Fetching orders for user ID: {} - Page: {}", userId, pageable.getPageNumber());

        Page<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        Page<OrderResponse> orderResponses = orders.map(orderMapper::toResponse);

        return PageResponse.of(orderResponses);
    }

    public PageResponse<OrderResponse> getUserOrdersByStatus(Long userId, OrderStatus status, Pageable pageable) {
        log.debug("Fetching {} orders for user ID: {}", status, userId);

        Page<Order> orders = orderRepository.findByUserIdAndOrderStatus(userId, status, pageable);
        Page<OrderResponse> orderResponses = orders.map(orderMapper::toResponse);

        return PageResponse.of(orderResponses);
    }

    public PageResponse<OrderResponse> getAllOrders(Pageable pageable) {
        log.debug("Fetching all orders - Page: {}", pageable.getPageNumber());

        Page<Order> orders = orderRepository.findAll(pageable);
        Page<OrderResponse> orderResponses = orders.map(orderMapper::toResponse);

        return PageResponse.of(orderResponses);
    }

    public PageResponse<OrderResponse> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        log.debug("Fetching {} orders", status);

        Page<Order> orders = orderRepository.findByOrderStatus(status, pageable);
        Page<OrderResponse> orderResponses = orders.map(orderMapper::toResponse);

        return PageResponse.of(orderResponses);
    }

    public PageResponse<OrderResponse> getProviderOrders(Long providerId, Pageable pageable) {
        log.debug("Fetching orders for provider ID: {}", providerId);

        Page<Order> orders = orderRepository.findOrdersByProviderId(providerId, pageable);
        Page<OrderResponse> orderResponses = orders.map(orderMapper::toResponse);

        return PageResponse.of(orderResponses);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating order ID: {} to status: {}", orderId, newStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        OrderStatus currentStatus = order.getOrderStatus();

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new ValidationException(
                String.format("Invalid status transition from %s to %s", currentStatus, newStatus)
            );
        }

        order.setOrderStatus(newStatus);

        switch (newStatus) {
            case SHIPPED:
                order.setShippedAt(LocalDateTime.now());
                break;
            case DELIVERED:
                order.setDeliveredAt(LocalDateTime.now());
                break;
            case CANCELLED:
                order.setCancelledAt(LocalDateTime.now());
                restoreProductStock(order);
                break;
        }

        Order updatedOrder = orderRepository.save(order);
        log.info("Order status updated: {}", updatedOrder.getOrderNumber());

        return orderMapper.toResponse(updatedOrder);
    }

    @Transactional
    public OrderResponse updatePaymentStatus(Long orderId, PaymentStatus newStatus) {
        log.info("Updating payment status for order ID: {} to: {}", orderId, newStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        order.setPaymentStatus(newStatus);

        if (newStatus == PaymentStatus.PAID && order.getOrderStatus() == OrderStatus.PENDING) {
            order.setOrderStatus(OrderStatus.CONFIRMED);
        }

        Order updatedOrder = orderRepository.save(order);
        log.info("Payment status updated: {}", updatedOrder.getOrderNumber());

        return orderMapper.toResponse(updatedOrder);
    }

    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        log.info("Cancelling order ID: {} by user ID: {}", orderId, userId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only cancel your own orders");
        }

        if (order.getOrderStatus() == OrderStatus.DELIVERED || 
            order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new ValidationException("Cannot cancel order with status: " + order.getOrderStatus());
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        restoreProductStock(order);
        orderRepository.save(order);

        log.info("Order cancelled: {}", order.getOrderNumber());
    }

    public BigDecimal calculateTotalRevenue() {
        return orderRepository.calculateTotalRevenue();
    }

    public BigDecimal calculateRevenueByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.calculateRevenueByDateRange(startDate, endDate);
    }

    public long getOrderCount(OrderStatus status) {
        return orderRepository.countByOrderStatus(status);
    }

    public long getUserOrderCount(Long userId) {
        return orderRepository.countByUserId(userId);
    }

    private String generateOrderNumber() {
        return "ORD-" + LocalDateTime.now().getYear() + "-" + 
               String.format("%06d", UUID.randomUUID().hashCode() & 0xFFFFFF);
    }

    private BigDecimal calculateShippingCost(BigDecimal subtotal) {
        return subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 
            ? BigDecimal.ZERO 
            : STANDARD_SHIPPING_COST;
    }

    private boolean isValidStatusTransition(OrderStatus current, OrderStatus target) {
        return switch (current) {
            case PENDING -> target == OrderStatus.CONFIRMED || target == OrderStatus.CANCELLED;
            case CONFIRMED -> target == OrderStatus.PROCESSING || target == OrderStatus.CANCELLED;
            case PROCESSING -> target == OrderStatus.SHIPPED || target == OrderStatus.CANCELLED;
            case SHIPPED -> target == OrderStatus.DELIVERED;
            case DELIVERED -> false;
            case CANCELLED -> false;
            case REFUNDED -> false;
        };
    }

    private void restoreProductStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
            log.debug("Restored stock for product: {} (+{})", product.getName(), item.getQuantity());
        }
    }
}
