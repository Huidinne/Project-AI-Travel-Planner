package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.common.enums.TripStatus;
import org.example.aitravelplanner_v01.entity.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link Trip} database operations.
 */
@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    /**
     * Retrieves paginated list of trips owned by a specific user.
     *
     * @param userId   the owner user ID
     * @param pageable pagination parameters
     * @return page of trips
     */
    Page<Trip> findByUserId(Long userId, Pageable pageable);

    /**
     * Retrieves all trips owned by a specific user.
     *
     * @param userId the owner user ID
     * @return list of trips
     */
    List<Trip> findByUserId(Long userId);

    /**
     * Retrieves paginated list of trips owned by a user filtered by status.
     *
     * @param userId   the owner user ID
     * @param status   the trip status
     * @param pageable pagination parameters
     * @return page of matching trips
     */
    Page<Trip> findByUserIdAndStatus(Long userId, TripStatus status, Pageable pageable);

    /**
     * Finds a trip by ID and verifies user ownership.
     *
     * @param id     the trip ID
     * @param userId the owner user ID
     * @return an {@link Optional} containing the trip if owned by user
     */
    Optional<Trip> findByIdAndUserId(Long id, Long userId);

    /**
     * Checks if a trip exists for a specific ID and user ownership.
     *
     * @param id     the trip ID
     * @param userId the owner user ID
     * @return true if trip exists and belongs to user
     */
    boolean existsByIdAndUserId(Long id, Long userId);
}
