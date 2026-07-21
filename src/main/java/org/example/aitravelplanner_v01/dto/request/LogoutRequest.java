package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object containing parameters required to log out a user session.
 * Implemented as an immutable Java record with validation.
 *
 * @param refreshToken the UUID refresh token string to invalidate
 */
public record LogoutRequest(
        @NotBlank(message = "Refresh token is required to execute logout")
        String refreshToken
) {}
