package com.nexus.backend.phishing.service;

import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.BadRequestException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.exception.UnauthorizedException;
import com.nexus.backend.phishing.dto.PhishingAnalysisRequest;
import com.nexus.backend.phishing.dto.PhishingAnalysisResponse;
import com.nexus.backend.phishing.dto.PhishingHistoryResponse;
import com.nexus.backend.phishing.engine.PhishingEngine;
import com.nexus.backend.phishing.entity.PhishingAnalysis;
import com.nexus.backend.phishing.repository.PhishingAnalysisRepository;
import com.nexus.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing phishing message risk analysis and user scan history.
 * PRIVACY GUARANTEE: Never persists original message contents, passwords, or extracted URLs to MySQL.
 */
@Service
public class PhishingAnalyzerService {

    private final PhishingEngine phishingEngine;
    private final PhishingAnalysisRepository phishingAnalysisRepository;
    private final UserRepository userRepository;

    public PhishingAnalyzerService(
            PhishingEngine phishingEngine,
            PhishingAnalysisRepository phishingAnalysisRepository,
            UserRepository userRepository) {
        this.phishingEngine = phishingEngine;
        this.phishingAnalysisRepository = phishingAnalysisRepository;
        this.userRepository = userRepository;
    }

    /**
     * Stateless message analysis (in-memory only).
     */
    public PhishingAnalysisResponse analyzeMessage(PhishingAnalysisRequest request) {
        if (request == null || request.getMessage() == null || request.getMessage().isBlank()) {
            throw new BadRequestException("Message content cannot be empty or blank.");
        }
        return phishingEngine.analyze(request.getMessage());
    }

    /**
     * Executes risk analysis, associates the safe metadata result with the authenticated user, and saves to database.
     */
    public PhishingAnalysisResponse analyzeAndSave(PhishingAnalysisRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        // 1. Perform in-memory heuristic analysis
        PhishingAnalysisResponse analysisResult = analyzeMessage(request);

        // 2. Persist ONLY safe evaluation metadata (no raw message text!)
        PhishingAnalysis entity = new PhishingAnalysis(
                user,
                analysisResult.getRiskScore(),
                analysisResult.getRiskLevel(),
                analysisResult.getReasons(),
                analysisResult.getRecommendation()
        );

        PhishingAnalysis savedEntity = phishingAnalysisRepository.save(entity);

        // 3. Attach generated record identifier to the response
        analysisResult.setId(savedEntity.getId());
        analysisResult.setAnalyzedAt(savedEntity.getAnalyzedAt());

        return analysisResult;
    }

    /**
     * Retrieves a paginated history of phishing analyses strictly belonging to the authenticated user.
     */
    public PageResponse<PhishingHistoryResponse> getUserHistory(String userEmail, int page, int size) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        if (page < 0) {
            throw new BadRequestException("Page index must not be less than zero.");
        }
        if (size < 1) {
            throw new BadRequestException("Page size must not be less than one.");
        }

        // Cap page size to defend against DoS
        int safeSize = Math.min(size, 50);

        Pageable pageable = PageRequest.of(page, safeSize);
        Page<PhishingAnalysis> pageResult = phishingAnalysisRepository.findByUserOrderByAnalyzedAtDesc(user, pageable);

        List<PhishingHistoryResponse> dtos = pageResult.getContent().stream()
                .map(this::mapToHistoryDto)
                .collect(Collectors.toList());

        return new PageResponse<>(
                dtos,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isLast()
        );
    }

    /**
     * Retrieves a single analysis record by ID only if it belongs to the authenticated user.
     * Returns 404 ResourceNotFoundException if missing or belonging to another user (Strict Tenant Isolation).
     */
    public PhishingHistoryResponse getAnalysisById(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        PhishingAnalysis entity = phishingAnalysisRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis record not found."));

        return mapToHistoryDto(entity);
    }

    private PhishingHistoryResponse mapToHistoryDto(PhishingAnalysis entity) {
        return new PhishingHistoryResponse(
                entity.getId(),
                entity.getRiskScore(),
                entity.getRiskLevel(),
                entity.getReasons(),
                entity.getRecommendation(),
                entity.getAnalyzedAt()
        );
    }
}
