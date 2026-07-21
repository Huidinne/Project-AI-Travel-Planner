package org.example.aitravelplanner_v01.dto.response;

/**
 * Data Transfer Object representing city information.
 */
public record CityResponse(
        Long id,
        String name,
        String stateRegion,
        String description,
        Long countryId,
        String countryName
) {}
