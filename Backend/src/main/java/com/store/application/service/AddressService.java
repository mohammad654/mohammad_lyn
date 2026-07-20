package com.store.application.service;

import com.store.application.dto.request.AddressRequest;
import com.store.application.dto.response.AddressResponse;
import com.store.application.mapper.AddressMapper;
import com.store.common.exception.ResourceNotFoundException;
import com.store.common.exception.UnauthorizedException;
import com.store.common.exception.ValidationException;
import com.store.domain.entity.Address;
import com.store.domain.entity.User;
import com.store.domain.enums.AddressType;
import com.store.domain.repository.AddressRepository;
import com.store.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Address entity operations
 * Handles user address book management with default address logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;

    private static final int MAX_ADDRESSES_PER_USER = 10;

    /**
     * Create new address for user
     * @param request Address creation request
     * @param userId User ID (from authenticated user context)
     * @return Created address response
     * @throws ResourceNotFoundException if user not found
     * @throws ValidationException if address limit exceeded
     */
    @Transactional
    public AddressResponse createAddress(AddressRequest request, Long userId) {
        log.info("Creating new address for user ID: {}", userId);

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check address limit
        long addressCount = addressRepository.countByUserId(userId);
        if (addressCount >= MAX_ADDRESSES_PER_USER) {
            throw new ValidationException(
                String.format("Maximum %d addresses allowed per user", MAX_ADDRESSES_PER_USER)
            );
        }

        // Map DTO to entity
        Address address = addressMapper.toEntity(request);
        address.setUser(user);

        // If this is set as default, unset other defaults of same type
        if (request.getIsDefault() != null && request.getIsDefault()) {
            addressRepository.unsetDefaultAddresses(userId, request.getAddressType());
            log.debug("Unset existing default {} address for user ID: {}", request.getAddressType(), userId);
        } else if (addressCount == 0) {
            // First address is automatically default
            address.setIsDefault(true);
            log.debug("First address set as default for user ID: {}", userId);
        }

        // Save address
        Address savedAddress = addressRepository.save(address);
        log.info("Address created successfully with ID: {} for user ID: {}", savedAddress.getId(), userId);

        return addressMapper.toResponse(savedAddress);
    }

    /**
     * Get address by ID
     * @param addressId Address ID
     * @param userId User ID (for ownership validation)
     * @return Address response
     * @throws ResourceNotFoundException if address not found
     * @throws UnauthorizedException if user doesn't own the address
     */
    public AddressResponse getAddressById(Long addressId, Long userId) {
        log.debug("Fetching address ID: {} for user ID: {}", addressId, userId);
        
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));

        // Verify ownership
        if (!address.getUser().getId().equals(userId)) {
            log.warn("Unauthorized address access attempt by user ID: {}", userId);
            throw new UnauthorizedException("You can only access your own addresses");
        }

        return addressMapper.toResponse(address);
    }

    /**
     * Get all addresses for a user
     * @param userId User ID
     * @return List of user's addresses
     */
    public List<AddressResponse> getUserAddresses(Long userId) {
        log.debug("Fetching all addresses for user ID: {}", userId);
        
        List<Address> addresses = addressRepository.findByUserId(userId);
        
        return addresses.stream()
                .map(addressMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get addresses by type for a user
     * @param userId User ID
     * @param addressType Address type (SHIPPING or BILLING)
     * @return List of addresses of specified type
     */
    public List<AddressResponse> getUserAddressesByType(Long userId, AddressType addressType) {
        log.debug("Fetching {} addresses for user ID: {}", addressType, userId);
        
        List<Address> addresses = addressRepository.findByUserIdAndAddressType(userId, addressType);
        
        return addresses.stream()
                .map(addressMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get default address for user by type
     * @param userId User ID
     * @param addressType Address type
     * @return Default address response or null if not set
     */
    public AddressResponse getDefaultAddress(Long userId, AddressType addressType) {
        log.debug("Fetching default {} address for user ID: {}", addressType, userId);
        
        return addressRepository.findByUserIdAndAddressTypeAndIsDefaultTrue(userId, addressType)
                .map(addressMapper::toResponse)
                .orElse(null);
    }

    /**
     * Get any default address for user (useful for checkout)
     * @param userId User ID
     * @return Default address response or null if not set
     */
    public AddressResponse getAnyDefaultAddress(Long userId) {
        log.debug("Fetching any default address for user ID: {}", userId);
        
        return addressRepository.findByUserIdAndIsDefaultTrue(userId)
                .map(addressMapper::toResponse)
                .orElse(null);
    }

    /**
     * Update address
     * @param addressId Address ID
     * @param request Updated address data
     * @param userId User ID (for ownership validation)
     * @return Updated address response
     * @throws ResourceNotFoundException if address not found
     * @throws UnauthorizedException if user doesn't own the address
     */
    @Transactional
    public AddressResponse updateAddress(Long addressId, AddressRequest request, Long userId) {
        log.info("Updating address ID: {} for user ID: {}", addressId, userId);
        
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));

        // Verify ownership
        if (!address.getUser().getId().equals(userId)) {
            log.warn("Unauthorized address update attempt by user ID: {}", userId);
            throw new UnauthorizedException("You can only update your own addresses");
        }

        // If setting as default, unset other defaults of same type
        if (request.getIsDefault() != null && request.getIsDefault() && !address.getIsDefault()) {
            addressRepository.unsetDefaultAddresses(userId, request.getAddressType());
            log.debug("Unset existing default {} address for user ID: {}", request.getAddressType(), userId);
        }

        // Update fields
        addressMapper.updateEntityFromRequest(request, address);
        
        Address updatedAddress = addressRepository.save(address);
        log.info("Address updated successfully for ID: {}", addressId);

        return addressMapper.toResponse(updatedAddress);
    }

    /**
     * Set address as default
     * @param addressId Address ID
     * @param userId User ID (for ownership validation)
     * @throws ResourceNotFoundException if address not found
     * @throws UnauthorizedException if user doesn't own the address
     */
    @Transactional
    public void setDefaultAddress(Long addressId, Long userId) {
        log.info("Setting address ID: {} as default for user ID: {}", addressId, userId);
        
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));

        // Verify ownership
        if (!address.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only modify your own addresses");
        }

        // Unset other defaults of same type
        addressRepository.unsetDefaultAddresses(userId, address.getAddressType());
        
        // Set this as default
        address.setIsDefault(true);
        addressRepository.save(address);
        
        log.info("Address ID: {} set as default {} address", addressId, address.getAddressType());
    }

    /**
     * Delete address
     * @param addressId Address ID
     * @param userId User ID (for ownership validation)
     * @throws ResourceNotFoundException if address not found
     * @throws UnauthorizedException if user doesn't own the address
     * @throws ValidationException if trying to delete last address
     */
    @Transactional
    public void deleteAddress(Long addressId, Long userId) {
        log.info("Deleting address ID: {} for user ID: {}", addressId, userId);
        
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));

        // Verify ownership
        if (!address.getUser().getId().equals(userId)) {
            log.warn("Unauthorized address deletion attempt by user ID: {}", userId);
            throw new UnauthorizedException("You can only delete your own addresses");
        }

        // If this was default, set another address as default (if exists)
        if (address.getIsDefault()) {
            List<Address> otherAddresses = addressRepository.findByUserIdAndAddressType(
                userId, address.getAddressType()
            ).stream()
             .filter(a -> !a.getId().equals(addressId))
             .toList();

            if (!otherAddresses.isEmpty()) {
                Address newDefault = otherAddresses.get(0);
                newDefault.setIsDefault(true);
                addressRepository.save(newDefault);
                log.debug("Set address ID: {} as new default {} address", 
                         newDefault.getId(), address.getAddressType());
            }
        }

        // Delete address
        addressRepository.delete(address);
        log.info("Address deleted successfully for ID: {}", addressId);
    }

    /**
     * Get address count for user
     * @param userId User ID
     * @return Count of addresses
     */
    public long getAddressCount(Long userId) {
        return addressRepository.countByUserId(userId);
    }

    /**
     * Check if user has any addresses
     * @param userId User ID
     * @return true if user has at least one address
     */
    public boolean hasAddresses(Long userId) {
        return addressRepository.existsByUserId(userId);
    }
}
