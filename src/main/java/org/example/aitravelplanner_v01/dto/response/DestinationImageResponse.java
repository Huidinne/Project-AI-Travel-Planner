package org.example.aitravelplanner_v01.dto.response;

/**
 * Data Transfer Object representing destination media image asset.
 */
public record DestinationImageResponse(
        Long id,
        String imageUrl,
        String caption,
        Boolean isPrimary,
        Integer displayOrder
) {}
