package com.aichat.application.service;

import com.aichat.application.dto.ChatMessageDto;
import com.aichat.application.dto.ChatRequest;
import com.aichat.application.dto.ChatResponse;
import com.aichat.application.entity.ChatMessage;
import com.aichat.application.repository.ChatMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final AiChatService aiChatService;

    public ChatService(ChatMessageRepository chatMessageRepository, AiChatService aiChatService) {
        this.chatMessageRepository = chatMessageRepository;
        this.aiChatService = aiChatService;
    }

    @Transactional
    public ChatResponse sendMessage(ChatRequest request) {
        String sessionId = request.sessionId() == null || request.sessionId().isBlank()
                ? UUID.randomUUID().toString()
                : request.sessionId();

        ChatMessage userMessage = saveMessage(sessionId, ChatMessage.MessageRole.USER, request.message());
        String reply = aiChatService.generateReply(request.message());
        ChatMessage assistantMessage = saveMessage(sessionId, ChatMessage.MessageRole.ASSISTANT, reply);

        return new ChatResponse(sessionId, toDto(userMessage), toDto(assistantMessage));
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getHistory(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private ChatMessage saveMessage(String sessionId, ChatMessage.MessageRole role, String content) {
        ChatMessage message = Objects.requireNonNull(ChatMessage.builder()
                .sessionId(sessionId)
                .role(role)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build());
        return Objects.requireNonNull(chatMessageRepository.save(message));
    }

    private ChatMessageDto toDto(ChatMessage message) {
        return new ChatMessageDto(
                message.getId(),
                message.getSessionId(),
                message.getRole().name(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}
