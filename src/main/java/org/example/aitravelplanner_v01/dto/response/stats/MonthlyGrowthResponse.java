package org.example.aitravelplanner_v01.dto.response.stats;

/**
 * Data Transfer Object representing monthly user registration and trip creation growth statistics for chart visualization.
 */
public record MonthlyGrowthResponse(
        String monthLabel,
        Long newUsersCount,
        Long newTripsCount
) {}
