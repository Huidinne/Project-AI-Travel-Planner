package org.example.aitravelplanner_v01.dto.response.stats;

import java.util.List;

/**
 * Data Transfer Object representing aggregate platform dashboard metrics and chart statistics.
 */
public record StatisticsResponse(
        Long totalUsers,
        Long totalTrips,
        Long totalDestinations,
        Long totalReviews,
        Double averageRating,
        PopularDestinationResponse mostPopularDestination,
        List<ActiveUserResponse> mostActiveUsers,
        List<MonthlyGrowthResponse> monthlyGrowth
) {}
