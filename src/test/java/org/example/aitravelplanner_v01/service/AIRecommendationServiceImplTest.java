package org.example.aitravelplanner_v01.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.aitravelplanner_v01.ai.provider.GeminiLlmProviderClient;
import org.example.aitravelplanner_v01.ai.provider.LlmProviderClient;
import org.example.aitravelplanner_v01.ai.provider.OpenAiLlmProviderClient;
import org.example.aitravelplanner_v01.dto.response.ai.AiBudgetOptimizationResponse;
import org.example.aitravelplanner_v01.dto.response.ai.AiItineraryRecommendationResponse;
import org.example.aitravelplanner_v01.entity.Budget;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.service.impl.AIRecommendationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AIRecommendationServiceImplTest {

    @Mock
    private PromptBuilderService promptBuilderService;

    private AIRecommendationServiceImpl aiRecommendationService;
    private Trip trip;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        List<LlmProviderClient> clients = List.of(
                new GeminiLlmProviderClient(),
                new OpenAiLlmProviderClient()
        );

        aiRecommendationService = new AIRecommendationServiceImpl(promptBuilderService, objectMapper, clients);

        trip = Trip.builder()
                .id(1L)
                .title("Da Nang Getaway")
                .startDate(LocalDate.of(2026, 9, 1))
                .endDate(LocalDate.of(2026, 9, 3))
                .build();

        Budget budget = Budget.builder()
                .trip(trip)
                .totalBudget(new BigDecimal("300.00"))
                .estimatedCost(new BigDecimal("250.00"))
                .currency("USD")
                .build();
        trip.setBudget(budget);
    }

    @Test
    void generateItinerary_GeminiStrategy_Success() {
        AiItineraryRecommendationResponse response = aiRecommendationService.generateItinerary(trip, null, "GEMINI");

        assertNotNull(response);
        assertEquals("AI Planned Trip", response.tripTitle());
        assertFalse(response.days().isEmpty());
    }

    @Test
    void generateItinerary_OpenAiStrategy_Success() {
        AiItineraryRecommendationResponse response = aiRecommendationService.generateItinerary(trip, null, "OPENAI");

        assertNotNull(response);
        assertTrue(response.summary().contains("OpenAI"));
    }

    @Test
    void generateItinerary_UnsupportedProvider_ThrowsException() {
        assertThrows(ResourceNotFoundException.class, () ->
                aiRecommendationService.generateItinerary(trip, null, "UNKNOWN_PROVIDER"));
    }

    @Test
    void optimizeBudget_Success() {
        AiBudgetOptimizationResponse response = aiRecommendationService.optimizeBudget(trip, null, "GEMINI");

        assertNotNull(response);
        assertFalse(response.isOverBudget());
        assertFalse(response.recommendations().isEmpty());
    }
}
