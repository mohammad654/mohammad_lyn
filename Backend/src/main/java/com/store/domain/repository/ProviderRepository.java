package com.store.domain.repository;

import com.store.domain.entity.Provider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {

    Optional<Provider> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    Page<Provider> findByIsVerified(Boolean isVerified, Pageable pageable);

    @Query("SELECT p FROM Provider p WHERE LOWER(p.businessName) LIKE LOWER(CONCAT('%', :businessName, '%'))")
    Page<Provider> searchByBusinessName(@Param("businessName") String businessName, Pageable pageable);

    Optional<Provider> findByBusinessRegistrationNumber(String registrationNumber);

    long countByIsVerified(Boolean isVerified);

    @Query("SELECT p FROM Provider p WHERE p.commissionRate >= :minRate ORDER BY p.commissionRate DESC")
    Page<Provider> findByCommissionRateGreaterThanEqual(@Param("minRate") java.math.BigDecimal minCommissionRate, Pageable pageable);
}
