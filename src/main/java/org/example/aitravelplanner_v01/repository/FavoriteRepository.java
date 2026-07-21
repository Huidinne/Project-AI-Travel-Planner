package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link Favorite} database operations.
 */
@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    /**
     * Retrieves paginated list of favorites saved by a user.
     *
     * @param userId   the user ID
     * @param pageable pagination parameters
     * @return page of favorites
     */
    Page<Favorite> findByUserId(Long userId, Pageable pageable);

    /**
     * Finds a favorite record by user ID and destination ID.
     *
     * @param userId        the user ID
     * @param destinationId the destination ID
     * @return an {@link Optional} containing the favorite record if present
     */
    Optional<Favorite> findByUserIdAndDestinationId(Long userId, Long destinationId);

    /**
     * Checks if a favorite record exists for a user and destination.
     *
     * @param userId        the user ID
     * @param destinationId the destination ID
     * @return true if exists, false otherwise
     */
    boolean existsByUserIdAndDestinationId(Long userId, Long destinationId);

    /**
     * Deletes a favorite record by user ID and destination ID.
     *
     * @param userId        the user ID
     * @param destinationId the destination ID
     */
    void deleteByUserIdAndDestinationId(Long userId, Long destinationId);
}
