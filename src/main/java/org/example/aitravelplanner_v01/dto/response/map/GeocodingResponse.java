package org.example.aitravelplanner_v01.dto.response.map;

/**
 * Data Transfer Object representing geocoding and reverse geocoding results.
 */
public record GeocodingResponse(
        String formattedAddress,
        Double latitude,
        Double longitude,
        String placeId
) {}
