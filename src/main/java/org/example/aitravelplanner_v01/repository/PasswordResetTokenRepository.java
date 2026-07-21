package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link PasswordResetToken} database operations.
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    /**
     * Finds a password reset token by its unique string token value.
     *
     * @param token the token string
     * @return an {@link Optional} containing the PasswordResetToken if found, or empty
     */
    Optional<PasswordResetToken> findByToken(String token);

    /**
     * Deletes all password reset tokens expired before the specified timestamp.
     *
     * @param now the cutoff timestamp
     */
    void deleteByExpiryDateBefore(java.time.Instant now);
}
