package org.example.aitravelplanner_v01.dto.response;

import org.example.aitravelplanner_v01.common.enums.TripStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for complete trip details including itinerary days and budget details.
 */
public record TripResponse(
        Long id,
        Long userId,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        Integer totalDays,
        TripStatus status,
        String coverImageUrl,
        BudgetResponse budget,
        List<TripDayResponse> tripDays,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
