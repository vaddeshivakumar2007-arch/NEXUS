package com.nexus.backend.password.model;

/**
 * Indicates the security impact and severity of an identified password characteristic.
 */
public enum PasswordSeverity {
    INFO,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
