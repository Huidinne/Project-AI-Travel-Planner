package org.example.aitravelplanner_v01.dto.response;

/**
 * Data Transfer Object representing country information.
 */
public record CountryResponse(
        Long id,
        String name,
        String countryCode,
        String description,
        String flagUrl
) {}
