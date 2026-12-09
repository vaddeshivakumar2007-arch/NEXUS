package com.nexus.backend.password.dto;

import com.nexus.backend.password.model.PasswordCategory;
import com.nexus.backend.password.model.PasswordSeverity;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Granular response DTO detailing an identified password characteristic or vulnerability signal.
 */
@Schema(description = "Individual password vulnerability or strength indicator")
public class PasswordSignalResponse {

    @Schema(description = "Category of evaluated signal (LENGTH, ENTROPY, CHARACTER_DIVERSITY, PATTERNS, DICTIONARY, BREACH)", example = "ENTROPY")
    private PasswordCategory category;

    @Schema(description = "Severity impact of signal (INFO, WARNING, CRITICAL)", example = "INFO")
    private PasswordSeverity severity;

    @Schema(description = "Numeric score modification applied to total strength score (-50 to +50)", example = "20")
    private int scoreImpact;

    @Schema(description = "Explainable description of the signal evaluation", example = "Password exhibits strong Shannon information entropy (64.2 bits).")
    private String explanation;

    public PasswordSignalResponse() {
    }

    public PasswordSignalResponse(PasswordCategory category, PasswordSeverity severity, int scoreImpact, String explanation) {
        this.category = category;
        this.severity = severity;
        this.scoreImpact = scoreImpact;
        this.explanation = explanation;
    }

    public PasswordCategory getCategory() {
        return category;
    }

    public void setCategory(PasswordCategory category) {
        this.category = category;
    }

    public PasswordSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(PasswordSeverity severity) {
        this.severity = severity;
    }

    public int getScoreImpact() {
        return scoreImpact;
    }

    public void setScoreImpact(int scoreImpact) {
        this.scoreImpact = scoreImpact;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
