package org.example.aitravelplanner_v01.dto.response.map;

import java.util.List;

/**
 * Data Transfer Object representing nearby points of interest or catalog place search results.
 */
public record NearbyPlaceResponse(
        String placeId,
        String name,
        String formattedAddress,
        Double latitude,
        Double longitude,
        Double rating,
        List<String> types
) {}
