package com.aimock.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.List;
import com.aimock.repository.InterviewSessionRepository;
import com.aimock.model.InterviewSession;

@RestController
@RequestMapping("/api/report")
public class ReportController {
    private final InterviewSessionRepository sessionRepository;

    public ReportController(InterviewSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getReport(@RequestParam String sessionId) {
        Long id = Long.valueOf(sessionId);
        InterviewSession s = sessionRepository.findById(id).orElseThrow();
        List<String> strengths = s.getStrengths() != null ? List.of(s.getStrengths().split("; ")) : List.of();
        List<String> improvements = s.getImprovements() != null ? List.of(s.getImprovements().split("; ")) : List.of();
        return ResponseEntity.ok(Map.of(
                "sessionId", s.getId(),
                "score", s.getOverallScore(),
                "strengths", strengths,
                "improvements", improvements
        ));
    }
}
