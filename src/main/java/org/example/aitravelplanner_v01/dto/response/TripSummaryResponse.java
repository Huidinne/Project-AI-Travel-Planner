package org.example.aitravelplanner_v01.dto.response;

import org.example.aitravelplanner_v01.common.enums.TripStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object for lightweight trip summary card listings.
 */
public record TripSummaryResponse(
        Long id,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        Integer totalDays,
        TripStatus status,
        String coverImageUrl,
        BigDecimal totalBudget,
        BigDecimal estimatedCost,
        String currency
) {}
