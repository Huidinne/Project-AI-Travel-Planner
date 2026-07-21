package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.TripDayResponse;
import org.example.aitravelplanner_v01.service.TripDayService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing API endpoints for managing trip daily schedules.
 */
@RestController
@RequestMapping("/api/v1/trips/{tripId}/days")
@RequiredArgsConstructor
@Tag(name = "Trip Days Sub-Module", description = "Endpoints for managing daily itinerary schedules within a trip")
public class TripDayController {

    private final TripDayService tripDayService;

    @PostMapping
    @Operation(summary = "Add day to trip", description = "Appends a custom day schedule or note to a trip")
    public ApiResponse<TripDayResponse> addDayToTrip(
            @PathVariable Long tripId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String notes
    ) {
        TripDayResponse response = tripDayService.addDayToTrip(tripId, title, notes);
        return ApiResponse.success(response, "Trip day added successfully", "/api/v1/trips/" + tripId + "/days");
    }

    @GetMapping
    @Operation(summary = "Get days by trip ID", description = "Retrieves all itinerary days belonging to a specific trip ID")
    public ApiResponse<List<TripDayResponse>> getDaysByTripId(@PathVariable Long tripId) {
        List<TripDayResponse> response = tripDayService.getDaysByTripId(tripId);
        return ApiResponse.success(response, "Trip days retrieved successfully", "/api/v1/trips/" + tripId + "/days");
    }

    @GetMapping("/{dayId}")
    @Operation(summary = "Get day details by ID", description = "Retrieves day details and scheduled activities for a trip day")
    public ApiResponse<TripDayResponse> getDayById(@PathVariable Long tripId, @PathVariable Long dayId) {
        TripDayResponse response = tripDayService.getDayById(dayId);
        return ApiResponse.success(response, "Trip day retrieved successfully", "/api/v1/trips/" + tripId + "/days/" + dayId);
    }
}
