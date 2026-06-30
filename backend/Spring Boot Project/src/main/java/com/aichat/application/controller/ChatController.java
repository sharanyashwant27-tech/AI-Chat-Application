package com.aichat.application.controller;

import com.aichat.application.dto.ChatMessageDto;
import com.aichat.application.dto.ChatRequest;
import com.aichat.application.dto.ChatResponse;
import com.aichat.application.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse sendMessage(@Valid @RequestBody ChatRequest request) {
        return chatService.sendMessage(request);
    }

    @GetMapping("/history")
    public List<ChatMessageDto> getHistory(@RequestParam String sessionId) {
        return chatService.getHistory(sessionId);
    }
}
