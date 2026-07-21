package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.aitravelplanner_v01.common.enums.TripStatus;

import java.time.LocalDate;

/**
 * Data Transfer Object for updating trip details.
 */
public record UpdateTripRequest(
        @NotBlank(message = "Trip title is required")
        @Size(max = 150, message = "Trip title must not exceed 150 characters")
        String title,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        TripStatus status,

        @Size(max = 255, message = "Cover image URL must not exceed 255 characters")
        String coverImageUrl
) {}
