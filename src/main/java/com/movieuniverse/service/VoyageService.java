package com.movieuniverse.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@SuppressWarnings("unchecked")
public class VoyageService {

    @Value("${voyage.api.key:}")
    private String apiKey;

    private static final String VOYAGE_API_URL = "https://api.voyageai.com/v1/embeddings";
    private final RestTemplate restTemplate = new RestTemplate();

    public List<Double> getEmbedding(String text) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("Voyage AI API Key is not configured.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> request = new HashMap<>();
        request.put("input", text);
        request.put("model", "voyage-3-large");
        request.put("input_type", "query");
        request.put("output_dimension", 1152); // Match existing database embeddings

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            Map<String, Object> response = restTemplate.postForObject(VOYAGE_API_URL, entity, Map.class);
            if (response != null && response.containsKey("data")) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");
                if (!data.isEmpty()) {
                    return (List<Double>) data.get(0).get("embedding");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error calling Voyage AI API: " + e.getMessage());
        }

        return null;
    }
}
