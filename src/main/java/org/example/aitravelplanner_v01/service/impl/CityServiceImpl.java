package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.response.CityResponse;
import org.example.aitravelplanner_v01.entity.City;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.CityMapper;
import org.example.aitravelplanner_v01.repository.CityRepository;
import org.example.aitravelplanner_v01.service.CityService;
import org.example.aitravelplanner_v01.config.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service implementation for City business operations.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;
    private final CityMapper cityMapper;

    @Override
    @Cacheable(value = CacheConfig.CACHE_CITIES)
    public List<CityResponse> getAllCities() {
        List<City> cities = cityRepository.findAll();
        return cityMapper.toCityResponseList(cities);
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_CITIES, key = "'country_' + #countryId")
    public List<CityResponse> getCitiesByCountryId(Long countryId) {
        List<City> cities = cityRepository.findByCountryId(countryId);
        return cityMapper.toCityResponseList(cities);
    }

    @Override
    @Cacheable(value = CacheConfig.CACHE_CITIES, key = "#id")
    public CityResponse getCityById(Long id) {
        City city = cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + id));
        return cityMapper.toCityResponse(city);
    }
}
