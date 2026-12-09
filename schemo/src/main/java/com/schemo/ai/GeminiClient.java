package com.schemo.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Thin transport layer to the Google Gemini generateContent API.
 * Holds no business logic; returns raw text or throws.
 * The API key comes from the GEMINI_API_KEY environment variable only.
 */
@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);
    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent";

    private final RestClient restClient;
    private final String model;
    private final String apiKey;

    public GeminiClient(@Value("${schemo.gemini.api-key:}") String apiKey,
                       @Value("${schemo.gemini.model:gemini-1.5-flash}") String model,
                       @Value("${schemo.gemini.timeout-seconds:30}") int timeoutSeconds) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
        if (this.apiKey.isEmpty()) {
            log.warn("GEMINI_API_KEY is not set — AI assistant will run in fallback mode.");
        }
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    /**
     * @param systemInstruction how the model must behave
     * @param userQuestion      the citizen's question, already including scheme context
     * @return the model's answer text
     * @throws GeminiUnavailableException on any transport/API failure
     */
    public String generate(String systemInstruction, String userQuestion) {
        if (!isConfigured()) {
            throw new GeminiUnavailableException("Gemini API key is not configured.");
        }
        try {
            Map<String, Object> body = Map.of(
                    "system_instruction", Map.of("parts", List.of(Map.of("text", systemInstruction))),
                    "contents", List.of(Map.of("role", "user",
                            "parts", List.of(Map.of("text", userQuestion)))),
                    "generationConfig", Map.of(
                            "temperature", 0.3,
                            "maxOutputTokens", 800));

            Map<?, ?> response = restClient.post()
                    .uri(ENDPOINT + "?key={key}", this.model, apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            return extractText(response);
        } catch (RestClientException e) {
            log.warn("Gemini call failed: {}", e.getMessage());
            throw new GeminiUnavailableException("The AI service could not be reached. Please try again shortly.");
        }
    }

    @SuppressWarnings("unchecked")
    private String extractText(Map<?, ?> response) {
        try {
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            StringBuilder sb = new StringBuilder();
            for (Map<String, Object> part : parts) {
                if (part.get("text") != null) sb.append(part.get("text"));
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("Unexpected Gemini response shape: {}", response);
            throw new GeminiUnavailableException("The AI service returned an unreadable response.");
        }
    }

    /** Raised whenever Gemini cannot answer; callers must provide a fallback. */
    public static class GeminiUnavailableException extends RuntimeException {
        public GeminiUnavailableException(String message) { super(message); }
    }
}
