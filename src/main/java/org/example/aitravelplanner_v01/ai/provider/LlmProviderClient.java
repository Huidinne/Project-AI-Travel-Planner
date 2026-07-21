package org.example.aitravelplanner_v01.ai.provider;

/**
 * Strategy interface for LLM provider implementations (Gemini, OpenAI, Claude).
 */
public interface LlmProviderClient {

    /**
     * Unique strategy identifier key (e.g. "GEMINI", "OPENAI", "CLAUDE").
     *
     * @return provider key
     */
    String getProviderName();

    /**
     * Executes prompt invocation against LLM provider abstraction.
     *
     * @param prompt provider-independent prompt payload
     * @return LLM raw response text/JSON string
     */
    String generateResponse(String prompt);
}
