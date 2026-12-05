package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.*;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public interface LlmProvider {

    String getProviderName();

    ProviderType getProviderType();

    Set<Capability> getSupportedCapabilities();

    default boolean supportsCapability(Capability capability) {
        return getSupportedCapabilities().contains(capability);
    }

    CompletableFuture<LlmResponse> generate(LlmRequest request);

    default CompletableFuture<LlmResponse> generateStreaming(LlmRequest request) {
        throw new AiGatewayException("Streaming not supported by " + getProviderName(),
                getProviderName(), null, false, null);
    }

    default CompletableFuture<EmbeddingResponse> embed(EmbeddingRequest request) {
        throw new AiGatewayException("Embeddings not supported by " + getProviderName(),
                getProviderName(), null, false, null);
    }

    CompletableFuture<HealthResult> healthCheck();

    void close();
}
