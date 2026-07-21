package org.example.aitravelplanner_v01.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.aitravelplanner_v01.ai.provider.GeminiLlmProviderClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeminiLlmProviderClientTest {

    private GeminiLlmProviderClient geminiClient;

    @BeforeEach
    void setUp() {
        geminiClient = new GeminiLlmProviderClient(new ObjectMapper());
    }

    @Test
    @DisplayName("getProviderName should return GEMINI")
    void getProviderName_ShouldReturnGemini() {
        assertEquals("GEMINI", geminiClient.getProviderName());
    }

    @Test
    @DisplayName("generateResponse should return structured itinerary JSON string when API key is empty")
    void generateResponse_ShouldReturnValidJson() {
        String response = geminiClient.generateResponse("Plan a 2-day trip to Da Nang");

        assertNotNull(response);
        assertTrue(response.contains("tripTitle"));
        assertTrue(response.contains("days"));
    }
}
