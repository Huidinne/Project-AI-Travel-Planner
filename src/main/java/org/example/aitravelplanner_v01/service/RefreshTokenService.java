package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.entity.RefreshToken;

/**
 * Service interface defining contracts for refresh token session management.
 */
public interface RefreshTokenService {

    /**
     * Generates a new secure refresh token for the specified user ID.
     *
     * @param userId the user's database identifier
     * @return the created RefreshToken entity
     */
    RefreshToken createRefreshToken(Long userId);

    /**
     * Verifies if a refresh token has expired.
     * Throws an exception if expired, or returns the verified token.
     *
     * @param token the RefreshToken entity to inspect
     * @return the verified RefreshToken entity
     */
    RefreshToken verifyExpiration(RefreshToken token);

    /**
     * Revokes a refresh token, rendering it invalid for future access token rotation requests.
     *
     * @param token the raw refresh token string to revoke
     */
    void revokeToken(String token);
}
