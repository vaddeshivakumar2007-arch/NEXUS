package com.nexus.backend.password.model;

import java.util.Collections;
import java.util.List;

/**
 * Structural and behavioral characteristics extracted from a password during evaluation.
 * Kept entirely in-memory and discarded post-analysis.
 */
public class PasswordFeatures {

    private final int length;
    private final int uppercaseCount;
    private final int lowercaseCount;
    private final int digitCount;
    private final int specialCharCount;
    private final int uniqueCharCount;
    private final int distinctCharacterTypesCount;
    private final List<String> repeatedSequences;
    private final List<String> sequentialPatterns;
    private final List<String> matchedCommonPatterns;
    private final List<String> detectedSubstitutions;
    private final List<String> personalInfoMatches;
    private final String normalizedLeetspeak;

    public PasswordFeatures(int length,
                            int uppercaseCount,
                            int lowercaseCount,
                            int digitCount,
                            int specialCharCount,
                            int uniqueCharCount,
                            int distinctCharacterTypesCount,
                            List<String> repeatedSequences,
                            List<String> sequentialPatterns,
                            List<String> matchedCommonPatterns,
                            List<String> detectedSubstitutions,
                            List<String> personalInfoMatches,
                            String normalizedLeetspeak) {
        this.length = length;
        this.uppercaseCount = uppercaseCount;
        this.lowercaseCount = lowercaseCount;
        this.digitCount = digitCount;
        this.specialCharCount = specialCharCount;
        this.uniqueCharCount = uniqueCharCount;
        this.distinctCharacterTypesCount = distinctCharacterTypesCount;
        this.repeatedSequences = repeatedSequences != null ? List.copyOf(repeatedSequences) : Collections.emptyList();
        this.sequentialPatterns = sequentialPatterns != null ? List.copyOf(sequentialPatterns) : Collections.emptyList();
        this.matchedCommonPatterns = matchedCommonPatterns != null ? List.copyOf(matchedCommonPatterns) : Collections.emptyList();
        this.detectedSubstitutions = detectedSubstitutions != null ? List.copyOf(detectedSubstitutions) : Collections.emptyList();
        this.personalInfoMatches = personalInfoMatches != null ? List.copyOf(personalInfoMatches) : Collections.emptyList();
        this.normalizedLeetspeak = normalizedLeetspeak;
    }

    public int getLength() {
        return length;
    }

    public int getUppercaseCount() {
        return uppercaseCount;
    }

    public int getLowercaseCount() {
        return lowercaseCount;
    }

    public int getDigitCount() {
        return digitCount;
    }

    public int getSpecialCharCount() {
        return specialCharCount;
    }

    public int getUniqueCharCount() {
        return uniqueCharCount;
    }

    public int getDistinctCharacterTypesCount() {
        return distinctCharacterTypesCount;
    }

    public List<String> getRepeatedSequences() {
        return repeatedSequences;
    }

    public List<String> getSequentialPatterns() {
        return sequentialPatterns;
    }

    public List<String> getMatchedCommonPatterns() {
        return matchedCommonPatterns;
    }

    public List<String> getDetectedSubstitutions() {
        return detectedSubstitutions;
    }

    public List<String> getPersonalInfoMatches() {
        return personalInfoMatches;
    }

    public String getNormalizedLeetspeak() {
        return normalizedLeetspeak;
    }

    public boolean hasUppercase() {
        return uppercaseCount > 0;
    }

    public boolean hasLowercase() {
        return lowercaseCount > 0;
    }

    public boolean hasDigits() {
        return digitCount > 0;
    }

    public boolean hasSpecialChars() {
        return specialCharCount > 0;
    }
}
