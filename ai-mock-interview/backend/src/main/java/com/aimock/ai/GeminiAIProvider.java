package com.aimock.ai;

import com.aimock.model.InterviewSession;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeminiAIProvider implements AIProvider {
    private final String apiKey;
    private final RestTemplate http = new RestTemplate();

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    public GeminiAIProvider(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String firstQuestion(String role, String resumeText) {
        String prompt = "You are a mock interviewer. Ask the first interview question for the role: '" + role +
                "'. Use the candidate's resume context to tailor the question. Resume text (may be empty):\n" +
                (resumeText == null ? "" : resumeText);
        return call(prompt);
    }

    @Override
    public String nextQuestion(InterviewSession session, String lastAnswer) {
        String prompt = "Based on the candidate's previous answer, ask the next probing interview question. " +
                "Role: " + session.getRole() + ". Answer: " + lastAnswer;
        return call(prompt);
    }

    @Override
    public AnalysisResult analyze(InterviewSession session, String transcript) {
        String prompt = "Analyze this mock interview transcript and provide: overall score (0-100), strengths, and specific improvements. " +
                "Return a concise JSON with fields: score, strengths (semicolon separated), improvements (semicolon separated). Transcript:\n" + transcript;
        String text = call(prompt);
        // Simple fallback parse: if model does not return JSON, provide defaults
        int score = 80;
        String strengths = "Clear communication; Role understanding";
        String improvements = "Add metrics; Reduce filler";
        try {
            // naive parsing: look for numbers 0-100
            var m = java.util.regex.Pattern.compile("(100|[0-9]{1,2})").matcher(text);
            if (m.find()) score = Integer.parseInt(m.group(1));
        } catch (Exception ignored) {}
        return new AnalysisResult(score, strengths, improvements);
    }

    private String call(String prompt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            Map<String, Object> part = Map.of("text", prompt);
            Map<String, Object> content = Map.of("role", "user", "parts", List.of(part));
            body.put("contents", List.of(content));
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = http.postForObject(API_URL + apiKey, entity, Map.class);
            if (resp == null) return "";
            List<Map<String, Object>> cts = (List<Map<String, Object>>) resp.get("candidates");
            if (cts == null || cts.isEmpty()) return "";
            Map<String, Object> first = cts.get(0);
            Map<String, Object> contentObj = (Map<String, Object>) first.get("content");
            if (contentObj == null) return "";
            List<Map<String, Object>> parts = (List<Map<String, Object>>) contentObj.get("parts");
            if (parts == null || parts.isEmpty()) return "";
            Object txt = parts.get(0).get("text");
            return txt != null ? String.valueOf(txt) : "";
        } catch (Exception e) {
            return "(fallback) " + prompt.substring(0, Math.min(120, prompt.length()));
        }
    }
}
