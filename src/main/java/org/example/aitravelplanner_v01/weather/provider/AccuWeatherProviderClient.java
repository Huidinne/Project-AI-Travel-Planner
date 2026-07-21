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
 * Strategy provider implementation for AccuWeather API.
 */
@Component("accuWeatherProviderClient")
public class AccuWeatherProviderClient implements WeatherProviderClient {

    @Value("${weather.api-key:mock-accuweather-key}")
    private String apiKey;

    @Override
    public String getProviderName() {
        return "ACCUWEATHER";
    }

    @Override
    public WeatherResponse getCurrentWeather(Double lat, Double lon, String locationName) {
        String resolvedLocation = (locationName != null && !locationName.isBlank()) ? locationName : "Ho Chi Minh City";
        Double resolvedLat = (lat != null) ? lat : 10.82;
        Double resolvedLon = (lon != null) ? lon : 106.63;

        return new WeatherResponse(
                resolvedLocation,
                resolvedLat,
                resolvedLon,
                31.0,
                35.0,
                70,
                16.0,
                "Rain",
                "Light tropical shower",
                "https://www.accuweather.com/images/icons/rain.png",
                LocalDateTime.now()
        );
    }

    @Override
    public WeatherForecastResponse getFiveDayForecast(Double lat, Double lon, String locationName) {
        String resolvedLocation = (locationName != null && !locationName.isBlank()) ? locationName : "Ho Chi Minh City";
        Double resolvedLat = (lat != null) ? lat : 10.82;
        Double resolvedLon = (lon != null) ? lon : 106.63;

        List<WeatherForecastDay> days = new ArrayList<>();
        LocalDate startDate = LocalDate.now();

        for (int i = 0; i < 5; i++) {
            days.add(new WeatherForecastDay(
                    startDate.plusDays(i),
                    25.0 + i,
                    33.0 + i,
                    "Showers",
                    "Scattered rain showers",
                    "https://www.accuweather.com/images/icons/rain.png"
            ));
        }

        return new WeatherForecastResponse(resolvedLocation, resolvedLat, resolvedLon, days);
    }
}
