package com.househunt.service.ai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.househunt.dto.ai.*;
import com.househunt.service.ai.gateway.AiGatewayException;
import com.househunt.service.ai.gateway.LlmProvider;
import com.househunt.service.ai.security.AesEncryptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class AnthropicProvider implements LlmProvider {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;
    private final AesEncryptionService encryptionService;
    private final String providerName = "Anthropic";
    private final String apiEndpoint;
    private final String apiKey;
    private final String modelIdentifier;
    private final Integer requestTimeoutSeconds;

    public AnthropicProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                             @org.springframework.beans.factory.annotation.Value("${ai.provider.anthropic.api-endpoint:https://api.anthropic.com/v1/messages}") String apiEndpoint,
                             @org.springframework.beans.factory.annotation.Value("${ai.provider.anthropic.api-key:}") String apiKey,
                             @org.springframework.beans.factory.annotation.Value("${ai.provider.anthropic.model:claude-3-5-sonnet-20241022}") String model,
                             @org.springframework.beans.factory.annotation.Value("${ai.provider.anthropic.timeout-seconds:60}") Integer timeout) {
        this.encryptionService = encryptionService;
        this.apiEndpoint = apiEndpoint;
        this.apiKey = apiKey;
        this.modelIdentifier = model;
        this.requestTimeoutSeconds = timeout != null ? timeout : 60;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(this.requestTimeoutSeconds))
                .setReadTimeout(Duration.ofSeconds(this.requestTimeoutSeconds)).build();
    }

    @Override
    public String getProviderName() {
        return providerName;
    }

    @Override
    public ProviderType getProviderType() {
        return ProviderType.ANTHROPIC;
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.STRUCTURED_JSON,
                Capability.TEMPERATURE, Capability.MAX_TOKENS, Capability.TOP_P,
                Capability.STOP_SEQUENCES, Capability.TOOL_CALLING, Capability.IMAGE_INPUTS
        );
    }

    @Override
    public CompletableFuture<LlmResponse> generate(LlmRequest request) {
        long start = System.currentTimeMillis();
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
            headers.set("x-api-key", apiKey);
            headers.set("anthropic-version", "2023-06-01");

            ObjectNode body = objectMapper.createObjectNode();
            body.put("model", modelIdentifier);
            body.put("max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : 1024);
            if (request.getTemperature() != null) body.put("temperature", request.getTemperature());
            if (request.getTopP() != null) body.put("top_p", request.getTopP());
            if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
                body.put("system", request.getSystemPrompt());
            }

            ArrayNode messages = objectMapper.createArrayNode();
            for (AiMessage msg : request.getMessages()) {
                ObjectNode m = objectMapper.createObjectNode();
                String role = "user".equals(msg.getRole().name()) ? "user" : "assistant";
                m.put("role", role);
                m.put("content", msg.getContent() != null ? msg.getContent() : "");
                messages.add(m);
            }
            if (request.getUserPrompt() != null && !request.getUserPrompt().isBlank() &&
                    (request.getMessages() == null || request.getMessages().isEmpty())) {
                ObjectNode m = objectMapper.createObjectNode();
                m.put("role", "user");
                m.put("content", request.getUserPrompt());
                messages.add(m);
            }
            body.set("messages", messages);

            if (request.getStopSequences() != null && !request.getStopSequences().isEmpty()) {
                ArrayNode stops = objectMapper.createArrayNode();
                for (String s : request.getStopSequences()) stops.add(s);
                body.set("stop_sequences", stops);
            }

            HttpEntity<ObjectNode> entity = new HttpEntity<>(body, headers);
            ResponseEntity<JsonNode> response;
            try {
                response = restTemplate.exchange(apiEndpoint, HttpMethod.POST, entity, JsonNode.class);
            } catch (HttpClientErrorException.TooManyRequests e) {
                throw new AiGatewayException("Rate limited by Anthropic", providerName, modelIdentifier, true, 429);
            } catch (HttpClientErrorException.Unauthorized e) {
                throw new AiGatewayException("Invalid or missing API key for Anthropic", providerName, modelIdentifier, false, 401);
            } catch (HttpClientErrorException e) {
                throw new AiGatewayException("Anthropic returned HTTP " + e.getStatusCode(), providerName, modelIdentifier,
                        isRetryable(e.getStatusCode().value()), e.getStatusCode().value());
            } catch (ResourceAccessException e) {
                throw new AiGatewayException("Anthropic connection timed out: " + e.getMessage(), providerName, modelIdentifier, true, null);
            }

            JsonNode bodyNode = response.getBody();
            var b = LlmResponse.builder().requestId(requestId).provider(providerName).model(modelIdentifier);
            String content = null;
            if (bodyNode != null && bodyNode.has("content") && bodyNode.get("content").isArray()
                    && bodyNode.get("content").size() > 0) {
                JsonNode first = bodyNode.get("content").get(0);
                content = first.has("text") ? first.get("text").asText() : null;
            }
            if (bodyNode != null && bodyNode.has("stop_reason")) b.finishReason(bodyNode.get("stop_reason").asText());
            b.content(content != null ? content : "");

            if (bodyNode != null && bodyNode.has("usage")) {
                JsonNode usage = bodyNode.get("usage");
                b.inputTokens(usage.has("input_tokens") ? usage.get("input_tokens").asInt() : null);
                b.outputTokens(usage.has("output_tokens") ? usage.get("output_tokens").asInt() : null);
            }

            long duration = System.currentTimeMillis() - start;
            b.durationMs(duration).success(true);
            return CompletableFuture.completedFuture(b.build());
        } catch (AiGatewayException e) {
            return CompletableFuture.failedFuture(e);
        } catch (Exception e) {
            log.error("Unexpected error calling Anthropic", e);
            return CompletableFuture.failedFuture(new AiGatewayException("Unexpected error calling Anthropic: " + e.getMessage(),
                    providerName, modelIdentifier, true, null));
        }
    }

    @Override
    public CompletableFuture<HealthResult> healthCheck() {
        long start = System.currentTimeMillis();
        try {
            LlmRequest test = LlmRequest.builder()
                    .requestId("health-" + UUID.randomUUID())
                    .userPrompt("Reply with exactly: OK")
                    .maxTokens(10)
                    .temperature(0.0).build();
            LlmResponse resp = generate(test).get(requestTimeoutSeconds, TimeUnit.SECONDS);
            long latency = System.currentTimeMillis() - start;
            return CompletableFuture.completedFuture(HealthResult.builder().provider(providerName).model(modelIdentifier)
                    .reachable(Boolean.TRUE.equals(resp.getSuccess()))
                    .status(Boolean.TRUE.equals(resp.getSuccess()) ? "HEALTHY" : "DEGRADED")
                    .latencyMs(latency).errorMessage(resp.getError()).rateLimited(false).build());
        } catch (Exception e) {
            return CompletableFuture.completedFuture(HealthResult.builder().provider(providerName).model(modelIdentifier)
                    .reachable(false).status("UNAVAILABLE").latencyMs(System.currentTimeMillis() - start)
                    .errorMessage(e.getMessage())
                    .rateLimited(e instanceof AiGatewayException && ((AiGatewayException) e).getStatusCode() == 429).build());
        }
    }

    @Override
    public void close() {}

    private boolean isRetryable(int code) {
        return code == 408 || code == 429 || code == 500 || code == 502 || code == 503 || code == 504;
    }
}
