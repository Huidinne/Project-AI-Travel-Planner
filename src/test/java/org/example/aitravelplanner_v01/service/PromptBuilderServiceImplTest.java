package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.entity.Budget;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.service.impl.PromptBuilderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PromptBuilderServiceImplTest {

    private PromptBuilderServiceImpl promptBuilderService;
    private Trip trip;
    private TravelerPreferencesRequest preferences;

    @BeforeEach
    void setUp() {
        promptBuilderService = new PromptBuilderServiceImpl();

        trip = Trip.builder()
                .id(1L)
                .title("Vietnam Highlights")
                .description("Exploring Hanoi, Da Nang, and Ho Chi Minh City")
                .startDate(LocalDate.of(2026, 8, 1))
                .endDate(LocalDate.of(2026, 8, 5))
                .build();

        Budget budget = Budget.builder()
                .trip(trip)
                .totalBudget(new BigDecimal("500.00"))
                .estimatedCost(new BigDecimal("450.00"))
                .currency("USD")
                .build();
        trip.setBudget(budget);

        preferences = new TravelerPreferencesRequest(
                "MODERATE",
                List.of("culture", "food", "beaches"),
                "BOUTIQUE",
                "NONE",
                "PUBLIC_TRANSPORT"
        );
    }

    @Test
    void buildItineraryGenerationPrompt_Success() {
        String prompt = promptBuilderService.buildItineraryGenerationPrompt(trip, preferences);

        assertNotNull(prompt);
        assertTrue(prompt.contains("Vietnam Highlights"));
        assertTrue(prompt.contains("5 Days"));
        assertTrue(prompt.contains("500.00 USD"));
        assertTrue(prompt.contains("MODERATE"));
        assertTrue(prompt.contains("culture, food, beaches"));
    }

    @Test
    void buildBudgetOptimizationPrompt_Success() {
        String prompt = promptBuilderService.buildBudgetOptimizationPrompt(trip, preferences);

        assertNotNull(prompt);
        assertTrue(prompt.contains("Vietnam Highlights"));
        assertTrue(prompt.contains("500.00 USD"));
        assertTrue(prompt.contains("450.00 USD"));
    }

    @Test
    void buildRouteOptimizationPrompt_Success() {
        String prompt = promptBuilderService.buildRouteOptimizationPrompt(trip);

        assertNotNull(prompt);
        assertTrue(prompt.contains("Route Optimizer"));
    }
}
