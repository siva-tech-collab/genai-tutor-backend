package com.genai.tutor.service;

import com.genai.tutor.model.CodeFeedbackResponse;
import com.genai.tutor.model.CodeFeedbackResponse.CodeAnalysis;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";

    public CodeFeedbackResponse getCodeFeedback(String code, String language) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Request body for Gemini
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("contents", List.of(
                    Map.of("parts", List.of(
                            Map.of("text", "You are a " + language + " code reviewer. "
                                    + "Analyze the code and return feedback in this strict JSON format:\n"
                                    + "{\n"
                                    + "  \"message\": \"summary\",\n"
                                    + "  \"suggestions\": [\"...\"],\n"
                                    + "  \"score\": number(0-100),\n"
                                    + "  \"codeAnalysis\": {\n"
                                    + "    \"complexity\": \"Low|Medium|High\",\n"
                                    + "    \"readability\": number(0-100),\n"
                                    + "    \"performance\": number(0-100),\n"
                                    + "    \"bestPractices\": [\"...\"]\n"
                                    + "  }\n"
                                    + "}\n\n"
                                    + "Now review this " + language + " code:\n" + code)
                    ))
            ));

            // Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String urlWithKey = GEMINI_URL + "?key=" + geminiApiKey;
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // API call
            ResponseEntity<Map> response = restTemplate.exchange(
                    urlWithKey, HttpMethod.POST, entity, Map.class);

            // Extract text from Gemini response
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            String text = parts.get(0).get("text").toString();

            // 🧠 Try parsing Gemini’s JSON-style output into your object
            CodeFeedbackResponse feedback = parseGeminiResponse(text);

            // If parsing fails, return fallback message
            if (feedback == null) {
                feedback = new CodeFeedbackResponse("Gemini feedback:\n" + text, false);
            }

            return feedback;

        } catch (Exception e) {
            return new CodeFeedbackResponse("Error getting Gemini feedback: " + e.getMessage(), true);
        }
    }

    // 🧩 Basic parser for Gemini's JSON-like output
    private CodeFeedbackResponse parseGeminiResponse(String jsonText) {
        try {
            // Use Jackson if available (Spring Boot includes it by default)
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(jsonText, CodeFeedbackResponse.class);
        } catch (Exception e) {
            // If not valid JSON, just return null
            return null;
        }
    }
}
