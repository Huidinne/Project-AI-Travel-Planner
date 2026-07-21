package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.response.CountryResponse;
import org.example.aitravelplanner_v01.entity.Country;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.CountryMapper;
import org.example.aitravelplanner_v01.repository.CountryRepository;
import org.example.aitravelplanner_v01.service.CountryService;
import org.example.aitravelplanner_v01.config.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service implementation for Country business operations.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CountryServiceImpl implements CountryService {

    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;

    @Override
    @Cacheable(value = CacheConfig.CACHE_COUNTRIES)
    public List<CountryResponse> getAllCountries() {
        List<Country> countries = countryRepository.findAll();
        return countryMapper.toCountryResponseList(countries);
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_COUNTRIES, key = "#id")
    public CountryResponse getCountryById(Long id) {
        Country country = countryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with ID: " + id));
        return countryMapper.toCountryResponse(country);
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_COUNTRIES, key = "#code")
    public CountryResponse getCountryByCode(String code) {
        Country country = countryRepository.findByCountryCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with code: " + code));
        return countryMapper.toCountryResponse(country);
    }
}
