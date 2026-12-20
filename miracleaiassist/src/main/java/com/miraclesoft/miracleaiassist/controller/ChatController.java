
package com.miraclesoft.miracleaiassist.controller;

import com.miraclesoft.miracleaiassist.dto.request.ChatRequest;
import com.miraclesoft.miracleaiassist.dto.response.ChatResponse;
import com.miraclesoft.miracleaiassist.dto.response.ChatHistoryResponse;
import com.miraclesoft.miracleaiassist.service.ChatService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> sendMessage(
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        ChatResponse response =
                chatService.sendMessage(request, email);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{conversationId}")
    public ResponseEntity<ChatHistoryResponse> getConversationHistory(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        ChatHistoryResponse response =
                chatService.getConversationHistory(
                        conversationId,
                        email
                );

        return ResponseEntity.ok(response);
    }
}
