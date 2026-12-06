package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.Message;
import com.househunt.security.CurrentUser;
import com.househunt.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Conversation messaging endpoints.
 */
@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/{conversationId}/messages")
    public ApiResponse<Message> send(
            @PathVariable Long conversationId,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        String content = body.get("content");
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("Message content is required");
        return ApiResponse.success(
                messageService.sendText(conversationId, CurrentUser.id(auth), content));
    }

    @GetMapping("/{conversationId}/messages")
    public ApiResponse<List<Message>> list(@PathVariable Long conversationId, Authentication auth) {
        return ApiResponse.success(messageService.list(conversationId, CurrentUser.id(auth)));
    }
}