package com.nexus.backend.threatintel.model;

/**
 * Normalized status of external threat intelligence lookups.
 * Enables the NEXUS local risk engine to gracefully distinguish between clean results,
 * missing indicators, rate limits, timeouts, and unconfigured states.
 */
public enum ThreatIntelStatus {
    AVAILABLE,
    NOT_FOUND,
    RATE_LIMITED,
    UNAVAILABLE,
    UNCONFIGURED,
    ERROR
}
