package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.CityResponse;

import java.util.List;

/**
 * Service interface specifying business logic for City queries.
 */
public interface CityService {

    /**
     * Retrieves all available cities.
     *
     * @return list of city responses
     */
    List<CityResponse> getAllCities();

    /**
     * Retrieves all cities belonging to a parent country ID.
     *
     * @param countryId the country ID
     * @return list of city responses
     */
    List<CityResponse> getCitiesByCountryId(Long countryId);

    /**
     * Retrieves a city by its primary key ID.
     *
     * @param id the city ID
     * @return city response
     */
    CityResponse getCityById(Long id);
}
