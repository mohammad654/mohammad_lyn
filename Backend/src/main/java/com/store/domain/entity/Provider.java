package com.store.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Provider entity - Business partner who lists products
 * One-to-one relationship with User (role = PROVIDER)
 */
@Entity
@Table(name = "providers", indexes = {
    @Index(name = "idx_user", columnList = "user_id"),
    @Index(name = "idx_verified", columnList = "is_verified")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Provider extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true, 
                foreignKey = @ForeignKey(name = "fk_provider_user"))
    private User user;

    @NotBlank(message = "Business name is required")
    @Size(max = 150, message = "Business name must not exceed 150 characters")
    @Column(name = "business_name", nullable = false, length = 150)
    private String businessName;

    @Size(max = 50, message = "Registration number must not exceed 50 characters")
    @Column(name = "business_registration_number", length = 50)
    private String businessRegistrationNumber;

    @Size(max = 50, message = "Tax ID must not exceed 50 characters")
    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Size(max = 255, message = "Website URL must not exceed 255 characters")
    @Column(length = 255)
    private String website;

    @Column(name = "business_address", columnDefinition = "TEXT")
    private String businessAddress;

    @DecimalMin(value = "0.00", message = "Commission rate must be at least 0%")
    @DecimalMax(value = "100.00", message = "Commission rate must not exceed 100%")
    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal commissionRate = BigDecimal.valueOf(10.00);

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "verification_date")
    private LocalDateTime verificationDate;
}
