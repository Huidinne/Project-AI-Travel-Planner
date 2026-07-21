package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.CountryResponse;

import java.util.List;

/**
 * Service interface specifying business logic for Country queries.
 */
public interface CountryService {

    /**
     * Retrieves all available countries.
     *
     * @return list of country responses
     */
    List<CountryResponse> getAllCountries();

    /**
     * Retrieves a country by its primary key ID.
     *
     * @param id the country ID
     * @return country response
     */
    CountryResponse getCountryById(Long id);

    /**
     * Retrieves a country by its unique country code.
     *
     * @param code the ISO country code
     * @return country response
     */
    CountryResponse getCountryByCode(String code);
}
