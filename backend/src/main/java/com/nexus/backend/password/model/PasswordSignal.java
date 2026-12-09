package com.nexus.backend.password.model;

/**
 * Represents a granular, explainable cybersecurity signal produced during password evaluation.
 */
public class PasswordSignal {

    private final PasswordCategory category;
    private final PasswordSeverity severity;
    private final int scoreImpact;
    private final String explanation;

    public PasswordSignal(PasswordCategory category, PasswordSeverity severity, int scoreImpact, String explanation) {
        this.category = category;
        this.severity = severity;
        this.scoreImpact = scoreImpact;
        this.explanation = explanation;
    }

    public PasswordCategory getCategory() {
        return category;
    }

    public PasswordSeverity getSeverity() {
        return severity;
    }

    public int getScoreImpact() {
        return scoreImpact;
    }

    public String getExplanation() {
        return explanation;
    }

    @Override
    public String toString() {
        return "PasswordSignal{" +
                "category=" + category +
                ", severity=" + severity +
                ", scoreImpact=" + scoreImpact +
                ", explanation='" + explanation + '\'' +
                '}';
    }
}
