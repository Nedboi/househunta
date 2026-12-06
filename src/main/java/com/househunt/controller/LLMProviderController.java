package com.househunt.controller;

import com.househunt.dto.ai.LLMProviderDto;
import com.househunt.dto.ai.LLMProviderRequest;
import com.househunt.dto.response.ApiResponse;
import com.househunt.security.CurrentUser;
import com.househunt.service.LLMConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Admin: LLM provider management. ADMIN role enforced in SecurityConfig. */
@RestController
@RequestMapping("/api/admin/ai/providers")
@RequiredArgsConstructor
public class LLMProviderController {

    private final LLMConfigurationService configService;

    @GetMapping
    public ApiResponse<List<LLMProviderDto>> list() {
        return ApiResponse.success(configService.listProviders());
    }

    @PostMapping
    public ApiResponse<LLMProviderDto> create(@RequestBody LLMProviderRequest req, Authentication auth) {
        return ApiResponse.success(configService.saveProvider(req, CurrentUser.id(auth)));
    }

    @PutMapping("/{id}")
    public ApiResponse<LLMProviderDto> update(@PathVariable Long id, @RequestBody LLMProviderRequest req,
                                              Authentication auth) {
        req.setId(id);
        return ApiResponse.success(configService.saveProvider(req, CurrentUser.id(auth)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable Long id, Authentication auth) {
        configService.deleteProvider(id, CurrentUser.id(auth));
        return ApiResponse.success(Map.of("deleted", true));
    }

    @PostMapping("/{id}/test")
    public ApiResponse<LLMProviderDto> test(@PathVariable Long id) {
        return ApiResponse.success(configService.testProvider(id));
    }
}