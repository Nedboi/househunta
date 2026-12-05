package com.househunt.service.hh;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.ai.LlmRequest;
import com.househunt.model.entity.hh.AiPrompt;
import com.househunt.model.entity.ai.AiPromptVersion;
import com.househunt.repository.hh.AiPromptRepository;
import com.househunt.repository.hh.AiSettingRepository;
import com.househunt.service.ai.gateway.LlmGateway;
import com.househunt.service.ai.gateway.PromptManager;
import com.househunt.service.ai.gateway.ModelRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiClientService {

    private final AiPromptRepository aiPromptRepository;
    private final AiSettingRepository aiSettingRepository;
    private final ObjectMapper objectMapper;
    private final LlmGateway llmGateway;
    private final PromptManager promptManager;
    private final ModelRegistry modelRegistry;

    public String renderPrompt(String workerName, Map<String, String> variables) {
        AiPrompt prompt = aiPromptRepository.findByWorkerNameAndIsActiveTrueOrderByCreatedAtDesc(workerName)
                .orElseThrow(() -> new IllegalStateException("No active prompt found for worker: " + workerName));
        String template = prompt.getUserPromptTemplate();
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            template = template.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return template;
    }

    public JsonNode callAiProvider(String workerName, Map<String, String> variables, String outputSchema) {
        AiPrompt prompt = aiPromptRepository.findByWorkerNameAndIsActiveTrueOrderByCreatedAtDesc(workerName)
                .orElseThrow(() -> new IllegalStateException("No active prompt found for worker: " + workerName));

        String renderedUserPrompt = prompt.getUserPromptTemplate();
        String renderedSystemPrompt = prompt.getSystemPrompt();
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            renderedUserPrompt = renderedUserPrompt.replace("{{" + entry.getKey() + "}}", entry.getValue());
            renderedSystemPrompt = renderedSystemPrompt.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }

        try {
            String modelName = aiSettingRepository.getSettingValue("openai_model", "gpt-4o-mini");
            Integer maxTokens = Integer.valueOf(
                    aiSettingRepository.getSettingValue("openai_max_tokens", "4000"));
            Double temperature = Double.valueOf(
                    aiSettingRepository.getSettingValue("openai_temperature", "0.3"));

            LlmRequest request = LlmRequest.builder()
                    .systemPrompt(renderedSystemPrompt)
                    .userPrompt(renderedUserPrompt)
                    .jsonSchema(outputSchema)
                    .temperature(temperature)
                    .maxTokens(maxTokens)
                    .responseFormat("json")
                    .build();

            com.househunt.dto.ai.LlmResponse response = llmGateway.generate(request, workerName, null);
            return objectMapper.readTree(response.getContent() != null ? response.getContent() : "{}");
        } catch (Exception e) {
            log.error("AI provider call failed for worker {}: {}", workerName, e.getMessage(), e);
            throw new RuntimeException("AI provider call failed", e);
        }
    }

    public <T> T callAiProviderForStructuredOutput(String workerName, Map<String, String> variables,
                                                   Class<T> resultType) {
        Optional<AiPromptVersion> active = promptManager.getActivePrompt(workerName);
        String renderedSystemPrompt = "";
        String renderedUserPrompt = "";
        String jsonSchema = null;

        if (active.isPresent()) {
            AiPromptVersion pv = active.get();
            renderedSystemPrompt = pv.getSystemPrompt();
            renderedUserPrompt = pv.getUserPromptTemplate();
            jsonSchema = pv.getOutputSchemaJson();
            if (variables != null) {
                for (Map.Entry<String, String> entry : variables.entrySet()) {
                    renderedUserPrompt = renderedUserPrompt.replace("{{" + entry.getKey() + "}}", entry.getValue());
                    renderedSystemPrompt = renderedSystemPrompt.replace("{{" + entry.getKey() + "}}", entry.getValue());
                }
            }
        } else {
            AiPrompt prompt = aiPromptRepository.findByWorkerNameAndIsActiveTrueOrderByCreatedAtDesc(workerName)
                    .orElseThrow(() -> new IllegalStateException("No active prompt found for worker: " + workerName));
            renderedSystemPrompt = prompt.getSystemPrompt();
            renderedUserPrompt = prompt.getUserPromptTemplate();
            jsonSchema = prompt.getOutputSchemaJson();
            if (variables != null) {
                for (Map.Entry<String, String> entry : variables.entrySet()) {
                    renderedUserPrompt = renderedUserPrompt.replace("{{" + entry.getKey() + "}}", entry.getValue());
                    renderedSystemPrompt = renderedSystemPrompt.replace("{{" + entry.getKey() + "}}", entry.getValue());
                }
            }
        }

        try {
            Integer maxTokens = Integer.valueOf(
                    aiSettingRepository.getSettingValue("openai_max_tokens", "4000"));
            Double temperature = Double.valueOf(
                    aiSettingRepository.getSettingValue("openai_temperature", "0.3"));

            LlmRequest request = LlmRequest.builder()
                    .systemPrompt(renderedSystemPrompt)
                    .userPrompt(renderedUserPrompt)
                    .jsonSchema(jsonSchema)
                    .temperature(temperature)
                    .maxTokens(maxTokens)
                    .responseFormat("json")
                    .build();

            com.househunt.dto.ai.LlmResponse response = llmGateway.generateWithPrompt(
                    workerName, workerName, variables, request);

            String content = response.getContent() != null ? response.getContent() : "";
            content = stripJsonCodeBlock(content);
            try {
                return objectMapper.readValue(content, resultType);
            } catch (Exception e) {
                log.error("Failed to parse AI response as {}: {}", resultType.getSimpleName(), e.getMessage());
                throw new RuntimeException("Failed to parse AI response", e);
            }
        } catch (Exception e) {
            log.error("AI structured output failed for worker {}: {}", workerName, e.getMessage(), e);
            throw new RuntimeException("AI provider call failed", e);
        }
    }

    private String stripJsonCodeBlock(String content) {
        if (content == null) return "";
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
}
