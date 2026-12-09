package com.nexus.backend.ml;

import com.nexus.backend.engine.url.model.UrlFeatures;
import com.nexus.backend.ml.client.MlRiskClient;
import com.nexus.backend.ml.model.MlRiskFeatures;
import com.nexus.backend.ml.model.MlRiskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service orchestrating ML-based Risk Intelligence evaluation.
 * Converts extracted URL features into numeric feature vectors and queries the ML microservice.
 * Guarantees zero application crash on ML unavailability (Non-blocking enrichment layer).
 */
@Service
public class MlRiskService {

    private static final Logger logger = LoggerFactory.getLogger(MlRiskService.class);

    private final MlRiskClient mlRiskClient;
    private final MlFeatureMapper featureMapper;

    public MlRiskService(MlRiskClient mlRiskClient, MlFeatureMapper featureMapper) {
        this.mlRiskClient = mlRiskClient;
        this.featureMapper = featureMapper != null ? featureMapper : new MlFeatureMapper();
    }

    /**
     * Evaluates ML risk probability on extracted URL features.
     * Treats input purely as passive metrics.
     */
    public MlRiskResult evaluateUrl(UrlFeatures features) {
        if (features == null || features.isMalformed()) {
            return MlRiskResult.disabled("Cannot evaluate ML risk on malformed or empty features.");
        }

        if (!mlRiskClient.isConfigured()) {
            return MlRiskResult.disabled("ML Risk Intelligence layer is disabled.");
        }

        try {
            MlRiskFeatures mappedFeatures = featureMapper.map(features);
            return mlRiskClient.predictRisk(mappedFeatures);
        } catch (Exception e) {
            logger.warn("ML Risk evaluation failed: {}", e.getMessage());
            return MlRiskResult.error("Failed to evaluate ML risk (" + e.getClass().getSimpleName() + ").");
        }
    }
}
