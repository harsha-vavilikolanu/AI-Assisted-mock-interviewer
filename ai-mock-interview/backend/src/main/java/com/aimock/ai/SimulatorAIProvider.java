package com.aimock.ai;

import com.aimock.model.InterviewSession;

import java.util.Random;

public class SimulatorAIProvider implements AIProvider {
    private final Random rnd = new Random();

    @Override
    public String firstQuestion(String role, String resumeText) {
        String hook = resumeText != null && resumeText.length() > 50 ? resumeText.substring(0, 50) : "your background";
        return "Tell me about a project relevant to " + role + ", focusing on " + hook + ".";
    }

    @Override
    public String nextQuestion(InterviewSession session, String lastAnswer) {
        String focus = (lastAnswer != null && lastAnswer.length() > 0) ? lastAnswer.split(" ")[0] : session.getRole();
        return "Can you provide a concrete example with metrics about " + focus + "?";
    }

    @Override
    public AnalysisResult analyze(InterviewSession session, String transcript) {
        int score = 60 + rnd.nextInt(41); // 60-100
        String strengths = "Clear structure; Relevant examples; Role understanding";
        String improvements = "Add quantitative impact; Reduce filler words; Clarify trade-offs";
        return new AnalysisResult(score, strengths, improvements);
    }
}
