package com.aichat.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private final List<KnowledgeEntry> entries;

    public KnowledgeBaseService(ObjectMapper objectMapper) throws IOException {
        this.entries = List.copyOf(loadEntries(objectMapper, "data/knowledge-base.json", "data/general-topics.json"));
    }

    public Optional<String> findMatch(String question) {
        String normalized = question.toLowerCase().trim();

        KnowledgeEntry bestMatch = null;
        int bestScore = 0;

        for (KnowledgeEntry entry : entries) {
            int score = scoreKeywords(normalized, entry.keywords())
                    + scoreExamples(normalized, entry.examples());
            if (score > bestScore) {
                bestScore = score;
                bestMatch = entry;
            }
        }

        if (bestMatch != null && bestScore >= 4) {
            return Optional.of(bestMatch.answer());
        }

        return Optional.empty();
    }

    private List<KnowledgeEntry> loadEntries(ObjectMapper objectMapper, String... resourcePaths) throws IOException {
        List<KnowledgeEntry> loaded = new ArrayList<>();
        for (String resourcePath : resourcePaths) {
            try (InputStream inputStream = new ClassPathResource(Objects.requireNonNull(resourcePath)).getInputStream()) {
                JsonNode root = objectMapper.readTree(inputStream);
                for (JsonNode node : root) {
                    List<String> keywords = readTextArray(node, "keywords");
                    List<String> examples = readTextArray(node, "examples");
                    loaded.add(new KnowledgeEntry(keywords, examples, node.get("answer").asText()));
                }
            }
        }
        return loaded;
    }

    private int scoreKeywords(String normalized, List<String> keywords) {
        int score = 0;
        for (String keyword : keywords) {
            if (normalized.contains(keyword)) {
                score += keyword.length();
            }
        }
        return score;
    }

    private int scoreExamples(String normalized, List<String> examples) {
        int bestExampleScore = 0;
        Set<String> questionWords = significantWords(normalized);

        for (String example : examples) {
            Set<String> exampleWords = significantWords(example.toLowerCase());
            if (exampleWords.isEmpty()) {
                continue;
            }

            long matched = exampleWords.stream().filter(questionWords::contains).count();
            int overlapScore = (int) ((matched * 10) / exampleWords.size());

            if (example.toLowerCase().contains(normalized) || normalized.contains(example.toLowerCase())) {
                overlapScore += 15;
            }

            bestExampleScore = Math.max(bestExampleScore, overlapScore);
        }
        return bestExampleScore;
    }

    private Set<String> significantWords(String text) {
        return Arrays.stream(text.split("\\W+"))
                .filter(word -> word.length() > 3)
                .collect(Collectors.toSet());
    }

    private List<String> readTextArray(JsonNode node, String fieldName) {
        List<String> values = new ArrayList<>();
        if (node.has(fieldName) && node.get(fieldName).isArray()) {
            node.get(fieldName).forEach(item -> values.add(item.asText().toLowerCase()));
        }
        return values;
    }

    private record KnowledgeEntry(List<String> keywords, List<String> examples, String answer) {
    }
}
