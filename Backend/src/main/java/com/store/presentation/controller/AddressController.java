package com.store.presentation.controller;

import com.store.application.dto.request.AddressRequest;
import com.store.application.dto.response.AddressResponse;
import com.store.application.service.AddressService;
import com.store.domain.enums.AddressType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<AddressResponse> createAddress(@Valid @RequestBody AddressRequest request, @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.createAddress(request, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponse> getAddressById(@PathVariable Long id, @RequestParam Long userId) {
        return ResponseEntity.ok(addressService.getAddressById(id, userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AddressResponse>> getUserAddresses(@PathVariable Long userId) {
        return ResponseEntity.ok(addressService.getUserAddresses(userId));
    }

    @GetMapping("/user/{userId}/type/{type}")
    public ResponseEntity<List<AddressResponse>> getUserAddressesByType(@PathVariable Long userId, @PathVariable AddressType type) {
        return ResponseEntity.ok(addressService.getUserAddressesByType(userId, type));
    }

    @GetMapping("/user/{userId}/default/{type}")
    public ResponseEntity<AddressResponse> getDefaultAddress(@PathVariable Long userId, @PathVariable AddressType type) {
        return ResponseEntity.ok(addressService.getDefaultAddress(userId, type));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> updateAddress(@PathVariable Long id, @Valid @RequestBody AddressRequest request, @RequestParam Long userId) {
        return ResponseEntity.ok(addressService.updateAddress(id, request, userId));
    }

    @PostMapping("/{id}/set-default")
    public ResponseEntity<Void> setDefaultAddress(@PathVariable Long id, @RequestParam Long userId) {
        addressService.setDefaultAddress(id, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long id, @RequestParam Long userId) {
        addressService.deleteAddress(id, userId);
        return ResponseEntity.noContent().build();
    }
}
