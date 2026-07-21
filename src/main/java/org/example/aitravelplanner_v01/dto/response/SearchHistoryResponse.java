package org.example.aitravelplanner_v01.dto.response;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing a recorded search history entry.
 */
public record SearchHistoryResponse(
        Long id,
        Long userId,
        String keyword,
        String destinationName,
        String filtersJson,
        LocalDateTime createdAt
) {}
