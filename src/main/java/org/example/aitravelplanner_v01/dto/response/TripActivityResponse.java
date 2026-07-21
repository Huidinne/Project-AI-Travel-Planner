package org.example.aitravelplanner_v01.dto.response;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Data Transfer Object representing a scheduled trip activity.
 */
public record TripActivityResponse(
        Long id,
        Long tripDayId,
        DestinationSummaryResponse destination,
        String customTitle,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal estimatedCost,
        String notes,
        Integer sequenceOrder
) {}
