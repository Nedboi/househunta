package com.househunt.controller;

import com.househunt.dto.ai.AIAgentDto;
import com.househunt.dto.response.ApiResponse;
import com.househunt.security.CurrentUser;
import com.househunt.service.LLMConfigurationService;
import com.househunt.service.LLMExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Admin: AI agent management + model assignment. */
@RestController
@RequestMapping("/api/admin/ai/agents")
@RequiredArgsConstructor
public class AIAgentController {

    private final LLMConfigurationService configService;
    private final LLMExecutionService executionService;

    @GetMapping
    public ApiResponse<List<AIAgentDto>> list() {
        return ApiResponse.success(configService.listAgents());
    }

    @PostMapping
    public ApiResponse<AIAgentDto> create(@RequestBody AIAgentDto dto, Authentication auth) {
        return ApiResponse.success(configService.saveAgent(dto, CurrentUser.id(auth)));
    }

    @PutMapping("/{id}")
    public ApiResponse<AIAgentDto> update(@PathVariable Long id, @RequestBody AIAgentDto dto, Authentication auth) {
        dto.setId(id);
        AIAgentDto saved = configService.saveAgent(dto, CurrentUser.id(auth));
        executionService.invalidateAgent(id);
        return ApiResponse.success(saved);
    }

    @PutMapping("/{id}/model")
    public ApiResponse<AIAgentDto> assignModel(@PathVariable Long id,
                                               @RequestParam Long providerId,
                                               @RequestParam String model,
                                               Authentication auth) {
        AIAgentDto saved = configService.assignModel(id, providerId, model, CurrentUser.id(auth));
        executionService.invalidateAgent(id);
        return ApiResponse.success(saved);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable Long id, Authentication auth) {
        configService.deleteAgent(id, CurrentUser.id(auth));
        executionService.invalidateAgent(id);
        return ApiResponse.success(Map.of("deleted", true));
    }
}