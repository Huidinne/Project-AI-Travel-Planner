package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.common.enums.TripStatus;
import org.example.aitravelplanner_v01.dto.request.CreateTripRequest;
import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateTripRequest;
import org.example.aitravelplanner_v01.dto.response.TripResponse;
import org.example.aitravelplanner_v01.dto.response.TripSummaryResponse;
import org.example.aitravelplanner_v01.dto.response.ai.AiItineraryRecommendationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface specifying core business logic for trip lifecycle management.
 */
public interface TripService {

    /**
     * Creates a new trip, initializing daily schedule and budget.
     *
     * @param request creation parameters
     * @return created trip detail response record
     */
    TripResponse createTrip(CreateTripRequest request);

    /**
     * Generates an AI-powered day-by-day itinerary recommendation for an existing trip owned
     * by the current authenticated user, delegating to {@code AIRecommendationService}.
     *
     * @param id           the trip id (ownership is verified)
     * @param preferences  optional traveler preferences to steer generation
     * @param providerName LLM provider identifier (e.g. "GEMINI")
     * @return structured AI itinerary recommendation
     */
    AiItineraryRecommendationResponse generateAiItinerary(Long id, TravelerPreferencesRequest preferences, String providerName);


    /**
     * Retrieves paginated list of trips for the current authenticated user.
     *
     * @param pageable pagination parameters
     * @return page of trip summary cards
     */
    Page<TripSummaryResponse> getUserTrips(Pageable pageable);

    /**
     * Retrieves paginated list of trips for current user filtered by status.
     *
     * @param status   trip status enum
     * @param pageable pagination parameters
     * @return page of trip summary cards
     */
    Page<TripSummaryResponse> getUserTripsByStatus(TripStatus status, Pageable pageable);

    /**
     * Retrieves full detail payload for a trip by ID.
     *
     * @param id trip ID
     * @return detailed trip response record
     */
    TripResponse getTripById(Long id);

    /**
     * Updates trip metadata and status.
     *
     * @param id      trip ID
     * @param request update parameters
     * @return updated trip response record
     */
    TripResponse updateTrip(Long id, UpdateTripRequest request);

    /**
     * Deletes a trip and cascades removal of all itinerary days, activities, and budget.
     *
     * @param id trip ID
     */
    void deleteTrip(Long id);

    /**
     * Retrieves high-level trip summary report.
     *
     * @param id trip ID
     * @return summary response record
     */
    TripResponse getTripSummary(Long id);
}