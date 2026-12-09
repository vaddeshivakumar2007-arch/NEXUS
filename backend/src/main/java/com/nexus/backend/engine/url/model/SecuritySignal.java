package com.nexus.backend.engine.url.model;

public class SecuritySignal {

    private String name;
    private String category;
    private SignalSeverity severity;
    private int scoreContribution;
    private String explanation;

    public SecuritySignal() {
    }

    public SecuritySignal(String name, String category, SignalSeverity severity, int scoreContribution, String explanation) {
        this.name = name;
        this.category = category;
        this.severity = severity;
        this.scoreContribution = scoreContribution;
        this.explanation = explanation;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public SignalSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(SignalSeverity severity) {
        this.severity = severity;
    }

    public int getScoreContribution() {
        return scoreContribution;
    }

    public void setScoreContribution(int scoreContribution) {
        this.scoreContribution = scoreContribution;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
