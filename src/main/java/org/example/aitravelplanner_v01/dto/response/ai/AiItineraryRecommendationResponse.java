package org.example.aitravelplanner_v01.dto.response.ai;

import java.util.List;

/**
 * Data Transfer Object representing complete AI itinerary recommendations.
 */
public record AiItineraryRecommendationResponse(
        String tripTitle,
        String summary,
        List<AiDayRecommendation> days
) {}
