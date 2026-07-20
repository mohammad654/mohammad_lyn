package com.store.domain.repository;

import com.store.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByProductId(Long productId);

    List<OrderItem> findByProviderId(Long providerId);

    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.provider.id = :providerId AND oi.order.paymentStatus = 'PAID'")
    BigDecimal calculateProviderRevenue(@Param("providerId") Long providerId);

    @Query("SELECT COALESCE(SUM(oi.totalPrice), 0) FROM OrderItem oi WHERE oi.provider.id = :providerId AND oi.order.paymentStatus = 'PAID' AND oi.order.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal calculateProviderRevenueByDateRange(@Param("providerId") Long providerId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.product.id = :productId AND oi.order.paymentStatus = 'PAID'")
    Long countProductSales(@Param("productId") Long productId);

    @Query(value = "SELECT product_id, SUM(quantity) as total_sold FROM order_items oi JOIN orders o ON oi.order_id = o.id WHERE o.payment_status = 'PAID' GROUP BY product_id ORDER BY total_sold DESC LIMIT :limit", nativeQuery = true)
    List<Object[]> findBestSellingProducts(@Param("limit") int limit);

    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.provider.id = :providerId AND oi.order.paymentStatus = 'PAID'")
    long countByProviderId(@Param("providerId") Long providerId);
}
