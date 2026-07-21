package org.example.aitravelplanner_v01.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Data Transfer Object representing full admin-facing user management details.
 */
public record AdminUserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        String avatarUrl,
        LocalDate dateOfBirth,
        Boolean isActive,
        Boolean isEmailVerified,
        Set<String> roles,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
