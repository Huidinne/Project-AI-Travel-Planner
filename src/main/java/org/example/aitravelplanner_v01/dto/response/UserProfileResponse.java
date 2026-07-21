package org.example.aitravelplanner_v01.dto.response;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing a user's profile information.
 * Implemented as an immutable Java record.
 *
 * @param id                the user's unique database identifier
 * @param email             the user's email address
 * @param firstName         the user's first name
 * @param lastName          the user's last name
 * @param phoneNumber       the user's phone number
 * @param profilePictureUrl the user's profile picture URL
 * @param lastLoginAt       the timestamp of the user's last successful login
 * @param role              the role name assigned to the user
 */
public record UserProfileResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        String profilePictureUrl,
        LocalDateTime lastLoginAt,
        String role
) {}
