package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.weather.WeatherForecastResponse;
import org.example.aitravelplanner_v01.dto.response.weather.WeatherResponse;
import org.example.aitravelplanner_v01.entity.City;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.service.impl.WeatherServiceImpl;
import org.example.aitravelplanner_v01.weather.provider.OpenWeatherMapProviderClient;
import org.example.aitravelplanner_v01.weather.provider.WeatherApiProviderClient;
import org.example.aitravelplanner_v01.weather.provider.WeatherProviderClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherServiceImplTest {

    @Mock
    private DestinationRepository destinationRepository;

    private WeatherServiceImpl weatherService;
    private Destination destination;

    @BeforeEach
    void setUp() {
        List<WeatherProviderClient> clients = List.of(
                new OpenWeatherMapProviderClient(),
                new WeatherApiProviderClient()
        );

        weatherService = new WeatherServiceImpl(destinationRepository, clients);

        City city = City.builder().id(10L).name("Da Nang").build();
        destination = Destination.builder()
                .id(100L)
                .title("My Khe Beach")
                .latitude(16.05)
                .longitude(108.20)
                .city(city)
                .build();
    }

    @Test
    void getCurrentWeatherByCoordinates_Success() {
        WeatherResponse response = weatherService.getCurrentWeatherByCoordinates(16.05, 108.20);

        assertNotNull(response);
        assertEquals(16.05, response.latitude());
        assertEquals(108.20, response.longitude());
        assertNotNull(response.temperatureCelsius());
    }

    @Test
    void getCurrentWeatherByLocation_Success() {
        WeatherResponse response = weatherService.getCurrentWeatherByLocation("Da Nang");

        assertNotNull(response);
        assertEquals("Da Nang", response.locationName());
    }

    @Test
    void getCurrentWeatherByDestinationId_Success() {
        when(destinationRepository.findById(100L)).thenReturn(Optional.of(destination));

        WeatherResponse response = weatherService.getCurrentWeatherByDestinationId(100L);

        assertNotNull(response);
        assertEquals("Da Nang", response.locationName());
        verify(destinationRepository, times(1)).findById(100L);
    }

    @Test
    void getFiveDayForecastByLocation_Success() {
        WeatherForecastResponse response = weatherService.getFiveDayForecastByLocation("Da Nang");

        assertNotNull(response);
        assertEquals(5, response.forecastDays().size());
    }
}
