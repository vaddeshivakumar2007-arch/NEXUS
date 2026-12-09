package com.nexus.backend.service;

import com.nexus.backend.dto.UrlAnalysisRequest;
import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.engine.url.UrlRiskEngine;
import org.springframework.stereotype.Service;

@Service
public class UrlRiskAnalyzerService {

    private final UrlRiskEngine urlRiskEngine;

    // Constructor-based Dependency Injection
    public UrlRiskAnalyzerService(UrlRiskEngine urlRiskEngine) {
        this.urlRiskEngine = urlRiskEngine;
    }

    /**
     * Delegates URL analysis to the modular, extensible UrlRiskEngine.
     */
    public UrlAnalysisResponse analyzeUrl(UrlAnalysisRequest request) {
        return urlRiskEngine.analyze(request.getUrl());
    }
}
