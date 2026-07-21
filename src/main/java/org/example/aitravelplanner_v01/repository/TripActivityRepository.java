package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.TripActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing {@link TripActivity} database operations.
 */
@Repository
public interface TripActivityRepository extends JpaRepository<TripActivity, Long> {

    /**
     * Finds all activities scheduled for a trip day ordered by sequence position.
     *
     * @param tripDayId the parent trip day ID
     * @return ordered list of activities
     */
    List<TripActivity> findByTripDayIdOrderBySequenceOrderAsc(Long tripDayId);

    /**
     * Finds all activities scheduled for a trip day ordered by start time.
     *
     * @param tripDayId the parent trip day ID
     * @return time-ordered list of activities
     */
    List<TripActivity> findByTripDayIdOrderByStartTimeAsc(Long tripDayId);

    /**
     * Finds all activities referencing a specific catalog destination.
     *
     * @param destinationId the destination ID
     * @return list of activities referencing the destination
     */
    List<TripActivity> findByDestinationId(Long destinationId);

    /**
     * Deletes all activities belonging to a trip day ID.
     *
     * @param tripDayId the parent trip day ID
     */
    void deleteByTripDayId(Long tripDayId);
}
