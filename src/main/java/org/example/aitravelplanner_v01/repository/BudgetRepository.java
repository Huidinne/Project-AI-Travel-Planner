package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link Budget} database operations.
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    /**
     * Finds the 1:1 financial budget record for a specific trip.
     *
     * @param tripId the parent trip ID
     * @return an {@link Optional} containing the budget if present
     */
    Optional<Budget> findByTripId(Long tripId);

    /**
     * Deletes the budget record belonging to a specific trip ID.
     *
     * @param tripId the parent trip ID
     */
    void deleteByTripId(Long tripId);
}
