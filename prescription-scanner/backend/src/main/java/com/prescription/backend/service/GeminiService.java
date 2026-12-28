package com.prescription.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final String URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    private static final String PROMPT = """
        Read this prescription image. Return only one JSON object with the keys
        patient_name, medication, dosage, frequency. Each value is a string or null.
        If there are several medicines, separate them with "; " in the same order in
        medication, dosage and frequency, writing "not stated" for any gap.
        Never guess. If something is unreadable or missing, use null or "not stated".
        """;

    private final RestTemplate rest;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${gemini.api-key}")
    private String apiKey;

    public GeminiService(RestTemplate rest) {
        this.rest = rest;
    }

    public String readPrescription(byte[] image, String mimeType) throws Exception {
        Map<String, Object> imagePart = Map.of("inline_data", Map.of(
            "mime_type", mimeType,
            "data", Base64.getEncoder().encodeToString(image)));

        Map<String, Object> body = Map.of(
            "contents", List.of(Map.of("parts", List.of(Map.of("text", PROMPT), imagePart))),
            "generationConfig", Map.of("responseMimeType", "application/json"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", apiKey);

        String response = rest.postForObject(URL, new HttpEntity<>(body, headers), String.class);
        String text = mapper.readTree(response)
            .path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();

        JsonNode result = mapper.readTree(text);
        if (!result.isObject()) throw new IllegalStateException("Unexpected reply from Gemini");
        return result.toString();
    }
}