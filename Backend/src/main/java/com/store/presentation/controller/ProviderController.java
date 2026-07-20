package com.store.presentation.controller;

import com.store.application.dto.request.ProviderRegistrationRequest;
import com.store.application.dto.response.ProviderSummaryResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.service.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/providers")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;

    @PostMapping("/register")
    public ResponseEntity<ProviderSummaryResponse> registerProvider(@Valid @RequestBody ProviderRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(providerService.registerProvider(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProviderSummaryResponse> getProviderById(@PathVariable Long id) {
        return ResponseEntity.ok(providerService.getProviderById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ProviderSummaryResponse> getProviderByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(providerService.getProviderByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProviderSummaryResponse>> getAllProviders(Pageable pageable) {
        return ResponseEntity.ok(providerService.getAllProviders(pageable));
    }

    @GetMapping("/verified")
    public ResponseEntity<PageResponse<ProviderSummaryResponse>> getVerifiedProviders(Pageable pageable) {
        return ResponseEntity.ok(providerService.getVerifiedProviders(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ProviderSummaryResponse>> searchProviders(@RequestParam String businessName, Pageable pageable) {
        return ResponseEntity.ok(providerService.searchProviders(businessName, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProviderSummaryResponse> updateProvider(@PathVariable Long id, @Valid @RequestBody ProviderRegistrationRequest request) {
        return ResponseEntity.ok(providerService.updateProvider(id, request));
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<Void> verifyProvider(@PathVariable Long id) {
        providerService.verifyProvider(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/unverify")
    public ResponseEntity<Void> unverifyProvider(@PathVariable Long id) {
        providerService.unverifyProvider(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/commission")
    public ResponseEntity<Void> updateCommissionRate(@PathVariable Long id, @RequestParam BigDecimal rate) {
        providerService.updateCommissionRate(id, rate);
        return ResponseEntity.noContent().build();
    }
}
