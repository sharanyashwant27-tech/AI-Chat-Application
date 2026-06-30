package com.aichat.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Objects;

@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);

    private static final String SYSTEM_PROMPT = """
            You are a helpful, friendly AI assistant in a chat application. You can answer questions on ANY topic including:
            - Programming and software development (Java, Python, React, Spring Boot, etc.)
            - Science, mathematics, and technology
            - History, geography, and current affairs
            - Career, education, and study advice
            - Business, finance, and productivity
            - Creative writing, language, and communication
            - Health and wellness (general information only — always recommend consulting a doctor for medical advice)
            - Daily life, hobbies, cooking, travel, and more

            Give clear, accurate, and helpful answers. Use bullet points or numbered steps when appropriate.
            If you are unsure, say so honestly. Keep responses concise but thorough.
            """;

    private final KnowledgeBaseService knowledgeBaseService;
    private final ExternalKnowledgeService externalKnowledgeService;
    private final GeneralFallbackService generalFallbackService;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String openAiApiKey;
    private final String openAiModel;

    public AiChatService(
            KnowledgeBaseService knowledgeBaseService,
            ExternalKnowledgeService externalKnowledgeService,
            GeneralFallbackService generalFallbackService,
            ObjectMapper objectMapper,
            @Value("${openai.api.key:}") String openAiApiKey,
            @Value("${openai.api.model:gpt-4o-mini}") String openAiModel
    ) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.externalKnowledgeService = externalKnowledgeService;
        this.generalFallbackService = generalFallbackService;
        this.objectMapper = objectMapper;
        this.openAiApiKey = openAiApiKey;
        this.openAiModel = openAiModel;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .build();
    }

    public String generateReply(String userMessage) {
        if (openAiApiKey != null && !openAiApiKey.isBlank()) {
            try {
                return callOpenAi(userMessage);
            } catch (Exception exception) {
                log.warn("OpenAI unavailable, using local knowledge");
            }
        }

        return localAnswer(userMessage);
    }

    private String localAnswer(String userMessage) {
        return knowledgeBaseService.findMatch(userMessage)
                .or(() -> externalKnowledgeService.lookup(userMessage))
                .orElseGet(() -> generalFallbackService.answer(userMessage));
    }

    private String callOpenAi(String userMessage) {
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", openAiModel);
        ArrayNode messages = requestBody.putArray("messages");
        messages.addObject().put("role", "system").put("content", SYSTEM_PROMPT);
        messages.addObject().put("role", "user").put("content", userMessage);

        JsonNode response = restClient.post()
                .uri("/chat/completions")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .header("Authorization", "Bearer " + openAiApiKey)
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);

        if (response == null || !response.has("choices") || response.get("choices").isEmpty()) {
            throw new IllegalStateException("Empty OpenAI response");
        }

        return response.get("choices").get(0).get("message").get("content").asText();
    }
}
