package com.nexus.backend.password.rule;

import com.nexus.backend.password.model.PasswordFeatures;
import com.nexus.backend.password.model.PasswordSignal;
import com.nexus.backend.password.model.UserSecurityContext;

import java.util.List;

/**
 * Contract for modular, rule-based password security evaluation.
 */
public interface PasswordSecurityRule {

    /**
     * Evaluates a specific cybersecurity aspect of the password.
     *
     * @param password    the raw password (in-memory only)
     * @param features    structural features extracted from the password
     * @param userContext transient security context of the authenticated user
     * @return a list of identified signals, or an empty list if no weaknesses/observations are triggered
     */
    List<PasswordSignal> evaluate(String password, PasswordFeatures features, UserSecurityContext userContext);
}
