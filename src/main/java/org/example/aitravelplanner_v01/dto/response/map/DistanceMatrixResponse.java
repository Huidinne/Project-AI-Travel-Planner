package org.example.aitravelplanner_v01.dto.response.map;

/**
 * Data Transfer Object representing distance matrix and travel time calculation results.
 */
public record DistanceMatrixResponse(
        String originAddress,
        String destinationAddress,
        Double distanceMeters,
        Double distanceKm,
        Long durationSeconds,
        String durationHumanReadable
) {}
