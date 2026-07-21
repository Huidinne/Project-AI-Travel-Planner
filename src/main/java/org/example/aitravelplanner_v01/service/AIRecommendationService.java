package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.dto.response.ai.AiBudgetOptimizationResponse;
import org.example.aitravelplanner_v01.dto.response.ai.AiItineraryRecommendationResponse;
import org.example.aitravelplanner_v01.entity.Trip;

import java.util.concurrent.CompletableFuture;

/**
 * Service interface for AI-driven travel recommendations and itinerary generation.
 */
public interface AIRecommendationService {

    /**
     * Generates a structured AI itinerary recommendation for a trip.
     *
     * @param trip         the trip entity
     * @param preferences  traveler preferences
     * @param providerName LLM provider strategy identifier (e.g. "GEMINI", "OPENAI", "CLAUDE")
     * @return structured itinerary recommendation response DTO
     */
    AiItineraryRecommendationResponse generateItinerary(Trip trip, TravelerPreferencesRequest preferences, String providerName);

    /**
     * Asynchronously generates a structured AI itinerary recommendation for a trip.
     *
     * @param trip         the trip entity
     * @param preferences  traveler preferences
     * @param providerName LLM provider strategy identifier
     * @return CompletableFuture wrapping the itinerary recommendation response
     */
    CompletableFuture<AiItineraryRecommendationResponse> generateItineraryAsync(Trip trip, TravelerPreferencesRequest preferences, String providerName);

    /**
     * Generates structured budget optimization advice.
     *
     * @param trip         the trip entity
     * @param preferences  traveler preferences
     * @param providerName LLM provider strategy identifier
     * @return structured budget optimization response DTO
     */
    AiBudgetOptimizationResponse optimizeBudget(Trip trip, TravelerPreferencesRequest preferences, String providerName);

    /**
     * Asynchronously generates structured budget optimization advice.
     *
     * @param trip         the trip entity
     * @param preferences  traveler preferences
     * @param providerName LLM provider strategy identifier
     * @return CompletableFuture wrapping the budget optimization response
     */
    CompletableFuture<AiBudgetOptimizationResponse> optimizeBudgetAsync(Trip trip, TravelerPreferencesRequest preferences, String providerName);
}
