package com.aimock.service;

import com.aimock.ai.AIProvider;
import com.aimock.model.InterviewSession;
import com.aimock.model.InterviewTurn;
import com.aimock.model.Resume;
import com.aimock.repository.InterviewSessionRepository;
import com.aimock.repository.InterviewTurnRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class InterviewService {
    private final InterviewSessionRepository sessionRepo;
    private final InterviewTurnRepository turnRepo;
    private final AIProvider ai;

    public InterviewService(InterviewSessionRepository sessionRepo, InterviewTurnRepository turnRepo, AIProvider ai) {
        this.sessionRepo = sessionRepo;
        this.turnRepo = turnRepo;
        this.ai = ai;
    }

    @Transactional
    public InterviewSession start(String candidateName, String role, Resume resume) {
        InterviewSession s = new InterviewSession();
        s.setCandidateName(candidateName);
        s.setRole(role);
        s.setResume(resume);
        return sessionRepo.save(s);
    }

    public String firstQuestion(InterviewSession session) {
        return ai.firstQuestion(session.getRole(), session.getResume() != null ? session.getResume().getText() : null);
    }

    @Transactional
    public String recordAnswerAndNextQuestion(Long sessionId, String question, String answer) {
        InterviewSession s = sessionRepo.findById(sessionId).orElseThrow();
        InterviewTurn t = new InterviewTurn();
        t.setSession(s);
        t.setQuestion(question);
        t.setAnswer(answer);
        t.setAnsweredAt(Instant.now());
        turnRepo.save(t);
        return ai.nextQuestion(s, answer);
    }

    @Transactional
    public InterviewSession finish(Long sessionId) {
        InterviewSession s = sessionRepo.findById(sessionId).orElseThrow();
        List<InterviewTurn> turns = turnRepo.findBySessionOrderByIdAsc(s);
        StringBuilder transcript = new StringBuilder();
        for (InterviewTurn t : turns) {
            transcript.append("Q: ").append(t.getQuestion()).append("\nA: ").append(t.getAnswer()).append("\n");
        }
        var result = ai.analyze(s, transcript.toString());
        s.setOverallScore(result.score());
        s.setStrengths(result.strengths());
        s.setImprovements(result.improvements());
        s.setEndedAt(Instant.now());
        return sessionRepo.save(s);
    }
}
