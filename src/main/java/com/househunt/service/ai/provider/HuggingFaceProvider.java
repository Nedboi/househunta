package com.househunt.service.ai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
public class HuggingFaceProvider implements LlmProvider {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;
    private final AesEncryptionService encryptionService;
    private final String providerName = "Hugging Face";
    private final String apiEndpoint;
    private final String apiKey;
    private final String modelIdentifier;
    private final Integer requestTimeoutSeconds;

    public HuggingFaceProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                               @org.springframework.beans.factory.annotation.Value("${ai.provider.huggingface.api-endpoint:}") String apiEndpoint,
                               @org.springframework.beans.factory.annotation.Value("${ai.provider.huggingface.api-key:}") String apiKey,
                               @org.springframework.beans.factory.annotation.Value("${ai.provider.huggingface.model:}") String model,
                               @org.springframework.beans.factory.annotation.Value("${ai.provider.huggingface.timeout-seconds:120}") Integer timeout) {
        this.encryptionService = encryptionService;
        this.apiEndpoint = apiEndpoint;
        this.apiKey = apiKey;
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
        return ProviderType.HUGGING_FACE;
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return EnumSet.of(
                Capability.TEXT_GENERATION, Capability.TEMPERATURE,
                Capability.MAX_TOKENS, Capability.TOP_P, Capability.STOP_SEQUENCES
        );
    }

    @Override
    public CompletableFuture<LlmResponse> generate(LlmRequest request) {
        long start = System.currentTimeMillis();
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        try {
            String url = (apiEndpoint != null && !apiEndpoint.isBlank()) ? apiEndpoint :
                    "https://api-inference.huggingface.co/models/" + modelIdentifier;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (apiKey != null && !apiKey.isBlank()) headers.setBearerAuth(apiKey);

            ObjectNode body = objectMapper.createObjectNode();
            StringBuilder inputs = new StringBuilder();
            if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
                inputs.append(request.getSystemPrompt()).append("\n");
            }
            if (request.getUserPrompt() != null && !request.getUserPrompt().isBlank()) {
                inputs.append(request.getUserPrompt());
            }
            for (AiMessage msg : request.getMessages()) {
                inputs.append(msg.getRole().name()).append(": ").append(msg.getContent() != null ? msg.getContent() : "").append("\n");
            }
            body.put("inputs", inputs.toString());

            ObjectNode params = objectMapper.createObjectNode();
            if (request.getTemperature() != null) params.put("temperature", request.getTemperature());
            if (request.getMaxTokens() != null) params.put("max_new_tokens", request.getMaxTokens());
            if (request.getTopP() != null) params.put("top_p", request.getTopP());
            if (request.getStopSequences() != null && !request.getStopSequences().isEmpty()) {
                params.put("stop", String.join("|", request.getStopSequences()));
            }
            body.set("parameters", params);

            HttpEntity<ObjectNode> entity = new HttpEntity<>(body, headers);
            ResponseEntity<JsonNode> response;
            try {
                response = restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class);
            } catch (HttpClientErrorException.TooManyRequests e) {
                throw new AiGatewayException("Rate limited by Hugging Face", providerName, modelIdentifier, true, 429);
            } catch (HttpClientErrorException.Unauthorized e) {
                throw new AiGatewayException("Invalid or missing API key for Hugging Face", providerName, modelIdentifier, false, 401);
            } catch (HttpClientErrorException e) {
                throw new AiGatewayException("Hugging Face returned HTTP " + e.getStatusCode(), providerName, modelIdentifier,
                        isRetryable(e.getStatusCode().value()), e.getStatusCode().value());
            } catch (ResourceAccessException e) {
                throw new AiGatewayException("Hugging Face connection timed out: " + e.getMessage(), providerName, modelIdentifier, true, null);
            }

            JsonNode bodyNode = response.getBody();
            var b = LlmResponse.builder().requestId(requestId).provider(providerName).model(modelIdentifier);
            String content = null;
            if (bodyNode != null && bodyNode.isArray() && bodyNode.size() > 0) {
                JsonNode first = bodyNode.get(0);
                content = first.has("generated_text") ? first.get("generated_text").asText() : null;
            }
            if (bodyNode != null && bodyNode.has("generated_text")) {
                content = bodyNode.get("generated_text").asText();
            }
            b.content(content != null ? content : "");

            long duration = System.currentTimeMillis() - start;
            b.durationMs(duration).success(true);
            return CompletableFuture.completedFuture(b.build());
        } catch (AiGatewayException e) {
            return CompletableFuture.failedFuture(e);
        } catch (Exception e) {
            log.error("Unexpected error calling Hugging Face", e);
            return CompletableFuture.failedFuture(new AiGatewayException("Unexpected error calling Hugging Face: " + e.getMessage(),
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
