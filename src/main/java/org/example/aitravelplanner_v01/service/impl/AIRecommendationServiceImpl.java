package org.example.aitravelplanner_v01.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.aitravelplanner_v01.ai.provider.LlmProviderClient;
import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.dto.response.ai.AiBudgetOptimizationResponse;
import org.example.aitravelplanner_v01.dto.response.ai.AiItineraryRecommendationResponse;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.service.AIRecommendationService;
import org.example.aitravelplanner_v01.service.PromptBuilderService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Implementation of {@link AIRecommendationService} using the Strategy Pattern to decouple LLM provider calls.
 */
@Service
public class AIRecommendationServiceImpl implements AIRecommendationService {

    private final PromptBuilderService promptBuilderService;
    private final ObjectMapper objectMapper;
    private final Map<String, LlmProviderClient> providerClients;

    public AIRecommendationServiceImpl(
            PromptBuilderService promptBuilderService,
            ObjectMapper objectMapper,
            List<LlmProviderClient> clients
    ) {
        this.promptBuilderService = promptBuilderService;
        this.objectMapper = objectMapper;
        this.providerClients = clients.stream()
                .collect(Collectors.toMap(c -> c.getProviderName().toUpperCase(), c -> c));
    }

    @Override
    public AiItineraryRecommendationResponse generateItinerary(Trip trip, TravelerPreferencesRequest preferences, String providerName) {
        String prompt = promptBuilderService.buildItineraryGenerationPrompt(trip, preferences);
        LlmProviderClient client = resolveProviderClient(providerName);

        String rawResponse = client.generateResponse(prompt);

        try {
            return objectMapper.readValue(rawResponse, AiItineraryRecommendationResponse.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse AI response into structured itinerary: " + e.getMessage(), e);
        }
    }

    @Override
    public AiBudgetOptimizationResponse optimizeBudget(Trip trip, TravelerPreferencesRequest preferences, String providerName) {
        String prompt = promptBuilderService.buildBudgetOptimizationPrompt(trip, preferences);
        LlmProviderClient client = resolveProviderClient(providerName);

        String rawAnalysis = client.generateResponse(prompt);
        boolean isOverBudget = (trip.getBudget() != null &&
                trip.getBudget().getEstimatedCost().compareTo(trip.getBudget().getTotalBudget()) > 0);

        return new AiBudgetOptimizationResponse(
                isOverBudget,
                rawAnalysis,
                List.of(
                        "Consider replacing high-cost attractions with free cultural parks.",
                        "Use public transportation instead of private cabs.",
                        "Look for dining options outside heavy tourist zones."
                )
        );
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<AiItineraryRecommendationResponse> generateItineraryAsync(Trip trip, TravelerPreferencesRequest preferences, String providerName) {
        return CompletableFuture.completedFuture(generateItinerary(trip, preferences, providerName));
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<AiBudgetOptimizationResponse> optimizeBudgetAsync(Trip trip, TravelerPreferencesRequest preferences, String providerName) {
        return CompletableFuture.completedFuture(optimizeBudget(trip, preferences, providerName));
    }

    private LlmProviderClient resolveProviderClient(String providerName) {
        String key = (providerName != null && !providerName.isBlank()) ? providerName.toUpperCase() : "GEMINI";
        LlmProviderClient client = providerClients.get(key);
        if (client == null) {
            throw new ResourceNotFoundException("Unsupported LLM Provider: " + providerName + ". Available providers: " + providerClients.keySet());
        }
        return client;
    }
}
