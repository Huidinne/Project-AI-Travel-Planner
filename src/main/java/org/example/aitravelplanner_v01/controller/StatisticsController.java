package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.stats.StatisticsResponse;
import org.example.aitravelplanner_v01.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing API endpoints for platform dashboard statistics and analytics.
 */
@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
@Tag(name = "Dashboard Statistics Module", description = "Endpoints for platform analytics, metrics, and chart data")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard statistics", description = "Retrieves total users, total trips, destinations, reviews, average rating, popular destinations, active users, and monthly growth trends")
    public ApiResponse<StatisticsResponse> getDashboardStatistics() {
        StatisticsResponse response = statisticsService.getDashboardStatistics();
        return ApiResponse.success(response, "Dashboard statistics retrieved successfully", "/api/v1/statistics/dashboard");
    }
}
