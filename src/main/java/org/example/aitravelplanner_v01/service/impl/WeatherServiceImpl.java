package org.example.aitravelplanner_v01.service.impl;

import org.example.aitravelplanner_v01.dto.response.weather.WeatherForecastResponse;
import org.example.aitravelplanner_v01.dto.response.weather.WeatherResponse;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.service.WeatherService;
import org.example.aitravelplanner_v01.weather.provider.WeatherProviderClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of {@link WeatherService} using Strategy Pattern for external weather providers.
 */
@Service
public class WeatherServiceImpl implements WeatherService {

    private final DestinationRepository destinationRepository;
    private final Map<String, WeatherProviderClient> providerClients;

    @Value("${weather.provider:OPENWEATHERMAP}")
    private String defaultProviderName;

    public WeatherServiceImpl(DestinationRepository destinationRepository, List<WeatherProviderClient> clients) {
        this.destinationRepository = destinationRepository;
        this.providerClients = clients.stream()
                .collect(Collectors.toMap(c -> c.getProviderName().toUpperCase(), c -> c));
    }

    @Override
    public WeatherResponse getCurrentWeatherByCoordinates(Double lat, Double lon) {
        WeatherProviderClient client = resolveProviderClient();
        return client.getCurrentWeather(lat, lon, null);
    }

    @Override
    public WeatherResponse getCurrentWeatherByLocation(String locationName) {
        WeatherProviderClient client = resolveProviderClient();
        return client.getCurrentWeather(null, null, locationName);
    }

    @Override
    public WeatherResponse getCurrentWeatherByDestinationId(Long destinationId) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + destinationId));

        WeatherProviderClient client = resolveProviderClient();
        String location = (destination.getCity() != null) ? destination.getCity().getName() : destination.getTitle();
        return client.getCurrentWeather(destination.getLatitude(), destination.getLongitude(), location);
    }

    @Override
    public WeatherForecastResponse getFiveDayForecastByCoordinates(Double lat, Double lon) {
        WeatherProviderClient client = resolveProviderClient();
        return client.getFiveDayForecast(lat, lon, null);
    }

    @Override
    public WeatherForecastResponse getFiveDayForecastByLocation(String locationName) {
        WeatherProviderClient client = resolveProviderClient();
        return client.getFiveDayForecast(null, null, locationName);
    }

    @Override
    public WeatherForecastResponse getFiveDayForecastByDestinationId(Long destinationId) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + destinationId));

        WeatherProviderClient client = resolveProviderClient();
        String location = (destination.getCity() != null) ? destination.getCity().getName() : destination.getTitle();
        return client.getFiveDayForecast(destination.getLatitude(), destination.getLongitude(), location);
    }

    private WeatherProviderClient resolveProviderClient() {
        String key = (defaultProviderName != null && !defaultProviderName.isBlank()) ? defaultProviderName.toUpperCase() : "OPENWEATHERMAP";
        WeatherProviderClient client = providerClients.get(key);
        if (client == null) {
            throw new ResourceNotFoundException("Unsupported Weather Provider: " + defaultProviderName + ". Available providers: " + providerClients.keySet());
        }
        return client;
    }
}
