package org.example.aitravelplanner_v01.weather.provider;

import org.example.aitravelplanner_v01.dto.response.weather.WeatherForecastDay;
import org.example.aitravelplanner_v01.dto.response.weather.WeatherForecastResponse;
import org.example.aitravelplanner_v01.dto.response.weather.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Strategy provider implementation for OpenWeatherMap API.
 */
@Component("openWeatherMapProviderClient")
public class OpenWeatherMapProviderClient implements WeatherProviderClient {

    @Value("${weather.api-key:mock-openweather-key}")
    private String apiKey;

    @Override
    public String getProviderName() {
        return "OPENWEATHERMAP";
    }

    @Override
    public WeatherResponse getCurrentWeather(Double lat, Double lon, String locationName) {
        String resolvedLocation = (locationName != null && !locationName.isBlank()) ? locationName : "Da Nang";
        Double resolvedLat = (lat != null) ? lat : 16.05;
        Double resolvedLon = (lon != null) ? lon : 108.20;

        return new WeatherResponse(
                resolvedLocation,
                resolvedLat,
                resolvedLon,
                29.5,
                32.0,
                75,
                14.2,
                "Clear",
                "Clear sunny sky",
                "https://openweathermap.org/img/wn/01d@2x.png",
                LocalDateTime.now()
        );
    }

    @Override
    public WeatherForecastResponse getFiveDayForecast(Double lat, Double lon, String locationName) {
        String resolvedLocation = (locationName != null && !locationName.isBlank()) ? locationName : "Da Nang";
        Double resolvedLat = (lat != null) ? lat : 16.05;
        Double resolvedLon = (lon != null) ? lon : 108.20;

        List<WeatherForecastDay> days = new ArrayList<>();
        LocalDate startDate = LocalDate.now();

        for (int i = 0; i < 5; i++) {
            days.add(new WeatherForecastDay(
                    startDate.plusDays(i),
                    24.0 + i,
                    31.0 + i,
                    (i % 2 == 0) ? "Sunny" : "Partly Cloudy",
                    (i % 2 == 0) ? "Clear skies" : "Passing clouds",
                    "https://openweathermap.org/img/wn/02d@2x.png"
            ));
        }

        return new WeatherForecastResponse(resolvedLocation, resolvedLat, resolvedLon, days);
    }
}
