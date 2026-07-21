package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.weather.WeatherForecastResponse;
import org.example.aitravelplanner_v01.dto.response.weather.WeatherResponse;

/**
 * Service interface specifying business logic for weather snapshots and 5-day forecasts.
 */
public interface WeatherService {

    /**
     * Fetches current weather snapshot for latitude and longitude coordinates.
     *
     * @param lat latitude coordinate
     * @param lon longitude coordinate
     * @return current weather response record
     */
    WeatherResponse getCurrentWeatherByCoordinates(Double lat, Double lon);

    /**
     * Fetches current weather snapshot by location/city name.
     *
     * @param locationName location name e.g. "Da Nang"
     * @return current weather response record
     */
    WeatherResponse getCurrentWeatherByLocation(String locationName);

    /**
     * Fetches current weather snapshot for a catalog destination ID.
     *
     * @param destinationId destination ID
     * @return current weather response record
     */
    WeatherResponse getCurrentWeatherByDestinationId(Long destinationId);

    /**
     * Fetches 5-day weather forecast for latitude and longitude coordinates.
     *
     * @param lat latitude coordinate
     * @param lon longitude coordinate
     * @return 5-day weather forecast response record
     */
    WeatherForecastResponse getFiveDayForecastByCoordinates(Double lat, Double lon);

    /**
     * Fetches 5-day weather forecast by location/city name.
     *
     * @param locationName location name
     * @return 5-day weather forecast response record
     */
    WeatherForecastResponse getFiveDayForecastByLocation(String locationName);

    /**
     * Fetches 5-day weather forecast for a catalog destination ID.
     *
     * @param destinationId destination ID
     * @return 5-day weather forecast response record
     */
    WeatherForecastResponse getFiveDayForecastByDestinationId(Long destinationId);
}
