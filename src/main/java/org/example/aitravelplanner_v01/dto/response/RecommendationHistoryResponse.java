package org.example.aitravelplanner_v01.dto.response;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing an AI recommendation history record.
 */
public record RecommendationHistoryResponse(
        Long id,
        Long userId,
        String provider,
        String prompt,
        String aiResponse,
        Long executionTimeMs,
        LocalDateTime createdAt
) {}
