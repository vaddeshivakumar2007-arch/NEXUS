package com.nexus.backend.ml;

import com.nexus.backend.engine.url.model.UrlFeatures;
import com.nexus.backend.ml.client.MlRiskClient;
import com.nexus.backend.ml.model.MlRiskFeatures;
import com.nexus.backend.ml.model.MlRiskResult;
import com.nexus.backend.ml.model.MlRiskStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MlRiskServiceTest {

    @Test
    @DisplayName("1. When ML is disabled, returns clean disabled result")
    void testDisabledMlService() {
        MlRiskClient disabledClient = new MlRiskClient() {
            @Override
            public MlRiskResult predictRisk(MlRiskFeatures features) {
                return MlRiskResult.disabled("Disabled");
            }
            @Override
            public boolean isConfigured() {
                return false;
            }
        };

        MlRiskService service = new MlRiskService(disabledClient, new MlFeatureMapper());
        UrlFeatures features = new UrlFeatures();
        features.setRawUrl("https://example.com");

        MlRiskResult result = service.evaluateUrl(features);

        assertNotNull(result);
        assertEquals(MlRiskStatus.DISABLED, result.getStatus());
        assertFalse(result.isAvailable());
    }

    @Test
    @DisplayName("2. When features are malformed or null, skips ML evaluation safely")
    void testMalformedFeaturesHandledSafely() {
        MlRiskClient activeClient = new MlRiskClient() {
            @Override
            public MlRiskResult predictRisk(MlRiskFeatures features) {
                return MlRiskResult.available("model-v1", "1.0", 0.9, "HIGH_RISK", "HIGH", List.of(), "msg");
            }
            @Override
            public boolean isConfigured() {
                return true;
            }
        };

        MlRiskService service = new MlRiskService(activeClient, new MlFeatureMapper());
        UrlFeatures malformed = new UrlFeatures();
        malformed.setMalformed(true);

        MlRiskResult resultNull = service.evaluateUrl(null);
        MlRiskResult resultMalformed = service.evaluateUrl(malformed);

        assertFalse(resultNull.isAvailable());
        assertFalse(resultMalformed.isAvailable());
    }

    @Test
    @DisplayName("3. When active ML client returns prediction, correctly maps and returns available result")
    void testActiveMlPrediction() {
        MlRiskClient mockClient = new MlRiskClient() {
            @Override
            public MlRiskResult predictRisk(MlRiskFeatures features) {
                return MlRiskResult.available(
                        "nexus-url-rf-v1.0.0",
                        "1.0",
                        0.88,
                        "HIGH_RISK",
                        "HIGH",
                        List.of("is_ip_address", "suspicious_keyword_count"),
                        "High phishing risk"
                );
            }
            @Override
            public boolean isConfigured() {
                return true;
            }
        };

        MlRiskService service = new MlRiskService(mockClient, new MlFeatureMapper());
        UrlFeatures features = new UrlFeatures();
        features.setRawUrl("http://192.168.1.1/login");

        MlRiskResult result = service.evaluateUrl(features);

        assertNotNull(result);
        assertTrue(result.isAvailable());
        assertEquals(MlRiskStatus.AVAILABLE, result.getStatus());
        assertEquals(0.88, result.getRiskProbability());
        assertEquals("HIGH_RISK", result.getClassification());
        assertEquals("HIGH", result.getConfidence());
        assertEquals(2, result.getContributingFeatures().size());
    }

    @Test
    @DisplayName("4. When ML client throws unexpected error, catches and returns safe ERROR result")
    void testClientExceptionHandling() {
        MlRiskClient crashingClient = new MlRiskClient() {
            @Override
            public MlRiskResult predictRisk(MlRiskFeatures features) {
                throw new RuntimeException("Unexpected socket failure");
            }
            @Override
            public boolean isConfigured() {
                return true;
            }
        };

        MlRiskService service = new MlRiskService(crashingClient, new MlFeatureMapper());
        UrlFeatures features = new UrlFeatures();
        features.setRawUrl("https://example.com");

        MlRiskResult result = service.evaluateUrl(features);

        assertNotNull(result);
        assertFalse(result.isAvailable());
        assertEquals(MlRiskStatus.ERROR, result.getStatus());
    }
}
