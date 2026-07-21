package org.example.aitravelplanner_v01.dto.response.ai;

import java.util.List;

/**
 * Data Transfer Object representing an AI recommended daily schedule.
 */
public record AiDayRecommendation(
        Integer dayIndex,
        String date,
        String title,
        List<AiActivityRecommendation> activities
) {}
