package com.househunt.service.ai.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.ai.LlmResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Slf4j
@Service
public class AiResponseValidator {

    private static final Pattern SQL_PATTERN = Pattern.compile("(?i)\\b(SELECT|INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|TRUNCATE|EXEC|EXECUTE)\\b");
    private static final Pattern SCRIPT_PATTERN = Pattern.compile("(?i)<script|javascript:|on\\w+\\s*=");

    private final ObjectMapper objectMapper = new ObjectMapper();

    public LlmResponse validate(LlmResponse response, String expectedFormat) {
        if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
            return response;
        }
        String content = response.getContent();
        if (content == null) return response;

        if ("json".equalsIgnoreCase(expectedFormat) || "structured".equalsIgnoreCase(expectedFormat)) {
            String cleaned = stripJsonCodeBlock(content);
            try {
                objectMapper.readTree(cleaned);
                response.setContent(cleaned);
            } catch (Exception e) {
                log.warn("AI response failed JSON validation: {}", e.getMessage());
                response.setSuccess(false);
                response.setError("Model returned invalid JSON: " + e.getMessage());
            }
        }

        if (containsDangerousContent(content)) {
            log.warn("AI response contains potentially dangerous content, blocking");
            response.setSuccess(false);
            response.setError("Model response blocked: content failed safety validation");
            response.setContent(null);
        }

        return response;
    }

    private boolean containsDangerousContent(String content) {
        return SQL_PATTERN.matcher(content).find() || SCRIPT_PATTERN.matcher(content).find();
    }

    private String stripJsonCodeBlock(String content) {
        if (content.startsWith("```json")) {
            content = content.substring(7);
            int endIdx = content.lastIndexOf("```");
            if (endIdx > 0) content = content.substring(0, endIdx);
        } else if (content.startsWith("```")) {
            content = content.substring(3);
            int endIdx = content.lastIndexOf("```");
            if (endIdx > 0) content = content.substring(0, endIdx);
        }
        return content.trim();
    }

    public JsonNode parseJson(String content) throws Exception {
        return objectMapper.readTree(stripJsonCodeBlock(content));
    }
}
