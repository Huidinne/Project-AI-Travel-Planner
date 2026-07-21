package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link Review} database operations.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Retrieves paginated reviews for a destination.
     *
     * @param destinationId the destination ID
     * @param pageable      pagination parameters
     * @return page of reviews
     */
    Page<Review> findByDestinationId(Long destinationId, Pageable pageable);

    /**
     * Finds a review written by a user for a specific destination.
     *
     * @param userId        the user ID
     * @param destinationId the destination ID
     * @return an {@link Optional} containing the review if found
     */
    Optional<Review> findByUserIdAndDestinationId(Long userId, Long destinationId);

    /**
     * Checks if a user has already reviewed a destination.
     *
     * @param userId        the user ID
     * @param destinationId the destination ID
     * @return true if review exists, false otherwise
     */
    boolean existsByUserIdAndDestinationId(Long userId, Long destinationId);

    /**
     * Calculates the average rating score for a destination.
     *
     * @param destinationId the destination ID
     * @return average score or null if no reviews
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.destination.id = :destinationId")
    Double findAverageRatingByDestinationId(@Param("destinationId") Long destinationId);

    /**
     * Counts total number of reviews for a destination.
     *
     * @param destinationId the destination ID
     * @return total count
     */
    long countByDestinationId(Long destinationId);

    /**
     * Calculates the overall platform average rating across all destination reviews.
     *
     * @return overall average rating score or null
     */
    @Query("SELECT AVG(r.rating) FROM Review r")
    Double findOverallAverageRating();
}
