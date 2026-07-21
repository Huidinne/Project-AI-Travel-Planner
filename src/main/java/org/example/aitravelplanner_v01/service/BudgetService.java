package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.BudgetResponse;

import java.math.BigDecimal;

/**
 * Service interface specifying business logic for trip financial budget tracking.
 */
public interface BudgetService {

    /**
     * Retrieves budget details for a specific trip ID.
     *
     * @param tripId the trip ID
     * @return budget response record
     */
    BudgetResponse getBudgetByTripId(Long tripId);

    /**
     * Updates target total budget and currency for a trip.
     *
     * @param tripId      the trip ID
     * @param totalBudget the new target budget limit
     * @param currency    currency code (e.g. USD, VND)
     * @return updated budget response record
     */
    BudgetResponse updateBudget(Long tripId, BigDecimal totalBudget, String currency);

    /**
     * Recalculates estimated activity costs for a trip.
     *
     * @param tripId the trip ID
     */
    void recalculateTripBudget(Long tripId);
}
