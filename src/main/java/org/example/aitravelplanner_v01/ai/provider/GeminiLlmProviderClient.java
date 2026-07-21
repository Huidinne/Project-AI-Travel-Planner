package org.example.aitravelplanner_v01.ai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Strategy implementation for real Google Gemini LLM Provider integration.
 * Connects to Google Gemini REST API (gemini-1.5-flash) to generate structured JSON travel itineraries.
 */
@Component("geminiLlmProviderClient")
@Slf4j
public class GeminiLlmProviderClient implements LlmProviderClient {

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String modelName;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public GeminiLlmProviderClient() {
        this(new ObjectMapper());
    }

    public GeminiLlmProviderClient(ObjectMapper objectMapper) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
    }

    @Override
    public String getProviderName() {
        return "GEMINI";
    }

    @Override
    public String generateResponse(String prompt) {
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                return callGoogleGeminiApi(prompt);
            } catch (Exception e) {
                log.error("Failed to invoke live Google Gemini API: {}. Falling back to structured demo itinerary payload.", e.getMessage(), e);
            }
        } else {
            log.info("No 'gemini.api-key' configured. Generating structured demo itinerary payload for presentation.");
        }

        return generateFallbackItineraryJson();
    }

    private String callGoogleGeminiApi(String prompt) throws Exception {
        String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/" + modelName + ":generateContent?key=" + apiKey;

        String systemPrompt = prompt + "\n\nCRITICAL INSTRUCTION: Return ONLY a valid, raw JSON object matching the requested schema. Do not include markdown formatting or extra text outside JSON.";

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", systemPrompt)))
                ),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "temperature", 0.7
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode candidatesNode = root.path("candidates");
            if (candidatesNode.isArray() && !candidatesNode.isEmpty()) {
                String text = candidatesNode.get(0).path("content").path("parts").get(0).path("text").asText();
                return cleanJsonText(text);
            }
        }

        throw new IllegalStateException("Google Gemini API response payload contained no text candidates");
    }

    private String cleanJsonText(String text) {
        if (text == null) return "{}";
        String cleaned = text.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }

    private String generateFallbackItineraryJson() {
        return """
                {
                  "tripTitle": "AI Planned Trip",
                  "summary": "Curated travel itinerary designed by AI Travel Planner featuring scenic sights, cultural heritage, and authentic dining experiences.",
                  "days": [
                    {
                      "dayIndex": 1,
                      "date": "2026-08-01",
                      "title": "Heritage & City Discovery",
                      "activities": [
                        {
                          "title": "Morning Landmark Exploration",
                          "startTime": "09:00",
                          "endTime": "11:30",
                          "estimatedCost": 25.00,
                          "notes": "Explore historic landmarks and architecture with guided audio tour."
                        },
                        {
                          "title": "Authentic Local Cuisine Tasting",
                          "startTime": "12:00",
                          "endTime": "14:00",
                          "estimatedCost": 30.00,
                          "notes": "Sample signature traditional dishes at renowned local establishment."
                        },
                        {
                          "title": "Afternoon Cultural District Stroll",
                          "startTime": "14:30",
                          "endTime": "17:00",
                          "estimatedCost": 15.00,
                          "notes": "Walk through vibrant artisan markets and craft galleries."
                        }
                      ]
                    },
                    {
                      "dayIndex": 2,
                      "date": "2026-08-02",
                      "title": "Nature & Panoramic Views",
                      "activities": [
                        {
                          "title": "Scenic Mountain & Nature Sanctuary Tour",
                          "startTime": "08:30",
                          "endTime": "12:00",
                          "estimatedCost": 40.00,
                          "notes": "Enjoy fresh air and breathtaking mountain vistas."
                        },
                        {
                          "title": "Sunset Cruise & Dinner",
                          "startTime": "18:00",
                          "endTime": "20:30",
                          "estimatedCost": 60.00,
                          "notes": "Relaxing evening boat cruise with sunset views and buffet dinner."
                        }
                      ]
                    }
                  ]
                }
                """;
    }
}
