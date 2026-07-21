package org.example.aitravelplanner_v01.dto.response.weather;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing current weather conditions.
 */
public record WeatherResponse(
        String locationName,
        Double latitude,
        Double longitude,
        Double temperatureCelsius,
        Double feelsLikeCelsius,
        Integer humidityPercent,
        Double windSpeedKmh,
        String weatherCondition,
        String description,
        String iconUrl,
        LocalDateTime timestamp
) {}
