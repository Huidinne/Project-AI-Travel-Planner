package org.example.aitravelplanner_v01.dto.request;

/**
 * Data Transfer Object for recording a user search query.
 */
public record CreateSearchHistoryRequest(
        String keyword,
        String destinationName,
        String filtersJson
) {}
