package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.City;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link City} database operations.
 */
@Repository
public interface CityRepository extends JpaRepository<City, Long> {

    /**
     * Finds all cities belonging to a specific country.
     *
     * @param countryId the parent country ID
     * @return list of matching cities
     */
    List<City> findByCountryId(Long countryId);

    /**
     * Finds all cities belonging to a specific country with pagination support.
     *
     * @param countryId the parent country ID
     * @param pageable  pagination parameters
     * @return page of matching cities
     */
    Page<City> findByCountryId(Long countryId, Pageable pageable);

    /**
     * Finds a city by its parent country ID and city name.
     *
     * @param countryId the parent country ID
     * @param name      the city name
     * @return an {@link Optional} containing the city if found
     */
    Optional<City> findByCountryIdAndName(Long countryId, String name);
}
