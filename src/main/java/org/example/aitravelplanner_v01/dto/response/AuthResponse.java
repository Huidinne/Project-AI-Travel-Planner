package org.example.aitravelplanner_v01.dto.response;

/**
 * Data Transfer Object representing successful authentication tokens payload response.
 * Implemented as an immutable Java record.
 *
 * @param accessToken  the signed JWT access token
 * @param refreshToken the UUID refresh token string
 * @param tokenType    the token type prefix (e.g. Bearer)
 * @param expiresIn    the access token expiry duration in milliseconds
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn
) {}
