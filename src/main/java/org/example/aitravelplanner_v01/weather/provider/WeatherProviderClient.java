package org.example.aitravelplanner_v01.weather.provider;

import org.example.aitravelplanner_v01.dto.response.weather.WeatherForecastResponse;
import org.example.aitravelplanner_v01.dto.response.weather.WeatherResponse;

/**
 * Strategy interface for external weather provider clients.
 */
public interface WeatherProviderClient {

    /**
     * Unique provider strategy name (e.g. "OPENWEATHERMAP", "WEATHERAPI", "ACCUWEATHER").
     *
     * @return provider key
     */
    String getProviderName();

    /**
     * Fetches current weather snapshot for a location.
     *
     * @param lat          latitude coordinate (optional)
     * @param lon          longitude coordinate (optional)
     * @param locationName location name query (optional)
     * @return current weather response record
     */
    WeatherResponse getCurrentWeather(Double lat, Double lon, String locationName);

    /**
     * Fetches 5-day weather forecast for a location.
     *
     * @param lat          latitude coordinate (optional)
     * @param lon          longitude coordinate (optional)
     * @param locationName location name query (optional)
     * @return 5-day weather forecast response record
     */
    WeatherForecastResponse getFiveDayForecast(Double lat, Double lon, String locationName);
}
