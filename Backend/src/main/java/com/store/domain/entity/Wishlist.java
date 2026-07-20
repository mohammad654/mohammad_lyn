package com.store.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Wishlist entity - User saved products (authenticated users only)
 * Guest wishlist will be session-based (handled in application layer)
 */
@Entity
@Table(name = "wishlist", 
    uniqueConstraints = {
        @UniqueConstraint(name = "unique_user_product", columnNames = {"user_id", "product_id"})
    },
    indexes = {
        @Index(name = "idx_user", columnList = "user_id"),
        @Index(name = "idx_product", columnList = "product_id")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, 
                foreignKey = @ForeignKey(name = "fk_wishlist_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, 
                foreignKey = @ForeignKey(name = "fk_wishlist_product"))
    private Product product;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
