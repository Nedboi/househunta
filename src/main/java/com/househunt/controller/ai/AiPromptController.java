package com.househunt.controller.ai;

import com.househunt.model.entity.ai.AiPromptVersion;
import com.househunt.repository.ai.AiPromptVersionRepository;
import com.househunt.service.ai.gateway.PromptManager;
import com.househunt.service.ai.gateway.AiGatewayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/ai/prompts")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AiPromptController {

    private final AiPromptVersionRepository promptVersionRepository;
    private final PromptManager promptManager;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listPrompts() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AiPromptVersion p : promptVersionRepository.findAll()) {
            result.add(promptToMap(p));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/worker/{workerName}")
    public ResponseEntity<List<Map<String, Object>>> listByWorker(@PathVariable String workerName) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AiPromptVersion p : promptVersionRepository.findByWorkerNameOrderByCreatedAtDesc(workerName)) {
            result.add(promptToMap(p));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/active/{workerName}")
    public ResponseEntity<Map<String, Object>> getActive(@PathVariable String workerName) {
        var active = promptVersionRepository.findByWorkerNameAndIsActiveTrue(workerName);
        if (active.isEmpty()) return ResponseEntity.ok(Map.of("active", null));
        return ResponseEntity.ok(promptToMap(active.get()));
    }

    @SuppressWarnings("unchecked")
    @PostMapping
    @Transactional
    public ResponseEntity<?> createPrompt(@RequestBody Map<String, Object> body) {
        List<String> variables = body.containsKey("variables") ? (List<String>) body.get("variables") : Collections.emptyList();
        AiPromptVersion pv = promptManager.createPrompt(
                (String) body.get("promptKey"),
                (String) body.get("workerName"),
                (String) body.get("version"),
                (String) body.get("systemPrompt"),
                (String) body.get("userPromptTemplate"),
                (String) body.get("outputSchemaJson"),
                variables,
                (String) body.get("description"),
                body.containsKey("createdBy") ? ((Number) body.get("createdBy")).longValue() : null
        );
        return ResponseEntity.ok(Map.of("status", "created", "id", pv.getId()));
    }

    @PutMapping("/{id}/activate")
    @Transactional
    public ResponseEntity<?> activate(@PathVariable Long id) {
        AiPromptVersion pv = promptManager.activateVersion(id);
        return ResponseEntity.ok(Map.of("status", "activated", "id", pv.getId(), "workerName", pv.getWorkerName(), "version", pv.getVersion()));
    }

    @PostMapping("/{id}/rollback")
    @Transactional
    public ResponseEntity<?> rollback(@PathVariable Long id) {
        AiPromptVersion target = promptVersionRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Prompt version not found: " + id, null, null, false, null));
        AiPromptVersion rolled = promptManager.rollbackToVersion(target.getWorkerName(), target.getVersion());
        return ResponseEntity.ok(Map.of("status", "rolled_back", "id", rolled.getId(), "version", rolled.getVersion()));
    }

    @SuppressWarnings("unchecked")
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updatePrompt(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        List<String> variables = body.containsKey("variables") ? (List<String>) body.get("variables") : null;
        AiPromptVersion pv = promptManager.updatePrompt(id,
                (String) body.get("systemPrompt"),
                (String) body.get("userPromptTemplate"),
                (String) body.get("outputSchemaJson"),
                variables,
                (String) body.get("description"));
        return ResponseEntity.ok(Map.of("status", "updated", "id", pv.getId()));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deletePrompt(@PathVariable Long id) {
        promptManager.deletePrompt(id);
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    private Map<String, Object> promptToMap(AiPromptVersion p) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", p.getId());
        item.put("promptKey", p.getPromptKey());
        item.put("workerName", p.getWorkerName());
        item.put("version", p.getVersion());
        item.put("systemPrompt", p.getSystemPrompt());
        item.put("userPromptTemplate", p.getUserPromptTemplate());
        item.put("outputSchemaJson", p.getOutputSchemaJson());
        item.put("variablesJson", p.getVariablesJson());
        item.put("isActive", p.getIsActive());
        item.put("isDraft", p.getIsDraft());
        item.put("createdBy", p.getCreatedBy());
        item.put("activatedAt", p.getActivatedAt());
        item.put("description", p.getDescription());
        item.put("createdAt", p.getCreatedAt());
        return item;
    }
}
