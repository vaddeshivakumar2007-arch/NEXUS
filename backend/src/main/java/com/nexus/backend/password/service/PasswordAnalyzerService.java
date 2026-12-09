package com.nexus.backend.password.service;

import com.nexus.backend.entity.User;
import com.nexus.backend.exception.BadRequestException;
import com.nexus.backend.password.dto.PasswordAnalysisResponse;
import com.nexus.backend.password.engine.PasswordAnalysisEngine;
import com.nexus.backend.password.model.UserSecurityContext;
import com.nexus.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service managing password security evaluation workflows.
 * Guarantees zero-retention privacy: passwords are never logged, cached, or persisted to database.
 */
@Service
public class PasswordAnalyzerService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordAnalyzerService.class);

    private final PasswordAnalysisEngine analysisEngine;
    private final UserRepository userRepository;

    public PasswordAnalyzerService(PasswordAnalysisEngine analysisEngine, UserRepository userRepository) {
        this.analysisEngine = analysisEngine;
        this.userRepository = userRepository;
    }

    /**
     * Analyzes password security against rule-based heuristic threat detection.
     *
     * @param rawPassword raw password string submitted by authenticated user
     * @param userEmail   email of the authenticated principal (from JWT)
     * @return explainable security evaluation
     */
    public PasswordAnalysisResponse analyzePassword(String rawPassword, String userEmail) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new BadRequestException("Password cannot be empty or blank.");
        }

        if (rawPassword.length() > 256) {
            throw new BadRequestException("Password exceeds maximum allowable length of 256 characters.");
        }

        // Build contextual security profile to detect personal information reuse
        UserSecurityContext userContext;
        if (userEmail != null && !userEmail.isBlank() && !"anonymousUser".equalsIgnoreCase(userEmail)) {
            Optional<User> userOptional = userRepository.findByEmail(userEmail);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                userContext = new UserSecurityContext(user.getUsername(), user.getEmail());
            } else {
                userContext = new UserSecurityContext(null, userEmail);
            }
        } else {
            userContext = UserSecurityContext.anonymous();
        }

        // Security logging: log strictly user identifier metadata, never the password itself
        logger.debug("Executing password security analysis for user: {}", userEmail);

        return analysisEngine.analyze(rawPassword, userContext);
    }
}
