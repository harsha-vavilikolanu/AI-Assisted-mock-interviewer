package com.aimock.ai;

import com.aimock.model.InterviewSession;

public interface AIProvider {
    String firstQuestion(String role, String resumeText);
    String nextQuestion(InterviewSession session, String lastAnswer);
    AnalysisResult analyze(InterviewSession session, String transcript);

    record AnalysisResult(int score, String strengths, String improvements) {}
}
