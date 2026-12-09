package com.nexus.backend.password.model;

/**
 * Standardized password strength tiers based on deterministic 0-100 scoring.
 */
public enum PasswordStrengthLevel {
    VERY_WEAK,
    WEAK,
    MODERATE,
    STRONG,
    VERY_STRONG;

    /**
     * Maps an integer score (0-100) to its corresponding PasswordStrengthLevel.
     */
    public static PasswordStrengthLevel fromScore(int score) {
        if (score < 30) {
            return VERY_WEAK;
        } else if (score < 50) {
            return WEAK;
        } else if (score < 70) {
            return MODERATE;
        } else if (score < 85) {
            return STRONG;
        } else {
            return VERY_STRONG;
        }
    }
}
