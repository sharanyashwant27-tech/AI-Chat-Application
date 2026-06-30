package com.aichat.application.dto;

import java.time.LocalDateTime;

public record ChatMessageDto(
        Long id,
        String sessionId,
        String role,
        String content,
        LocalDateTime createdAt
) {
}
