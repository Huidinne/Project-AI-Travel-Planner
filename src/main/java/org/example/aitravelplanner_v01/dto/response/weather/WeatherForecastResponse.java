package org.example.aitravelplanner_v01.dto.response.weather;

import java.util.List;

/**
 * Data Transfer Object representing multi-day weather forecast results.
 */
public record WeatherForecastResponse(
        String locationName,
        Double latitude,
        Double longitude,
        List<WeatherForecastDay> forecastDays
) {}
