package com.nexus.backend.password.model;

/**
 * Categorizes the specific cybersecurity domain of a password evaluation signal.
 */
public enum PasswordCategory {
    LENGTH,
    CHARACTER_DIVERSITY,
    REPETITION,
    SEQUENCE,
    COMMON_PATTERN,
    PREDICTABILITY,
    PERSONAL_INFORMATION
}
