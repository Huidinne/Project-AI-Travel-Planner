package org.example.aitravelplanner_v01.dto.response;

/**
 * Data Transfer Object representing category taxonomy information.
 */
public record CategoryResponse(
        Long id,
        String name,
        String slug,
        String iconUrl
) {}
