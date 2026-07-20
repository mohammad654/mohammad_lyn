package com.store.application.dto.response;

import com.store.domain.enums.Role;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for user response (outbound data)
 * Excludes sensitive information (password, internal flags)
 * Used in: profile endpoints, user lists, order details
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Role role;
    private Boolean isActive;
    private Boolean emailVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
