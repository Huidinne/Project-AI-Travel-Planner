package org.example.aitravelplanner_v01.dto.response;

/**
 * Data Transfer Object representing aggregated search frequency statistics.
 */
public record FrequentSearchResponse(
        String searchTerm,
        Long searchCount
) {}
