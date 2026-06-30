package com.aichat.application.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api")
public class ConfigController {

    private final ObjectMapper objectMapper;

    public ConfigController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @GetMapping("/config")
    public JsonNode getConfig() throws IOException {
        try (InputStream inputStream = new ClassPathResource("data/chat-config.json").getInputStream()) {
            return objectMapper.readTree(inputStream);
        }
    }
}
