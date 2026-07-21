package org.example.aitravelplanner_v01.dto.response.stats;

/**
 * Data Transfer Object representing the most popular destination statistics.
 */
public record PopularDestinationResponse(
        Long id,
        String title,
        String cityName,
        String countryName,
        Double rating,
        Long totalActivitiesScheduled
) {}
