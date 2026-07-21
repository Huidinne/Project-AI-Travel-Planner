package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.enums.TripStatus;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.CreateTripRequest;
import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateTripRequest;
import org.example.aitravelplanner_v01.dto.response.TripResponse;
import org.example.aitravelplanner_v01.dto.response.TripSummaryResponse;
import org.example.aitravelplanner_v01.dto.response.ai.AiItineraryRecommendationResponse;
import org.example.aitravelplanner_v01.service.TripService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing API endpoints for Trip Planning management.
 */
@RestController
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
@Tag(name = "Trip Planning Module", description = "Endpoints for creating, managing, and viewing user travel trips")
public class TripController {

    private final TripService tripService;

    @PostMapping
    @Operation(summary = "Create a new trip", description = "Initializes a travel trip project, auto-generating daily schedule days and budget allocation")
    public ApiResponse<TripResponse> createTrip(@Valid @RequestBody CreateTripRequest request) {
        TripResponse response = tripService.createTrip(request);
        return ApiResponse.success(response, "Trip created successfully", "/api/v1/trips");
    }

    @PostMapping("/{id}/generate-itinerary")
    @Operation(summary = "Generate AI itinerary", description = "Uses the configured LLM provider (default GEMINI) to generate a structured day-by-day itinerary for the given trip owned by the current user")
    public ApiResponse<AiItineraryRecommendationResponse> generateItinerary(
            @PathVariable Long id,
            @Parameter(description = "LLM provider strategy identifier (GEMINI, OPENAI, CLAUDE)")
            @RequestParam(defaultValue = "GEMINI") String provider,
            @RequestBody(required = false) TravelerPreferencesRequest preferences
    ) {
        AiItineraryRecommendationResponse response = tripService.generateAiItinerary(id, preferences, provider);
        return ApiResponse.success(response, "Itinerary generated successfully", "/api/v1/trips/" + id + "/generate-itinerary");
    }

    @GetMapping
    @Operation(summary = "Get user trips", description = "Retrieves a paginated list of trip cards owned by the authenticated user")
    public ApiResponse<Page<TripSummaryResponse>> getUserTrips(
            @Parameter(description = "Zero-indexed page number")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Optional filter by trip status")
            @RequestParam(required = false) TripStatus status
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDate").descending());
        Page<TripSummaryResponse> trips = (status != null)
                ? tripService.getUserTripsByStatus(status, pageable)
                : tripService.getUserTrips(pageable);

        return ApiResponse.success(trips, "Trips retrieved successfully", "/api/v1/trips");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get trip details by ID", description = "Retrieves complete detail payload for a trip owned by the authenticated user")
    public ApiResponse<TripResponse> getTripById(@PathVariable Long id) {
        TripResponse response = tripService.getTripById(id);
        return ApiResponse.success(response, "Trip details retrieved successfully", "/api/v1/trips/" + id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update trip details", description = "Updates trip metadata, dates, or status for a trip owned by the authenticated user")
    public ApiResponse<TripResponse> updateTrip(@PathVariable Long id, @Valid @RequestBody UpdateTripRequest request) {
        TripResponse response = tripService.updateTrip(id, request);
        return ApiResponse.success(response, "Trip updated successfully", "/api/v1/trips/" + id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete trip", description = "Deletes a trip and cascades removal of all associated days, activities, and budget")
    public ApiResponse<Void> deleteTrip(@PathVariable Long id) {
        tripService.deleteTrip(id);
        return ApiResponse.success(null, "Trip deleted successfully", "/api/v1/trips/" + id);
    }

    @GetMapping("/{id}/summary")
    @Operation(summary = "Get trip summary report", description = "Retrieves high-level summary detail report for a trip")
    public ApiResponse<TripResponse> getTripSummary(@PathVariable Long id) {
        TripResponse response = tripService.getTripSummary(id);
        return ApiResponse.success(response, "Trip summary retrieved successfully", "/api/v1/trips/" + id + "/summary");
    }
}