package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Data Transfer Object for creating an activity inside a trip day.
 */
public record CreateActivityRequest(
        @NotNull(message = "Trip day ID is required")
        Long tripDayId,

        Long destinationId,

        @Size(max = 150, message = "Custom title must not exceed 150 characters")
        String customTitle,

        LocalTime startTime,

        LocalTime endTime,

        @DecimalMin(value = "0.00", message = "Estimated cost must be greater than or equal to 0")
        BigDecimal estimatedCost,

        String notes,

        Integer sequenceOrder
) {}
