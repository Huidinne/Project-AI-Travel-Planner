package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.aitravelplanner_v01.ai.provider.LlmProviderClient;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.dto.response.ai.AiItineraryRecommendationResponse;
import org.example.aitravelplanner_v01.entity.Budget;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.service.AIRecommendationService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for general AI Chat Assistant and dynamic transient itinerary generation.
 */
@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI Chat Assistant Module", description = "Endpoints for interacting with the AI Travel Assistant and itinerary drafts")
@Slf4j
public class AiChatController {

    private final LlmProviderClient geminiLlmProviderClient;
    private final AIRecommendationService aiRecommendationService;

    public AiChatController(
            @Qualifier("geminiLlmProviderClient") LlmProviderClient geminiLlmProviderClient,
            AIRecommendationService aiRecommendationService
    ) {
        this.geminiLlmProviderClient = geminiLlmProviderClient;
        this.aiRecommendationService = aiRecommendationService;
    }

    @PostMapping("/chat")
    @Operation(summary = "Chat with AI Assistant", description = "Sends a message to the Google Gemini AI assistant and returns the generated travel tips response")
    public ApiResponse<Map<String, String>> chatWithAi(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        if (userMessage == null || userMessage.isBlank()) {
            return ApiResponse.error(400, "Message is required", "/api/v1/ai/chat");
        }

        log.info("Received user message for AI assistant chat: {}", userMessage);

        String systemPrompt = "You are an expert AI Travel Assistant. Answer the following user question in friendly, helpful Vietnamese. "
                + "Provide tips, attractions, signature foods, or travel advice. Keep your response brief and structured with simple bullet points if helpful. "
                + "Do NOT output JSON or Markdown code blocks containing JSON, output readable Vietnamese text.\n\nUser Question: " + userMessage;
        
        try {
            String reply = geminiLlmProviderClient.generateResponse(systemPrompt);
            return ApiResponse.success(Map.of("reply", reply), "Reply generated successfully", "/api/v1/ai/chat");
        } catch (Exception e) {
            log.error("Failed to generate chat response: {}", e.getMessage(), e);
            return ApiResponse.error(500, "Failed to generate response from AI: " + e.getMessage(), "/api/v1/ai/chat");
        }
    }

    @PostMapping("/generate-itinerary")
    @Operation(summary = "Generate dynamic AI itinerary draft", description = "Generates a complete travel itinerary draft via Gemini AI without persisting it in the database")
    public ApiResponse<AiItineraryRecommendationResponse> generateItineraryDraft(@RequestBody AiItineraryRequest request) {
        log.info("Generating transient AI itinerary for destination: {}, days: {}", request.destination(), request.days());

        LocalDate start = request.startDate() != null ? request.startDate() : LocalDate.now();
        LocalDate end = start.plusDays(Math.max(1, request.days()) - 1);

        BigDecimal budgetAmount = request.budget() != null ? request.budget() : new BigDecimal("5000000");

        // Build a mock Trip object in memory so the prompt builder can format it properly
        Trip mockTrip = Trip.builder()
                .title("Chuyến đi " + request.destination())
                .startDate(start)
                .endDate(end)
                .budget(Budget.builder()
                        .totalBudget(budgetAmount)
                        .estimatedCost(BigDecimal.ZERO)
                        .actualCost(BigDecimal.ZERO)
                        .currency("VND")
                        .build())
                .description("Lịch trình du lịch tự động tại " + request.destination())
                .build();

        TravelerPreferencesRequest preferences = new TravelerPreferencesRequest(
                null,
                request.preferences(),
                null,
                null,
                null
        );

        try {
            AiItineraryRecommendationResponse response = aiRecommendationService.generateItinerary(mockTrip, preferences, "GEMINI");
            return ApiResponse.success(response, "Draft itinerary generated successfully", "/api/v1/ai/generate-itinerary");
        } catch (Exception e) {
            log.error("Transient itinerary generation failed: {}", e.getMessage(), e);
            return ApiResponse.error(500, "Failed to generate AI itinerary: " + e.getMessage(), "/api/v1/ai/generate-itinerary");
        }
    }

    public record AiItineraryRequest(
            String destination,
            LocalDate startDate,
            int days,
            BigDecimal budget,
            List<String> preferences
    ) {}
}
