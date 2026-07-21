package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.TravelCompanion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link TravelCompanion} database operations.
 */
@Repository
public interface TravelCompanionRepository extends JpaRepository<TravelCompanion, Long> {

    /**
     * Finds all invited travel companions for a trip.
     *
     * @param tripId the parent trip ID
     * @return list of companions
     */
    List<TravelCompanion> findByTripId(Long tripId);

    /**
     * Finds a companion record by trip ID and companion email.
     *
     * @param tripId         the parent trip ID
     * @param companionEmail the companion email
     * @return an {@link Optional} containing the companion record if found
     */
    Optional<TravelCompanion> findByTripIdAndCompanionEmail(Long tripId, String companionEmail);

    /**
     * Checks if a companion invite exists for a trip ID and email.
     *
     * @param tripId         the parent trip ID
     * @param companionEmail the companion email
     * @return true if exists, false otherwise
     */
    boolean existsByTripIdAndCompanionEmail(Long tripId, String companionEmail);

    /**
     * Deletes all companion invites belonging to a trip ID.
     *
     * @param tripId the parent trip ID
     */
    void deleteByTripId(Long tripId);
}
