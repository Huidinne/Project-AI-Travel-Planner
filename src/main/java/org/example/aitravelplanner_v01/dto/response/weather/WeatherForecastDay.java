package org.example.aitravelplanner_v01.dto.response.weather;

import java.time.LocalDate;

/**
 * Data Transfer Object representing a single day in a multi-day forecast.
 */
public record WeatherForecastDay(
        LocalDate date,
        Double tempMinCelsius,
        Double tempMaxCelsius,
        String weatherCondition,
        String description,
        String iconUrl
) {}
