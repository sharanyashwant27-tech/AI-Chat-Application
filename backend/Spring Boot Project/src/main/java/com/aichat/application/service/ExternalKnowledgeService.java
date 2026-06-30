package com.aichat.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ExternalKnowledgeService {

    private static final Logger log = LoggerFactory.getLogger(ExternalKnowledgeService.class);

    private static final Pattern TOPIC_PATTERN = Pattern.compile(
            "(?:what is|what are|who is|who was|who are|define|explain|tell me about|describe|overview of)\\s+(.+)",
            Pattern.CASE_INSENSITIVE
    );

    private final RestClient wikipediaClient;
    private final RestClient duckDuckGoClient;
    private final ObjectMapper objectMapper;

    public ExternalKnowledgeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.wikipediaClient = RestClient.builder()
                .baseUrl("https://en.wikipedia.org")
                .build();
        this.duckDuckGoClient = RestClient.builder()
                .baseUrl("https://api.duckduckgo.com")
                .build();
    }

    public Optional<String> lookup(String question) {
        String topic = extractTopic(question);
        if (topic == null || topic.isBlank()) {
            topic = question.trim();
        }

        Optional<String> wikipedia = lookupWikipedia(topic);
        if (wikipedia.isPresent()) {
            return wikipedia;
        }

        return lookupDuckDuckGo(topic);
    }

    private Optional<String> lookupWikipedia(String topic) {
        try {
            String searchUrl = "/w/api.php?action=opensearch&search="
                    + URLEncoder.encode(topic, StandardCharsets.UTF_8)
                    + "&limit=1&namespace=0&format=json";

            String response = wikipediaClient.get()
                    .uri(searchUrl)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            if (!root.isArray() || root.size() < 2 || !root.get(1).isArray() || root.get(1).isEmpty()) {
                return Optional.empty();
            }

            String title = root.get(1).get(0).asText();
            String summaryUrl = "/api/rest_v1/page/summary/"
                    + URLEncoder.encode(title.replace(" ", "_"), StandardCharsets.UTF_8);

            JsonNode summary = wikipediaClient.get()
                    .uri(summaryUrl)
                    .retrieve()
                    .body(JsonNode.class);

            if (summary == null || !summary.has("extract")) {
                return Optional.empty();
            }

            String extract = summary.get("extract").asText();
            if (extract.isBlank()) {
                return Optional.empty();
            }

            String source = summary.has("content_urls")
                    ? summary.get("content_urls").get("desktop").get("page").asText()
                    : "https://en.wikipedia.org/wiki/" + title.replace(" ", "_");

            return Optional.of(extract + "\n\nSource: " + source);
        } catch (Exception exception) {
            log.debug("Wikipedia lookup failed for '{}': {}", topic, exception.getMessage());
            return Optional.empty();
        }
    }

    private Optional<String> lookupDuckDuckGo(String topic) {
        try {
            JsonNode response = duckDuckGoClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/")
                            .queryParam("q", topic)
                            .queryParam("format", "json")
                            .queryParam("no_html", "1")
                            .queryParam("skip_disambig", "1")
                            .build())
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                return Optional.empty();
            }

            String abstractText = response.path("AbstractText").asText("");
            if (abstractText.isBlank()) {
                return Optional.empty();
            }

            String source = response.path("AbstractURL").asText("");
            if (!source.isBlank()) {
                return Optional.of(abstractText + "\n\nSource: " + source);
            }
            return Optional.of(abstractText);
        } catch (Exception exception) {
            log.debug("DuckDuckGo lookup failed for '{}': {}", topic, exception.getMessage());
            return Optional.empty();
        }
    }

    private String extractTopic(String question) {
        Matcher matcher = TOPIC_PATTERN.matcher(question.trim());
        if (matcher.find()) {
            return matcher.group(1).replaceAll("[?.!]+$", "").trim();
        }
        return null;
    }
}
