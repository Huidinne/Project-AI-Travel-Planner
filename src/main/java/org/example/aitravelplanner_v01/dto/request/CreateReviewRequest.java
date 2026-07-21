package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for submitting a review and rating for a destination.
 */
public record CreateReviewRequest(
        @NotNull(message = "Destination ID is required")
        Long destinationId,

        @NotNull(message = "Rating score is required")
        @DecimalMin(value = "1.0", message = "Rating score must be at least 1.0")
        @DecimalMax(value = "5.0", message = "Rating score must not exceed 5.0")
        Double rating,

        @Size(max = 2000, message = "Comment must not exceed 2000 characters")
        String comment
) {}
