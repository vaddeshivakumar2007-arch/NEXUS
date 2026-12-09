package com.nexus.backend.phishing.model;

import com.nexus.backend.engine.url.model.SignalSeverity;

public class PhishingSignal {

    private String ruleName;
    private SignalCategory category;
    private SignalSeverity severity;
    private int score;
    private String explanation;

    public PhishingSignal() {
    }

    public PhishingSignal(String ruleName, SignalCategory category, SignalSeverity severity, int score, String explanation) {
        this.ruleName = ruleName;
        this.category = category;
        this.severity = severity;
        this.score = score;
        this.explanation = explanation;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public SignalCategory getCategory() {
        return category;
    }

    public void setCategory(SignalCategory category) {
        this.category = category;
    }

    public SignalSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(SignalSeverity severity) {
        this.severity = severity;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
