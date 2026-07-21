package org.example.aitravelplanner_v01.dto.response.ai;

import java.math.BigDecimal;

/**
 * Data Transfer Object representing an AI recommended activity item.
 */
public record AiActivityRecommendation(
        String title,
        String startTime,
        String endTime,
        BigDecimal estimatedCost,
        String notes
) {}
