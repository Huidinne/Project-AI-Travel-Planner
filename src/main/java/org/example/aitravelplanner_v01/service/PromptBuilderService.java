package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.entity.Trip;

/**
 * Service interface for building provider-independent, optimized LLM prompts.
 */
public interface PromptBuilderService {

    /**
     * Builds a structured LLM prompt for automated itinerary generation.
     *
     * @param trip        the trip entity
     * @param preferences traveler preferences
     * @return provider-independent formatted prompt string
     */
    String buildItineraryGenerationPrompt(Trip trip, TravelerPreferencesRequest preferences);

    /**
     * Builds a structured LLM prompt for budget optimization recommendations.
     *
     * @param trip        the trip entity
     * @param preferences traveler preferences
     * @return provider-independent formatted prompt string
     */
    String buildBudgetOptimizationPrompt(Trip trip, TravelerPreferencesRequest preferences);

    /**
     * Builds a structured LLM prompt for daily route optimization recommendations.
     *
     * @param trip the trip entity
     * @return provider-independent formatted prompt string
     */
    String buildRouteOptimizationPrompt(Trip trip);
}
