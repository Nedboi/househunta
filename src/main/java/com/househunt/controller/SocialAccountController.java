package com.househunt.controller;

import com.househunt.dto.acquisition.SocialAccountConnectRequest;
import com.househunt.dto.acquisition.SocialAccountDto;
import com.househunt.dto.response.ApiResponse;
import com.househunt.service.SocialAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Admin: authorised social account connections (tokens never returned). */
@RestController
@RequestMapping("/api/v1/admin/acquisition/accounts")
@RequiredArgsConstructor
public class SocialAccountController {

    private final SocialAccountService accountService;

    @GetMapping
    public ApiResponse<List<SocialAccountDto>> list() {
        return ApiResponse.success(accountService.list());
    }

    @PostMapping
    public ApiResponse<SocialAccountDto> connect(@RequestBody SocialAccountConnectRequest req) {
        return ApiResponse.success(accountService.connect(req));
    }

    @GetMapping("/{id}/diagnostics")
    public ApiResponse<SocialAccountDto> diagnostics(@PathVariable Long id) {
        return ApiResponse.success(accountService.diagnostics(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable Long id) {
        accountService.delete(id);
        return ApiResponse.success(Map.of("deleted", true));
    }
}