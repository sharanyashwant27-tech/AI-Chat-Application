package com.aichat.application.dto;

public record ChatResponse(
        String sessionId,
        ChatMessageDto userMessage,
        ChatMessageDto assistantMessage
) {
}
