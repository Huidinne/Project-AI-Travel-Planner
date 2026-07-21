package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object containing refresh token details for access token rotation.
 * Implemented as an immutable Java record with validation.
 *
 * @param refreshToken the UUID refresh token string
 */
public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token is required")
        String refreshToken
) {}
