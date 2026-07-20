package com.store.application.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.store.application.dto.request.UserRegistrationRequest;
import com.store.application.dto.request.UserLoginRequest;
import com.store.application.dto.response.UserResponse;
import com.store.application.dto.response.PageResponse;
import com.store.application.mapper.UserMapper;
import com.store.common.exception.DuplicateResourceException;
import com.store.common.exception.ResourceNotFoundException;
import com.store.common.exception.UnauthorizedException;
import com.store.domain.entity.User;
import com.store.domain.enums.Role;
import com.store.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final BCrypt.Hasher passwordHasher;
    private final BCrypt.Verifyer passwordVerifier;

    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        log.info("Registering new user: {}", request.getEmail());
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }
        
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        
        User user = userMapper.toEntity(request);
        String hash = passwordHasher.hashToString(12, request.getPassword().toCharArray());
        user.setPasswordHash(hash);
        user.setRole(Role.USER);
        
        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getEmail());
        
        return userMapper.toResponse(savedUser);
    }

    public UserResponse authenticateUser(UserLoginRequest request) {
        log.info("Authenticating user: {}", request.getEmail());
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: User not found - {}", request.getEmail());
                    return new UnauthorizedException("Invalid email or password");
                });
        
        if (!user.getIsActive()) {
            log.warn("Login failed: Account inactive - {}", request.getEmail());
            throw new UnauthorizedException("Account is inactive");
        }
        
        BCrypt.Result result = passwordVerifier.verify(
            request.getPassword().toCharArray(), 
            user.getPasswordHash()
        );
        
        if (!result.verified) {
            log.warn("Login failed: Invalid password - {}", request.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        }
        
        log.info("User authenticated successfully: {}", user.getEmail());
        return userMapper.toResponse(user);
    }

    public UserResponse getUserById(Long userId) {
        log.debug("Fetching user by ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return userMapper.toResponse(user);
    }

    public long getUserCountByRole(Role role) {
        return userRepository.countByRole(role);
    }

    public PageResponse<UserResponse> getAllUsers(Pageable pageable) {
        log.debug("Fetching all users - Page: {}", pageable.getPageNumber());
        Page<User> users = userRepository.findAll(pageable);
        return PageResponse.of(users.map(userMapper::toResponse));
    }
}
