package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object for recording AI recommendation generation history log entries.
 */
public record CreateRecommendationHistoryRequest(
        @NotNull(message = "User ID is required")
        Long userId,

        @NotBlank(message = "Provider is required")
        String provider,

        @NotBlank(message = "Prompt content is required")
        String prompt,

        @NotBlank(message = "AI response content is required")
        String aiResponse,

        Long executionTimeMs
) {}
