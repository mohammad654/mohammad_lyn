package com.store.application.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.store.application.dto.request.ProviderRegistrationRequest;
import com.store.application.dto.response.PageResponse;
import com.store.application.dto.response.ProviderSummaryResponse;
import com.store.application.mapper.ProviderMapper;
import com.store.common.exception.DuplicateResourceException;
import com.store.common.exception.ResourceNotFoundException;
import com.store.common.exception.ValidationException;
import com.store.domain.entity.Provider;
import com.store.domain.entity.User;
import com.store.domain.enums.Role;
import com.store.domain.repository.ProviderRepository;
import com.store.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final ProviderMapper providerMapper;
    private final BCrypt.Hasher passwordHasher;

    @Transactional
    public ProviderSummaryResponse registerProvider(ProviderRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("Passwords do not match");
        }
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordHasher.hashToString(12, request.getPassword().toCharArray()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .role(Role.PROVIDER)
                .isActive(true)
                .emailVerified(false)
                .build();
        User savedUser = userRepository.save(user);
        Provider provider = Provider.builder()
                .user(savedUser)
                .businessName(request.getBusinessName())
                .businessRegistrationNumber(request.getBusinessRegistrationNumber())
                .taxId(request.getTaxId())
                .website(request.getWebsite())
                .businessAddress(request.getBusinessAddress())
                .isVerified(false)
                .build();
        Provider savedProvider = providerRepository.save(provider);
        return providerMapper.toSummaryResponse(savedProvider);
    }

    public PageResponse<ProviderSummaryResponse> getAllProviders(Pageable pageable) {
        Page<Provider> providers = providerRepository.findAll(pageable);
        return PageResponse.of(providers.map(providerMapper::toSummaryResponse));
    }

    public ProviderSummaryResponse getProviderById(Long providerId) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
        return providerMapper.toSummaryResponse(provider);
    }

    public ProviderSummaryResponse getProviderByUserId(Long userId) {
        Provider provider = providerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "userId", userId));
        return providerMapper.toSummaryResponse(provider);
    }

    public PageResponse<ProviderSummaryResponse> getVerifiedProviders(Pageable pageable) {
        Page<Provider> providers = providerRepository.findByIsVerified(true, pageable);
        return PageResponse.of(providers.map(providerMapper::toSummaryResponse));
    }

    public PageResponse<ProviderSummaryResponse> searchProviders(String searchTerm, Pageable pageable) {
        Page<Provider> providers = providerRepository.searchByBusinessName(searchTerm, pageable);
        return PageResponse.of(providers.map(providerMapper::toSummaryResponse));
    }

    @Transactional
    public ProviderSummaryResponse updateProvider(Long providerId, ProviderRegistrationRequest request) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
        provider.setBusinessName(request.getBusinessName());
        provider.setBusinessRegistrationNumber(request.getBusinessRegistrationNumber());
        provider.setTaxId(request.getTaxId());
        provider.setWebsite(request.getWebsite());
        provider.setBusinessAddress(request.getBusinessAddress());
        Provider updatedProvider = providerRepository.save(provider);
        return providerMapper.toSummaryResponse(updatedProvider);
    }

    @Transactional
    public ProviderSummaryResponse verifyProvider(Long providerId) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
        provider.setIsVerified(true);
        provider.setVerificationDate(LocalDateTime.now());
        Provider verifiedProvider = providerRepository.save(provider);
        return providerMapper.toSummaryResponse(verifiedProvider);
    }

    @Transactional
    public void unverifyProvider(Long providerId) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
        provider.setIsVerified(false);
        provider.setVerificationDate(null);
        providerRepository.save(provider);
    }

    @Transactional
    public void updateCommissionRate(Long providerId, BigDecimal rate) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));
        provider.setCommissionRate(rate);
        providerRepository.save(provider);
    }

    public long getProviderCount(boolean verified) {
        return providerRepository.countByIsVerified(verified);
    }
}