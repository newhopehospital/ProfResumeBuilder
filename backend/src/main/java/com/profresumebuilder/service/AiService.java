package com.profresumebuilder.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class AiService {

    @Value("${cohere.api.key:${COHERE_API_KEY:}}")
    private String cohereApiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    private String callCohereGenerate(String prompt, int maxTokens) {
        try {
            Map<String, Object> body = Map.of(
                    "model", "xlarge",
                    "prompt", prompt,
                    "max_tokens", maxTokens,
                    "temperature", 0.7
            );

            String req = mapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.cohere.com/v1/generate"))
                    .header("Authorization", "Bearer " + cohereApiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(req, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> resp = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            Map<?, ?> respMap = mapper.readValue(resp.body(), Map.class);
            Object generations = respMap.get("generations");
            if (generations instanceof java.util.List list && !list.isEmpty()) {
                Object first = list.get(0);
                if (first instanceof Map m && m.get("text") != null) {
                    return m.get("text").toString().trim();
                }
            }
        } catch (Exception e) {
            // swallow and return empty on errors
        }
        return "";
    }

    public String improveBullet(String bullet) {
        String prompt = "Rewrite this resume bullet into a concise, achievement-focused bullet with metrics when possible:\n\n" + bullet + "\n\nImproved bullet:";
        return callCohereGenerate(prompt, 80);
    }

    public String generateSummary(String resumeText) {
        String prompt = "Write a 2-3 sentence professional summary for the following resume content:\n\n" + resumeText + "\n\nSummary:";
        return callCohereGenerate(prompt, 120);
    }

    public String extractKeywords(String resumeText) {
        String prompt = "Extract the top 10 keywords relevant for ATS from the following resume text. Return as comma-separated keywords only:\n\n" + resumeText + "\n\nKeywords:";
        return callCohereGenerate(prompt, 60);
    }

    public String chat(String message) {
        String prompt = "You are a resume-writing assistant. Help the user improve a resume section. Be concise, practical, and action-oriented.\n\nUser request:\n" + message + "\n\nHelpful response:";
        return callCohereGenerate(prompt, 140);
    }
}
