package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.RefreshToken;
import org.example.aitravelplanner_v01.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link RefreshToken} database operations.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Finds a refresh token by its unique string token value.
     *
     * @param token the token string
     * @return an {@link Optional} containing the RefreshToken if found, or empty
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Deletes all refresh tokens registered for a specific User account.
     *
     * @param user the target owner user
     */
    void deleteByUser(User user);

    /**
     * Deletes all refresh tokens expired before the specified timestamp.
     *
     * @param now the cutoff timestamp
     */
    void deleteByExpiryDateBefore(java.time.Instant now);
}
