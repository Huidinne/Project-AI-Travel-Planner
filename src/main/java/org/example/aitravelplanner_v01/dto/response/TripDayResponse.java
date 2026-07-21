package org.example.aitravelplanner_v01.dto.response;

import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object representing a daily schedule within a trip.
 */
public record TripDayResponse(
        Long id,
        Integer dayIndex,
        LocalDate date,
        String title,
        String notes,
        List<TripActivityResponse> activities
) {}
