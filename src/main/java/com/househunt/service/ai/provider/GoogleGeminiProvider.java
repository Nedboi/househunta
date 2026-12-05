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
public class GoogleGeminiProvider implements LlmProvider {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;
    private final AesEncryptionService encryptionService;
    private final String providerName = "Google Gemini";
    private final String apiEndpoint;
    private final String apiKey;
    private final String modelIdentifier;
    private final Integer requestTimeoutSeconds;

    public GoogleGeminiProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                                @org.springframework.beans.factory.annotation.Value("${ai.provider.gemini.api-endpoint:}") String apiEndpoint,
                                @org.springframework.beans.factory.annotation.Value("${ai.provider.gemini.api-key:}") String apiKey,
                                @org.springframework.beans.factory.annotation.Value("${ai.provider.gemini.model:gemini-1.5-flash}") String model,
                                @org.springframework.beans.factory.annotation.Value("${ai.provider.gemini.timeout-seconds:60}") Integer timeout) {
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
        return ProviderType.GOOGLE_GEMINI;
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.STRUCTURED_JSON,
                Capability.TEMPERATURE, Capability.MAX_TOKENS, Capability.TOP_P,
                Capability.STOP_SEQUENCES, Capability.IMAGE_INPUTS
        );
    }

    @Override
    public CompletableFuture<LlmResponse> generate(LlmRequest request) {
        long start = System.currentTimeMillis();
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        try {
            String url = (apiEndpoint != null && !apiEndpoint.isBlank()) ? apiEndpoint :
                    "https://generativelanguage.googleapis.com/v1beta/models/" + modelIdentifier + ":generateContent?key=" + apiKey;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ObjectNode body = objectMapper.createObjectNode();
            ArrayNode contents = objectMapper.createArrayNode();

            if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
                ObjectNode sys = objectMapper.createObjectNode();
                sys.put("role", "user");
                ArrayNode parts = objectMapper.createArrayNode();
                ObjectNode p = objectMapper.createObjectNode();
                p.put("text", request.getSystemPrompt());
                parts.add(p);
                sys.set("parts", parts);
                contents.add(sys);
            }

            boolean userAdded = false;
            for (AiMessage msg : request.getMessages()) {
                ObjectNode m = objectMapper.createObjectNode();
                String role = "user".equals(msg.getRole().name()) ? "user" : "model";
                m.put("role", role);
                ArrayNode parts = objectMapper.createArrayNode();
                ObjectNode p = objectMapper.createObjectNode();
                p.put("text", msg.getContent() != null ? msg.getContent() : "");
                parts.add(p);
                m.set("parts", parts);
                contents.add(m);
                if ("user".equals(msg.getRole().name())) userAdded = true;
            }
            if (request.getUserPrompt() != null && !request.getUserPrompt().isBlank() && !userAdded) {
                ObjectNode m = objectMapper.createObjectNode();
                m.put("role", "user");
                ArrayNode parts = objectMapper.createArrayNode();
                ObjectNode p = objectMapper.createObjectNode();
                p.put("text", request.getUserPrompt());
                parts.add(p);
                m.set("parts", parts);
                contents.add(m);
            }
            body.set("contents", contents);

            ObjectNode genConfig = objectMapper.createObjectNode();
            if (request.getTemperature() != null) genConfig.put("temperature", request.getTemperature());
            if (request.getMaxTokens() != null) genConfig.put("maxOutputTokens", request.getMaxTokens());
            if (request.getTopP() != null) genConfig.put("topP", request.getTopP());
            if (request.getStopSequences() != null && !request.getStopSequences().isEmpty()) {
                ArrayNode stops = objectMapper.createArrayNode();
                for (String s : request.getStopSequences()) stops.add(s);
                genConfig.set("stopSequences", stops);
            }
            if ("json".equalsIgnoreCase(request.getResponseFormat()) || request.getJsonSchema() != null) {
                ObjectNode mime = objectMapper.createObjectNode();
                mime.put("mimeType", "application/json");
                genConfig.set("responseMimeType", mime);
            }
            body.set("generationConfig", genConfig);

            HttpEntity<ObjectNode> entity = new HttpEntity<>(body, headers);
            ResponseEntity<JsonNode> response;
            try {
                response = restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class);
            } catch (HttpClientErrorException.TooManyRequests e) {
                throw new AiGatewayException("Rate limited by Google Gemini", providerName, modelIdentifier, true, 429);
            } catch (HttpClientErrorException.Unauthorized e) {
                throw new AiGatewayException("Invalid or missing API key for Google Gemini", providerName, modelIdentifier, false, 401);
            } catch (HttpClientErrorException e) {
                throw new AiGatewayException("Google Gemini returned HTTP " + e.getStatusCode(), providerName, modelIdentifier,
                        isRetryable(e.getStatusCode().value()), e.getStatusCode().value());
            } catch (ResourceAccessException e) {
                throw new AiGatewayException("Google Gemini connection timed out: " + e.getMessage(), providerName, modelIdentifier, true, null);
            }

            JsonNode bodyNode = response.getBody();
            var b = LlmResponse.builder().requestId(requestId).provider(providerName).model(modelIdentifier);
            String content = null;
            if (bodyNode != null && bodyNode.has("candidates") && bodyNode.get("candidates").isArray()
                    && bodyNode.get("candidates").size() > 0) {
                JsonNode cand = bodyNode.get("candidates").get(0);
                JsonNode contentNode = cand.get("content");
                if (contentNode != null && contentNode.has("parts") && contentNode.get("parts").isArray()
                        && contentNode.get("parts").size() > 0) {
                    content = contentNode.get("parts").get(0).get("text").asText();
                }
                if (cand.has("finishReason")) b.finishReason(cand.get("finishReason").asText());
            }
            b.content(content != null ? content : "");

            if (bodyNode != null && bodyNode.has("usageMetadata")) {
                JsonNode usage = bodyNode.get("usageMetadata");
                b.inputTokens(usage.has("promptTokenCount") ? usage.get("promptTokenCount").asInt() : null);
                b.outputTokens(usage.has("candidatesTokenCount") ? usage.get("candidatesTokenCount").asInt() : null);
            }

            long duration = System.currentTimeMillis() - start;
            b.durationMs(duration).success(true);
            return CompletableFuture.completedFuture(b.build());
        } catch (AiGatewayException e) {
            return CompletableFuture.failedFuture(e);
        } catch (Exception e) {
            log.error("Unexpected error calling Google Gemini", e);
            return CompletableFuture.failedFuture(new AiGatewayException("Unexpected error calling Google Gemini: " + e.getMessage(),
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
