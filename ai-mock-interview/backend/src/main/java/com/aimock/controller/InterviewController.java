package com.aimock.controller;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import com.aimock.model.InterviewSession;
import com.aimock.model.Resume;
import com.aimock.service.InterviewService;
import com.aimock.service.ResumeService;

@RestController
@RequestMapping("/api/interview")
@Validated
public class InterviewController {
    private final InterviewService interviewService;
    private final ResumeService resumeService;

    public InterviewController(InterviewService interviewService, ResumeService resumeService) {
        this.interviewService = interviewService;
        this.resumeService = resumeService;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> start(
            @RequestParam @NotBlank String role,
            @RequestParam @NotBlank String candidateName,
            @RequestParam(required = false) String resumeId
    ) {
        Resume resume = null;
        if (resumeId != null && !resumeId.isBlank()) {
            try { resume = resumeService.get(Long.parseLong(resumeId)); } catch (NumberFormatException ignored) {}
        }
        InterviewSession s = interviewService.start(candidateName, role, resume);
        String firstQ = interviewService.firstQuestion(s);
        return ResponseEntity.ok(Map.of(
                "sessionId", s.getId(),
                "firstQuestion", firstQ
        ));
    }

    @PostMapping("/next-question")
    public ResponseEntity<Map<String, Object>> nextQuestion(@RequestBody Map<String, Object> payload) {
        Long sessionId = Long.valueOf(String.valueOf(payload.get("sessionId")));
        String lastAnswer = (String) payload.getOrDefault("answer", "");
        String lastQuestion = (String) payload.getOrDefault("question", "");
        String next = interviewService.recordAnswerAndNextQuestion(sessionId, lastQuestion, lastAnswer);
        return ResponseEntity.ok(Map.of(
                "question", next,
                "hints", List.of("Give a concrete example", "Mention impact and metrics")
        ));
    }

    @PostMapping("/finish")
    public ResponseEntity<Map<String, Object>> finish(@RequestParam Long sessionId) {
        InterviewSession s = interviewService.finish(sessionId);
        return ResponseEntity.ok(Map.of(
                "sessionId", s.getId(),
                "score", s.getOverallScore(),
                "strengths", s.getStrengths(),
                "improvements", s.getImprovements()
        ));
    }
}
