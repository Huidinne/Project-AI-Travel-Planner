package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.CountryResponse;
import org.example.aitravelplanner_v01.entity.Country;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.CountryMapper;
import org.example.aitravelplanner_v01.repository.CountryRepository;
import org.example.aitravelplanner_v01.service.impl.CountryServiceImpl;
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
class CountryServiceImplTest {

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private CountryMapper countryMapper;

    @InjectMocks
    private CountryServiceImpl countryService;

    private Country country;
    private CountryResponse countryResponse;

    @BeforeEach
    void setUp() {
        country = Country.builder()
                .id(1L)
                .name("Vietnam")
                .countryCode("VN")
                .description("Southeast Asian country")
                .flagUrl("/flags/vn.png")
                .build();

        countryResponse = new CountryResponse(1L, "Vietnam", "VN", "Southeast Asian country", "/flags/vn.png");
    }

    @Test
    void getAllCountries_Success() {
        when(countryRepository.findAll()).thenReturn(List.of(country));
        when(countryMapper.toCountryResponseList(List.of(country))).thenReturn(List.of(countryResponse));

        List<CountryResponse> result = countryService.getAllCountries();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Vietnam", result.get(0).name());
        verify(countryRepository, times(1)).findAll();
    }

    @Test
    void getCountryById_Success() {
        when(countryRepository.findById(1L)).thenReturn(Optional.of(country));
        when(countryMapper.toCountryResponse(country)).thenReturn(countryResponse);

        CountryResponse result = countryService.getCountryById(1L);

        assertNotNull(result);
        assertEquals("VN", result.countryCode());
        verify(countryRepository, times(1)).findById(1L);
    }

    @Test
    void getCountryById_NotFound() {
        when(countryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> countryService.getCountryById(99L));
    }

    @Test
    void getCountryByCode_Success() {
        when(countryRepository.findByCountryCode("VN")).thenReturn(Optional.of(country));
        when(countryMapper.toCountryResponse(country)).thenReturn(countryResponse);

        CountryResponse result = countryService.getCountryByCode("VN");

        assertNotNull(result);
        assertEquals("Vietnam", result.name());
        verify(countryRepository, times(1)).findByCountryCode("VN");
    }

    @Test
    void getCountryByCode_NotFound() {
        when(countryRepository.findByCountryCode("XX")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> countryService.getCountryByCode("XX"));
    }
}
