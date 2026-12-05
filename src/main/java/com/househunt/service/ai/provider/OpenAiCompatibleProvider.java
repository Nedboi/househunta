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
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.net.URI;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
public abstract class OpenAiCompatibleProvider implements LlmProvider {

    protected final ObjectMapper objectMapper = new ObjectMapper();
    protected final RestTemplate restTemplate;
    protected final AesEncryptionService encryptionService;
    protected final String providerName;
    protected final String baseUrl;
    protected final String apiEndpoint;
    protected final String apiKey;
    protected final String modelIdentifier;
    protected final Map<String, String> customHeaders;
    protected final Integer requestTimeoutSeconds;
    protected final Map<String, Object> providerParameters;

    protected OpenAiCompatibleProvider(String providerName, ProviderConfig config,
                                       RestTemplate restTemplate, AesEncryptionService encryptionService) {
        this.providerName = providerName;
        this.baseUrl = config.getBaseUrl();
        this.apiEndpoint = config.getApiEndpoint();
        this.apiKey = config.getApiKey();
        this.modelIdentifier = config.getModelIdentifier();
        this.customHeaders = config.getCustomHeaders() != null ? config.getCustomHeaders() : new HashMap<>();
        this.requestTimeoutSeconds = config.getRequestTimeoutSeconds() != null ? config.getRequestTimeoutSeconds() : 60;
        this.providerParameters = config.getProviderParameters() != null ? config.getProviderParameters() : new HashMap<>();
        this.restTemplate = restTemplate;
        this.encryptionService = encryptionService;
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        Set<Capability> caps = new HashSet<>(Arrays.asList(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.STRUCTURED_JSON,
                Capability.TEMPERATURE, Capability.MAX_TOKENS, Capability.TOP_P,
                Capability.STOP_SEQUENCES
        ));
        return caps;
    }

    @Override
    public String getProviderName() {
        return providerName;
    }

    @Override
    public CompletableFuture<LlmResponse> generate(LlmRequest request) {
        long start = System.currentTimeMillis();
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        try {
            String url = resolveUrl();
            HttpHeaders headers = buildHeaders();
            ObjectNode body = buildRequestBody(request);
            HttpEntity<ObjectNode> entity = new HttpEntity<>(body, headers);

            ResponseEntity<JsonNode> response;
            try {
                response = restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class);
            } catch (HttpClientErrorException.TooManyRequests e) {
                throw new AiGatewayException("Rate limited by " + providerName, providerName, modelIdentifier, true, 429);
            } catch (HttpClientErrorException.Unauthorized e) {
                throw new AiGatewayException("Invalid or missing API key for " + providerName, providerName, modelIdentifier, false, 401);
            } catch (HttpClientErrorException e) {
                throw new AiGatewayException(providerName + " returned HTTP " + e.getStatusCode() + ": " + e.getResponseBodyAsString(),
                        providerName, modelIdentifier, isRetryable(e.getStatusCode().value()), e.getStatusCode().value());
            } catch (ResourceAccessException e) {
                throw new AiGatewayException("Connection to " + providerName + " timed out or unreachable: " + e.getMessage(),
                        providerName, modelIdentifier, true, null);
            }

            JsonNode bodyNode = response.getBody();
            if (bodyNode == null) {
                throw new AiGatewayException(providerName + " returned empty response", providerName, modelIdentifier, true, null);
            }

            LlmResponse llmResponse = parseResponse(bodyNode, requestId);
            long duration = System.currentTimeMillis() - start;
            llmResponse.setDurationMs(duration);
            llmResponse.setRequestId(requestId);
            llmResponse.setProvider(providerName);
            llmResponse.setModel(modelIdentifier);
            return CompletableFuture.completedFuture(llmResponse);
        } catch (AiGatewayException e) {
            return CompletableFuture.failedFuture(e);
        } catch (Exception e) {
            log.error("Unexpected error calling " + providerName, e);
            return CompletableFuture.failedFuture(new AiGatewayException("Unexpected error calling " + providerName + ": " + e.getMessage(),
                    providerName, modelIdentifier, true, null));
        }
    }

    @Override
    public CompletableFuture<HealthResult> healthCheck() {
        long start = System.currentTimeMillis();
        try {
            LlmRequest test = LlmRequest.builder()
                    .requestId("health-" + UUID.randomUUID())
                    .systemPrompt("You are a health check.")
                    .userPrompt("Reply with exactly: OK")
                    .maxTokens(10)
                    .temperature(0.0)
                    .build();
            LlmResponse resp = generate(test).get(requestTimeoutSeconds, TimeUnit.SECONDS);
            long latency = System.currentTimeMillis() - start;
            return CompletableFuture.completedFuture(HealthResult.builder()
                    .provider(providerName)
                    .model(modelIdentifier)
                    .reachable(Boolean.TRUE.equals(resp.getSuccess()))
                    .status(Boolean.TRUE.equals(resp.getSuccess()) ? "HEALTHY" : "DEGRADED")
                    .latencyMs(latency)
                    .errorMessage(resp.getError())
                    .rateLimited(false)
                    .details(Map.of("lastTest", System.currentTimeMillis()))
                    .build());
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - start;
            boolean rateLimited = e instanceof AiGatewayException && ((AiGatewayException) e).getStatusCode() != null && ((AiGatewayException) e).getStatusCode() == 429;
            return CompletableFuture.completedFuture(HealthResult.builder()
                    .provider(providerName)
                    .model(modelIdentifier)
                    .reachable(false)
                    .status("UNAVAILABLE")
                    .latencyMs(latency)
                    .errorMessage(e.getMessage())
                    .rateLimited(rateLimited)
                    .details(Map.of("lastTest", System.currentTimeMillis()))
                    .build());
        }
    }

    @Override
    public void close() {
        // no-op by default
    }

    protected String resolveUrl() {
        if (apiEndpoint != null && !apiEndpoint.isBlank()) {
            return apiEndpoint;
        }
        String base = baseUrl != null ? baseUrl : "https://api.openai.com/v1";
        if (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        return base + "/chat/completions";
    }

    protected HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        if (apiKey != null && !apiKey.isBlank()) {
            headers.setBearerAuth(apiKey);
        }
        customHeaders.forEach(headers::set);
        return headers;
    }

    protected ObjectNode buildRequestBody(LlmRequest request) {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", modelIdentifier);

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
            if (msg.getImages() != null && !msg.getImages().isEmpty()) {
                ArrayNode contentArray = objectMapper.createArrayNode();
                ObjectNode textPart = objectMapper.createObjectNode();
                textPart.put("type", "text");
                textPart.put("text", msg.getContent() != null ? msg.getContent() : "");
                contentArray.add(textPart);
                for (AiImage img : msg.getImages()) {
                    ObjectNode imgPart = objectMapper.createObjectNode();
                    imgPart.put("type", "image_url");
                    ObjectNode imgUrl = objectMapper.createObjectNode();
                    String url = img.getUrl() != null ? img.getUrl() : (img.getData() != null ?
                            "data:" + (img.getMimeType() != null ? img.getMimeType() : "image/jpeg") + ";base64," + Base64.getEncoder().encodeToString(img.getData()) : "");
                    imgUrl.put("url", url);
                    if (img.getDetail() != null) imgUrl.put("detail", img.getDetail());
                    imgPart.set("image_url", imgUrl);
                    contentArray.add(imgPart);
                }
                m.set("content", contentArray);
            }
            messages.add(m);
        }
        if (request.getUserPrompt() != null && !request.getUserPrompt().isBlank() &&
                (request.getMessages() == null || request.getMessages().isEmpty())) {
            ObjectNode user = objectMapper.createObjectNode();
            user.put("role", "user");
            user.put("content", request.getUserPrompt());
            messages.add(user);
        }
        body.set("messages", messages);

        if (request.getTemperature() != null) body.put("temperature", request.getTemperature());
        if (request.getMaxTokens() != null) body.put("max_tokens", request.getMaxTokens());
        if (request.getTopP() != null) body.put("top_p", request.getTopP());
        if (request.getStopSequences() != null && !request.getStopSequences().isEmpty()) {
            ArrayNode stops = objectMapper.createArrayNode();
            for (String s : request.getStopSequences()) stops.add(s);
            body.set("stop", stops);
        }

        if ("json".equalsIgnoreCase(request.getResponseFormat()) || request.getJsonSchema() != null) {
            ObjectNode fmt = objectMapper.createObjectNode();
            if (request.getJsonSchema() != null && !request.getJsonSchema().isBlank()) {
                try {
                    fmt.put("type", "json_schema");
                    ObjectNode schema = objectMapper.createObjectNode();
                    schema.put("name", "response");
                    schema.set("schema", objectMapper.readTree(request.getJsonSchema()));
                    schema.put("strict", true);
                    fmt.set("json_schema", schema);
                } catch (Exception e) {
                    fmt.put("type", "json_object");
                }
            } else {
                fmt.put("type", "json_object");
            }
            body.set("response_format", fmt);
        }

        if (request.getTools() != null && !request.getTools().isEmpty()) {
            ArrayNode tools = objectMapper.createArrayNode();
            for (AiTool tool : request.getTools()) {
                ObjectNode t = objectMapper.createObjectNode();
                t.put("type", "function");
                ObjectNode fn = objectMapper.createObjectNode();
                fn.put("name", tool.getFunction().getName());
                if (tool.getFunction().getDescription() != null) fn.put("description", tool.getFunction().getDescription());
                if (tool.getFunction().getParameters() != null && !tool.getFunction().getParameters().isBlank()) {
                    try { fn.set("parameters", objectMapper.readTree(tool.getFunction().getParameters())); }
                    catch (Exception ignored) { fn.put("parameters", "{}"); }
                }
                t.set("function", fn);
                tools.add(t);
            }
            body.set("tools", tools);
            if (request.getToolChoice() != null && !"none".equals(request.getToolChoice())) {
                body.put("tool_choice", request.getToolChoice());
            }
        }

        if (request.getReasoning() != null && request.getReasoning().getEnabled() != null && request.getReasoning().getEnabled()) {
            ObjectNode reasoning = objectMapper.createObjectNode();
            if (request.getReasoning().getEffort() != null) reasoning.put("effort", request.getReasoning().getEffort());
            body.set("reasoning", reasoning);
        }

        providerParameters.forEach((k, v) -> {
            if (v instanceof Number) body.put(k, ((Number) v).doubleValue());
            else if (v instanceof Boolean) body.put(k, (Boolean) v);
            else body.put(k, String.valueOf(v));
        });

        return body;
    }

    protected LlmResponse parseResponse(JsonNode body, String requestId) {
        var b = LlmResponse.builder().requestId(requestId);
        if (body.has("choices") && body.get("choices").isArray() && body.get("choices").size() > 0) {
            JsonNode choice = body.get("choices").get(0);
            JsonNode message = choice.get("message");
            String content = message != null && message.has("content") ? message.get("content").asText() : null;
            if (content == null || content.isBlank()) {
                content = choice.has("text") ? choice.get("text").asText() : null;
            }
            b.content(content);
            if (choice.has("finish_reason")) b.finishReason(choice.get("finish_reason").asText());
        }
        if (body.has("usage")) {
            JsonNode usage = body.get("usage");
            b.inputTokens(usage.has("prompt_tokens") ? usage.get("prompt_tokens").asInt() : null);
            b.outputTokens(usage.has("completion_tokens") ? usage.get("completion_tokens").asInt() : null);
        }
        return b.build();
    }

    protected boolean isRetryable(int statusCode) {
        return statusCode == 408 || statusCode == 429 || statusCode == 500 || statusCode == 502 || statusCode == 503 || statusCode == 504;
    }

    protected URI toUri(String url) {
        try { return URI.create(url); } catch (Exception e) { throw new AiGatewayException("Invalid provider URL: " + url, providerName, modelIdentifier, false, null); }
    }
}
