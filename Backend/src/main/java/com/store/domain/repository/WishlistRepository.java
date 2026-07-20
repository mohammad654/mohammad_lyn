package com.store.domain.repository;

import com.store.domain.entity.Wishlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    Page<Wishlist> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Wishlist> findByUserId(Long userId);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    Optional<Wishlist> findByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

    long countByUserId(Long userId);

    void deleteByUserId(Long userId);

    List<Wishlist> findByProductId(Long productId);

    long countByProductId(Long productId);

    @Query(value = "SELECT product_id, COUNT(*) as wishlist_count FROM wishlist GROUP BY product_id ORDER BY wishlist_count DESC LIMIT :limit", nativeQuery = true)
    List<Object[]> findMostWishlistedProducts(@Param("limit") int limit);
}
