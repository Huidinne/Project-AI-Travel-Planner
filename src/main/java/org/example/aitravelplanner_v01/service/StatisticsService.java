package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.stats.StatisticsResponse;

/**
 * Service interface specifying business logic for platform dashboard analytics and chart metrics.
 */
public interface StatisticsService {

    /**
     * Aggregates platform metrics including counts, popular destinations, active users, and monthly growth trends.
     *
     * @return dashboard statistics response payload
     */
    StatisticsResponse getDashboardStatistics();
}
