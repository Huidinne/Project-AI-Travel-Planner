package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link Country} database operations.
 */
@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

    /**
     * Finds a country by its unique country code.
     *
     * @param countryCode the ISO country code
     * @return an {@link Optional} containing the country if found
     */
    Optional<Country> findByCountryCode(String countryCode);

    /**
     * Finds a country by its unique name.
     *
     * @param name the country name
     * @return an {@link Optional} containing the country if found
     */
    Optional<Country> findByName(String name);

    /**
     * Checks if a country exists with the specified country code.
     *
     * @param countryCode the ISO country code
     * @return true if exists, false otherwise
     */
    boolean existsByCountryCode(String countryCode);

    /**
     * Checks if a country exists with the specified name.
     *
     * @param name the country name
     * @return true if exists, false otherwise
     */
    boolean existsByName(String name);
}
