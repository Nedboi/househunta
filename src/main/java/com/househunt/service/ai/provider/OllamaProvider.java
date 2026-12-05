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
public class OllamaProvider implements LlmProvider {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;
    private final AesEncryptionService encryptionService;
    private final String providerName = "Ollama";
    private final String baseUrl;
    private final String modelIdentifier;
    private final Integer requestTimeoutSeconds;

    public OllamaProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.ollama.base-url:http://localhost:11434}") String baseUrl,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.ollama.model:llama3.1:8b}") String model,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.ollama.timeout-seconds:120}") Integer timeout) {
        this.encryptionService = encryptionService;
        String resolvedBaseUrl = baseUrl != null ? baseUrl : "http://localhost:11434";
        if (resolvedBaseUrl.endsWith("/")) resolvedBaseUrl = resolvedBaseUrl.substring(0, resolvedBaseUrl.length() - 1);
        this.baseUrl = resolvedBaseUrl;
        this.modelIdentifier = model;
        this.requestTimeoutSeconds = timeout != null ? timeout : 120;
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
        return ProviderType.OLLAMA;
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.TEMPERATURE,
                Capability.MAX_TOKENS, Capability.TOP_P, Capability.STOP_SEQUENCES,
                Capability.IMAGE_INPUTS, Capability.TOOL_CALLING
        );
    }

    @Override
    public CompletableFuture<LlmResponse> generate(LlmRequest request) {
        long start = System.currentTimeMillis();
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        try {
            String url = baseUrl + "/api/chat";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ObjectNode body = objectMapper.createObjectNode();
            body.put("model", modelIdentifier);
            body.put("stream", false);

            ArrayNode messages = objectMapper.createArrayNode();
            if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
                ObjectNode sys = objectMapper.createObjectNode();
                sys.put("role", "system");
                sys.put("content", request.getSystemPrompt());
                messages.add(sys);
            }
            for (AiMessage msg : request.getMessages()) {
                ObjectNode m = objectMapper.createObjectNode();
                m.put("role", msg.getRole().name());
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

            ObjectNode opts = objectMapper.createObjectNode();
            if (request.getTemperature() != null) opts.put("temperature", request.getTemperature());
            if (request.getMaxTokens() != null) opts.put("num_predict", request.getMaxTokens());
            if (request.getTopP() != null) opts.put("top_p", request.getTopP());
            if (request.getStopSequences() != null && !request.getStopSequences().isEmpty()) {
                ArrayNode stops = objectMapper.createArrayNode();
                for (String s : request.getStopSequences()) stops.add(s);
                opts.set("stop", stops);
            }
            body.set("options", opts);

            HttpEntity<ObjectNode> entity = new HttpEntity<>(body, headers);
            ResponseEntity<JsonNode> response;
            try {
                response = restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class);
            } catch (HttpClientErrorException e) {
                throw new AiGatewayException("Ollama returned HTTP " + e.getStatusCode(), providerName, modelIdentifier,
                        isRetryable(e.getStatusCode().value()), e.getStatusCode().value());
            } catch (ResourceAccessException e) {
                throw new AiGatewayException("Ollama connection timed out or unreachable: " + e.getMessage(),
                        providerName, modelIdentifier, true, null);
            }

            JsonNode bodyNode = response.getBody();
            var b = LlmResponse.builder().requestId(requestId).provider(providerName).model(modelIdentifier);
            String content = null;
            if (bodyNode != null) {
                content = bodyNode.has("message") && bodyNode.get("message").has("content")
                        ? bodyNode.get("message").get("content").asText() : null;
                if (bodyNode.has("done_reason")) b.finishReason(bodyNode.get("done_reason").asText());
            }
            b.content(content != null ? content : "");

            if (bodyNode != null && bodyNode.has("eval_count")) b.outputTokens(bodyNode.get("eval_count").asInt());
            if (bodyNode != null && bodyNode.has("prompt_eval_count")) b.inputTokens(bodyNode.get("prompt_eval_count").asInt());

            long duration = System.currentTimeMillis() - start;
            b.durationMs(duration).success(true);
            return CompletableFuture.completedFuture(b.build());
        } catch (AiGatewayException e) {
            return CompletableFuture.failedFuture(e);
        } catch (Exception e) {
            log.error("Unexpected error calling Ollama", e);
            return CompletableFuture.failedFuture(new AiGatewayException("Unexpected error calling Ollama: " + e.getMessage(),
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
                    .errorMessage(e.getMessage()).rateLimited(false).build());
        }
    }

    @Override
    public void close() {}

    private boolean isRetryable(int code) {
        return code == 408 || code == 429 || code == 500 || code == 502 || code == 503 || code == 504;
    }
}
