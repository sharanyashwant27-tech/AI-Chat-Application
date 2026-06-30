package com.aichat.application.service;

import org.springframework.stereotype.Service;

@Service
public class GeneralFallbackService {

    public String answer(String question) {
        String normalized = question.toLowerCase().trim();

        if (isGreeting(normalized)) {
            return "Hello! I'm your AI Chat assistant. I can help with programming, science, history, "
                    + "technology, career advice, study tips, health & wellness (general info only), "
                    + "daily life questions, and much more.\n\n"
                    + "Try asking: \"What is machine learning?\" or \"How do I learn Java programming?\"";
        }

        if (normalized.contains("thank")) {
            return "You're welcome! Feel free to ask me anything else — I'm here to help on any topic.";
        }

        if (normalized.startsWith("how to") || normalized.startsWith("how do i") || normalized.startsWith("how can i")) {
            return buildHowToResponse(question);
        }

        if (normalized.startsWith("why ") || normalized.startsWith("why do ") || normalized.startsWith("why is ")) {
            return "That's a great \"why\" question about: \"" + question + "\"\n\n"
                    + "In general, questions like this are best answered by breaking the topic into causes, "
                    + "context, and real-world examples. I searched my knowledge sources but couldn't find "
                    + "a precise match.\n\n"
                    + "Try rephrasing with more detail, e.g. \"What is [topic]?\" or \"Explain [topic] in simple terms.\"";
        }

        if (normalized.contains("difference between") || normalized.contains(" vs ") || normalized.contains(" versus ")) {
            return "Comparing concepts is a common question! For \"" + question + "\", a good answer usually covers:\n"
                    + "1. Definition of each term\n"
                    + "2. Key differences\n"
                    + "3. When to use each\n\n"
                    + "Try asking: \"What is [term A]?\" and \"What is [term B]?\" separately for detailed explanations.";
        }

        if (isHealthRelated(normalized)) {
            return "I can share general wellness information, but I'm not a doctor and this isn't medical advice.\n\n"
                    + "For \"" + question + "\" — please consult a qualified healthcare professional for "
                    + "personal medical guidance.\n\n"
                    + "I can help with general topics like nutrition basics, exercise benefits, or sleep hygiene "
                    + "if you'd like to rephrase your question.";
        }

        return "I understand you're asking about: \"" + question + "\"\n\n"
                + "I tried my built-in knowledge and online sources but couldn't find a specific answer. "
                + "Here are ways to get better results:\n\n"
                + "• Ask \"What is [topic]?\" or \"Explain [topic]\"\n"
                + "• Be more specific, e.g. \"What is photosynthesis?\" instead of just \"science\"\n\n"
                + "I can help with programming, science, technology, history, geography, career, "
                + "education, business, creative writing, and everyday questions. Just ask!";
    }

    private String buildHowToResponse(String question) {
        return "Here's a general approach for: \"" + question + "\"\n\n"
                + "1. **Define your goal** — What exactly do you want to achieve?\n"
                + "2. **Research** — Look for trusted tutorials, docs, or guides on the topic\n"
                + "3. **Start small** — Break it into steps and practice one at a time\n"
                + "4. **Iterate** — Learn from mistakes and refine your approach\n"
                + "5. **Ask for help** — Communities like Stack Overflow, Reddit, or forums can assist\n\n"
                + "I can give a more targeted answer if you share more specifics.";
    }

    private boolean isGreeting(String normalized) {
        return normalized.matches("^(hi|hello|hey|good morning|good afternoon|good evening|greetings)[!.?\\s]*.*")
                || normalized.equals("hi")
                || normalized.equals("hello");
    }

    private boolean isHealthRelated(String normalized) {
        return normalized.contains("symptom")
                || normalized.contains("disease")
                || normalized.contains("medicine")
                || normalized.contains("diagnos")
                || normalized.contains("cure for")
                || normalized.contains("treatment for");
    }
}
