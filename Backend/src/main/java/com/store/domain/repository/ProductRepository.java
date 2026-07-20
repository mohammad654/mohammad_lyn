package com.store.domain.repository;

import com.store.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlugAndIsDeletedFalse(String slug);

    Optional<Product> findBySkuAndIsDeletedFalse(String sku);

    boolean existsBySku(String sku);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId " +
           "AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.provider.id = :providerId " +
           "AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findByProviderId(@Param("providerId") Long providerId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isFeatured = true " +
           "AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findFeaturedProducts(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice " +
           "AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                    @Param("maxPrice") BigDecimal maxPrice, 
                                    Pageable pageable);

    @Query("SELECT p FROM Product p WHERE (LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND p.isActive = true AND p.isDeleted = false")
    Page<Product> searchProducts(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= p.lowStockThreshold " +
           "AND (:providerId IS NULL OR p.provider.id = :providerId) " +
           "AND p.isActive = true AND p.isDeleted = false")
    List<Product> findLowStockProducts(@Param("providerId") Long providerId);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.provider.id = :providerId " +
           "AND p.isDeleted = false")
    long countByProviderId(@Param("providerId") Long providerId);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId " +
           "AND p.isActive = true AND p.isDeleted = false")
    long countByCategoryId(@Param("categoryId") Long categoryId);

    @Query("SELECT p FROM Product p WHERE p.category.id IN :categoryIds " +
           "AND p.isActive = true AND p.isDeleted = false")
    Page<Product> findByCategoryIdIn(@Param("categoryIds") List<Long> categoryIds, Pageable pageable);
}
