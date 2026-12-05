package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.LlmRequest;
import com.househunt.model.entity.ai.AiPromptVersion;
import com.househunt.repository.ai.AiPromptVersionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PromptManager {

    private final AiPromptVersionRepository promptVersionRepository;

    public PromptManager(AiPromptVersionRepository promptVersionRepository) {
        this.promptVersionRepository = promptVersionRepository;
    }

    @Transactional
    public AiPromptVersion createPrompt(String promptKey, String workerName, String version,
                                        String systemPrompt, String userPromptTemplate,
                                        String outputSchemaJson, List<String> variables,
                                        String description, Long createdBy) {
        if (promptVersionRepository.findByWorkerNameAndVersion(workerName, version).isPresent()) {
            throw new AiGatewayException("Prompt version already exists: " + workerName + ":" + version,
                    null, null, false, null);
        }
        AiPromptVersion pv = AiPromptVersion.builder()
                .promptKey(promptKey)
                .workerName(workerName)
                .version(version)
                .systemPrompt(systemPrompt)
                .userPromptTemplate(userPromptTemplate)
                .outputSchemaJson(outputSchemaJson)
                .variablesJson(variables != null ? String.join(",", variables) : null)
                .isActive(false)
                .isDraft(true)
                .createdBy(createdBy)
                .description(description)
                .build();
        return promptVersionRepository.save(pv);
    }

    @Transactional
    public AiPromptVersion activateVersion(Long id) {
        AiPromptVersion pv = promptVersionRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Prompt version not found: " + id, null, null, false, null));
        promptVersionRepository.findByWorkerNameAndIsActiveTrue(pv.getWorkerName()).ifPresent(active -> {
            active.setIsActive(false);
            active.setActivatedAt(null);
            promptVersionRepository.save(active);
        });
        pv.setIsActive(true);
        pv.setIsDraft(false);
        pv.setActivatedAt(java.time.LocalDateTime.now());
        return promptVersionRepository.save(pv);
    }

    @Transactional
    public AiPromptVersion rollbackToVersion(String workerName, String version) {
        AiPromptVersion target = promptVersionRepository.findByWorkerNameAndVersion(workerName, version)
                .orElseThrow(() -> new AiGatewayException("Prompt version not found: " + workerName + ":" + version,
                        null, null, false, null));
        return activateVersion(target.getId());
    }

    @Transactional(readOnly = true)
    public Optional<AiPromptVersion> getActivePrompt(String workerName) {
        return promptVersionRepository.findByWorkerNameAndIsActiveTrue(workerName);
    }

    @Transactional(readOnly = true)
    public List<AiPromptVersion> listVersions(String workerName) {
        return promptVersionRepository.findByWorkerNameOrderByCreatedAtDesc(workerName);
    }

    @Transactional
    public AiPromptVersion updatePrompt(Long id, String systemPrompt, String userPromptTemplate,
                                        String outputSchemaJson, List<String> variables, String description) {
        AiPromptVersion pv = promptVersionRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Prompt version not found: " + id, null, null, false, null));
        if (systemPrompt != null) pv.setSystemPrompt(systemPrompt);
        if (userPromptTemplate != null) pv.setUserPromptTemplate(userPromptTemplate);
        if (outputSchemaJson != null) pv.setOutputSchemaJson(outputSchemaJson);
        if (variables != null) pv.setVariablesJson(String.join(",", variables));
        if (description != null) pv.setDescription(description);
        return promptVersionRepository.save(pv);
    }

    @Transactional
    public void deletePrompt(Long id) {
        promptVersionRepository.deleteById(id);
    }

    public LlmRequest renderPrompt(AiPromptVersion prompt, Map<String, String> variables, LlmRequest base) {
        String system = prompt.getSystemPrompt();
        String user = prompt.getUserPromptTemplate();
        if (variables != null) {
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                system = system.replace("{{" + entry.getKey() + "}}", entry.getValue());
                user = user.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
        }
        return LlmRequest.builder()
                .systemPrompt(system)
                .userPrompt(user)
                .jsonSchema(prompt.getOutputSchemaJson())
                .temperature(base.getTemperature())
                .maxTokens(base.getMaxTokens())
                .topP(base.getTopP())
                .stopSequences(base.getStopSequences())
                .responseFormat(base.getResponseFormat())
                .tools(base.getTools())
                .toolChoice(base.getToolChoice())
                .images(base.getImages())
                .reasoning(base.getReasoning())
                .providerParameters(base.getProviderParameters())
                .timeoutSeconds(base.getTimeoutSeconds())
                .requestId(base.getRequestId())
                .build();
    }

    public List<String> extractVariables(String template) {
        List<String> vars = new ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{\\{([a-zA-Z0-9_]+)\\}\\}").matcher(template);
        while (m.find()) vars.add(m.group(1));
        return vars;
    }
}
