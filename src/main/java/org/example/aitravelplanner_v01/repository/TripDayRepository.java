package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.TripDay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link TripDay} database operations.
 */
@Repository
public interface TripDayRepository extends JpaRepository<TripDay, Long> {

    /**
     * Finds all days belonging to a trip ordered by relative day index.
     *
     * @param tripId the parent trip ID
     * @return ordered list of trip days
     */
    List<TripDay> findByTripIdOrderByDayIndexAsc(Long tripId);

    /**
     * Finds a specific day in a trip by day index number (e.g. Day 1).
     *
     * @param tripId   the parent trip ID
     * @param dayIndex the day index
     * @return an {@link Optional} containing the trip day if found
     */
    Optional<TripDay> findByTripIdAndDayIndex(Long tripId, Integer dayIndex);

    /**
     * Finds a specific day in a trip by calendar date.
     *
     * @param tripId the parent trip ID
     * @param date   the calendar date
     * @return an {@link Optional} containing the trip day if found
     */
    Optional<TripDay> findByTripIdAndDate(Long tripId, LocalDate date);

    /**
     * Deletes all days belonging to a specific trip ID.
     *
     * @param tripId the parent trip ID
     */
    void deleteByTripId(Long tripId);
}
