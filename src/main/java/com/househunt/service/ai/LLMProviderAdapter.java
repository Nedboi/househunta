package com.househunt.service.ai;

import com.househunt.dto.ai.LlmInvocationRequest;
import com.househunt.dto.ai.LlmInvocationResponse;
import com.househunt.model.entity.LLMProviderConfiguration;

/** Provider-agnostic adapter contract. */
public interface LLMProviderAdapter {

    LlmInvocationResponse chat(LLMProviderConfiguration provider, LlmInvocationRequest request);

    default boolean supports(LLMProviderConfiguration provider) { return true; }
}