package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object for creating a new travel trip.
 */
public record CreateTripRequest(
        @NotBlank(message = "Trip title is required")
        @Size(max = 150, message = "Trip title must not exceed 150 characters")
        String title,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate,

        @DecimalMin(value = "0.00", message = "Total budget must be at least 0")
        BigDecimal totalBudget,

        @Size(max = 10, message = "Currency must not exceed 10 characters")
        String currency,

        @Size(max = 255, message = "Cover image URL must not exceed 255 characters")
        String coverImageUrl
) {}
