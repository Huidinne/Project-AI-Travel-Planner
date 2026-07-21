package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.CityResponse;
import org.example.aitravelplanner_v01.entity.City;
import org.example.aitravelplanner_v01.entity.Country;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.CityMapper;
import org.example.aitravelplanner_v01.repository.CityRepository;
import org.example.aitravelplanner_v01.service.impl.CityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CityServiceImplTest {

    @Mock
    private CityRepository cityRepository;

    @Mock
    private CityMapper cityMapper;

    @InjectMocks
    private CityServiceImpl cityService;

    private City city;
    private CityResponse cityResponse;

    @BeforeEach
    void setUp() {
        Country country = Country.builder().id(1L).name("Vietnam").countryCode("VN").build();
        city = City.builder()
                .id(10L)
                .name("Da Nang")
                .stateRegion("Central Vietnam")
                .description("Coastal city")
                .country(country)
                .build();

        cityResponse = new CityResponse(10L, "Da Nang", "Central Vietnam", "Coastal city", 1L, "Vietnam");
    }

    @Test
    void getAllCities_Success() {
        when(cityRepository.findAll()).thenReturn(List.of(city));
        when(cityMapper.toCityResponseList(List.of(city))).thenReturn(List.of(cityResponse));

        List<CityResponse> result = cityService.getAllCities();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Da Nang", result.get(0).name());
        verify(cityRepository, times(1)).findAll();
    }

    @Test
    void getCitiesByCountryId_Success() {
        when(cityRepository.findByCountryId(1L)).thenReturn(List.of(city));
        when(cityMapper.toCityResponseList(List.of(city))).thenReturn(List.of(cityResponse));

        List<CityResponse> result = cityService.getCitiesByCountryId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Vietnam", result.get(0).countryName());
        verify(cityRepository, times(1)).findByCountryId(1L);
    }

    @Test
    void getCityById_Success() {
        when(cityRepository.findById(10L)).thenReturn(Optional.of(city));
        when(cityMapper.toCityResponse(city)).thenReturn(cityResponse);

        CityResponse result = cityService.getCityById(10L);

        assertNotNull(result);
        assertEquals("Da Nang", result.name());
        verify(cityRepository, times(1)).findById(10L);
    }

    @Test
    void getCityById_NotFound() {
        when(cityRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> cityService.getCityById(99L));
    }
}
