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
 * Strategy provider implementation for WeatherAPI.com API.
 */
@Component("weatherApiProviderClient")
public class WeatherApiProviderClient implements WeatherProviderClient {

    @Value("${weather.api-key:mock-weatherapi-key}")
    private String apiKey;

    @Override
    public String getProviderName() {
        return "WEATHERAPI";
    }

    @Override
    public WeatherResponse getCurrentWeather(Double lat, Double lon, String locationName) {
        String resolvedLocation = (locationName != null && !locationName.isBlank()) ? locationName : "Hanoi";
        Double resolvedLat = (lat != null) ? lat : 21.02;
        Double resolvedLon = (lon != null) ? lon : 105.83;

        return new WeatherResponse(
                resolvedLocation,
                resolvedLat,
                resolvedLon,
                28.0,
                30.5,
                80,
                11.5,
                "Clouds",
                "Overcast clouds",
                "https://cdn.weatherapi.com/weather/64x64/day/119.png",
                LocalDateTime.now()
        );
    }

    @Override
    public WeatherForecastResponse getFiveDayForecast(Double lat, Double lon, String locationName) {
        String resolvedLocation = (locationName != null && !locationName.isBlank()) ? locationName : "Hanoi";
        Double resolvedLat = (lat != null) ? lat : 21.02;
        Double resolvedLon = (lon != null) ? lon : 105.83;

        List<WeatherForecastDay> days = new ArrayList<>();
        LocalDate startDate = LocalDate.now();

        for (int i = 0; i < 5; i++) {
            days.add(new WeatherForecastDay(
                    startDate.plusDays(i),
                    22.5 + i,
                    29.5 + i,
                    "Cloudy",
                    "Overcast skies",
                    "https://cdn.weatherapi.com/weather/64x64/day/119.png"
            ));
        }

        return new WeatherForecastResponse(resolvedLocation, resolvedLat, resolvedLon, days);
    }
}
