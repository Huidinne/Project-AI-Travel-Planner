package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.CreateActivityRequest;
import org.example.aitravelplanner_v01.dto.response.TripActivityResponse;
import org.example.aitravelplanner_v01.service.TripActivityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing API endpoints for itinerary activity management.
 */
@RestController
@RequestMapping("/api/v1/activities")
@RequiredArgsConstructor
@Tag(name = "Trip Activity Sub-Module", description = "Endpoints for scheduling, updating, and removing activities within itinerary days")
public class TripActivityController {

    private final TripActivityService tripActivityService;

    @PostMapping
    @Operation(summary = "Add activity to day", description = "Schedules a destination or custom activity item into a trip day")
    public ApiResponse<TripActivityResponse> addActivity(@Valid @RequestBody CreateActivityRequest request) {
        TripActivityResponse response = tripActivityService.addActivity(request);
        return ApiResponse.success(response, "Activity added successfully", "/api/v1/activities");
    }

    @PutMapping("/{activityId}")
    @Operation(summary = "Update activity", description = "Updates time slot, destination reference, or estimated cost of an activity")
    public ApiResponse<TripActivityResponse> updateActivity(
            @PathVariable Long activityId,
            @Valid @RequestBody CreateActivityRequest request
    ) {
        TripActivityResponse response = tripActivityService.updateActivity(activityId, request);
        return ApiResponse.success(response, "Activity updated successfully", "/api/v1/activities/" + activityId);
    }

    @DeleteMapping("/{activityId}")
    @Operation(summary = "Delete activity", description = "Removes a scheduled activity from its trip day and recalculates trip budget")
    public ApiResponse<Void> deleteActivity(@PathVariable Long activityId) {
        tripActivityService.deleteActivity(activityId);
        return ApiResponse.success(null, "Activity deleted successfully", "/api/v1/activities/" + activityId);
    }

    @GetMapping("/day/{dayId}")
    @Operation(summary = "Get activities by day ID", description = "Retrieves all activities scheduled for a specific trip day")
    public ApiResponse<List<TripActivityResponse>> getActivitiesByDayId(@PathVariable Long dayId) {
        List<TripActivityResponse> response = tripActivityService.getActivitiesByDayId(dayId);
        return ApiResponse.success(response, "Activities retrieved successfully", "/api/v1/activities/day/" + dayId);
    }
}
