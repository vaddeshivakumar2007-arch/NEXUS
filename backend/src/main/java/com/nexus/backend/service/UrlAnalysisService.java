package com.nexus.backend.service;

import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.dto.UrlAnalysisRequest;
import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.entity.UrlAnalysis;
import com.nexus.backend.entity.User;
import com.nexus.backend.exception.BadRequestException;
import com.nexus.backend.exception.ResourceNotFoundException;
import com.nexus.backend.exception.UnauthorizedException;
import com.nexus.backend.repository.UrlAnalysisRepository;
import com.nexus.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UrlAnalysisService {

    private final UrlAnalysisRepository urlAnalysisRepository;
    private final UserRepository userRepository;
    private final UrlRiskAnalyzerService urlRiskAnalyzerService;

    // Constructor-based Dependency Injection
    public UrlAnalysisService(
            UrlAnalysisRepository urlAnalysisRepository,
            UserRepository userRepository,
            UrlRiskAnalyzerService urlRiskAnalyzerService) {
        this.urlAnalysisRepository = urlAnalysisRepository;
        this.userRepository = userRepository;
        this.urlRiskAnalyzerService = urlRiskAnalyzerService;
    }

    /**
     * Executes risk analysis on a URL, links the result to the authenticated user, and persists to MySQL.
     */
    public UrlAnalysisResponse analyzeAndSave(UrlAnalysisRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        // 1. Execute deterministic heuristic security analysis
        UrlAnalysisResponse analysisResult = urlRiskAnalyzerService.analyzeUrl(request);

        // 2. Map analysis results into JPA Entity associated with the authenticated User
        UrlAnalysis entity = new UrlAnalysis(
                analysisResult.getUrl(),
                analysisResult.getRiskScore(),
                analysisResult.getRiskLevel(),
                analysisResult.getReasons(),
                analysisResult.getRecommendation(),
                user
        );

        // 3. Persist into MySQL
        UrlAnalysis savedEntity = urlAnalysisRepository.save(entity);

        // 4. Return response with the generated record ID
        analysisResult.setId(savedEntity.getId());
        analysisResult.setAnalyzedAt(savedEntity.getAnalyzedAt());

        return analysisResult;
    }

    /**
     * Retrieves a paginated history of URL analyses strictly belonging to the authenticated user.
     */
    public PageResponse<UrlAnalysisResponse> getUserHistory(String userEmail, int page, int size) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        // Defensive validation against negative pagination parameters
        if (page < 0) {
            throw new BadRequestException("Page index must not be less than zero.");
        }
        if (size < 1) {
            throw new BadRequestException("Page size must not be less than one.");
        }

        // Cap page size to prevent denial of service (max 50)
        int safeSize = Math.min(size, 50);

        Pageable pageable = PageRequest.of(page, safeSize);
        Page<UrlAnalysis> pageResult = urlAnalysisRepository.findByUserOrderByAnalyzedAtDesc(user, pageable);

        List<UrlAnalysisResponse> dtos = pageResult.getContent().stream()
                .map(this::mapToResponse)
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
     * Throws ResourceNotFoundException (404) if record is missing or belongs to another tenant.
     */
    public UrlAnalysisResponse getAnalysisById(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user profile not found."));

        // Strict Tenant Isolation: Only returns the record if ID matches AND user matches
        UrlAnalysis analysis = urlAnalysisRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis record not found."));

        return mapToResponse(analysis);
    }

    private UrlAnalysisResponse mapToResponse(UrlAnalysis entity) {
        return new UrlAnalysisResponse(
                entity.getId(),
                entity.getUrl(),
                entity.getRiskScore(),
                entity.getRiskLevel(),
                entity.getReasons(),
                entity.getRecommendation(),
                entity.getAnalyzedAt()
        );
    }
}
