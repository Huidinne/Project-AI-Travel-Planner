package org.example.aitravelplanner_v01.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object representing a user's complete profile information.
 * Implemented as an immutable Java record.
 */
public record UserProfileResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        String profilePictureUrl,
        LocalDateTime lastLoginAt,
        String role,
        String gender,
        LocalDate dateOfBirth,
        String timezone,
        String address,
        String bio,
        String preferredLanguage,
        String preferredCurrency
) {}
