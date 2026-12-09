package com.nexus.backend.ml;

import com.nexus.backend.ml.client.HttpMlRiskClient;
import com.nexus.backend.ml.model.MlRiskFeatures;
import com.nexus.backend.ml.model.MlRiskResult;
import com.nexus.backend.ml.model.MlRiskStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HttpMlRiskClientTest {

    @Test
    @DisplayName("1. Client configuration status respects enabled property")
    void testIsConfigured() {
        HttpMlRiskClient enabledClient = new HttpMlRiskClient(true, "http://localhost:5000", 2000, null);
        HttpMlRiskClient disabledClient = new HttpMlRiskClient(false, "http://localhost:5000", 2000, null);

        assertTrue(enabledClient.isConfigured());
        assertFalse(disabledClient.isConfigured());
    }

    @Test
    @DisplayName("2. When disabled, predictRisk returns DISABLED status without network call")
    void testDisabledClientReturnsDisabledResult() {
        HttpMlRiskClient client = new HttpMlRiskClient(false, "http://localhost:5000", 2000, null);
        MlRiskFeatures features = new MlRiskFeatures();

        MlRiskResult result = client.predictRisk(features);

        assertNotNull(result);
        assertEquals(MlRiskStatus.DISABLED, result.getStatus());
        assertFalse(result.isAvailable());
    }

    @Test
    @DisplayName("3. When passed null features, returns clean ERROR status without crashing")
    void testNullFeaturesReturnsError() {
        HttpMlRiskClient client = new HttpMlRiskClient(true, "http://localhost:5000", 2000, null);

        MlRiskResult result = client.predictRisk(null);

        assertNotNull(result);
        assertEquals(MlRiskStatus.ERROR, result.getStatus());
        assertFalse(result.isAvailable());
    }

    @Test
    @DisplayName("4. Network connection failure or timeout returns clean TIMEOUT/UNAVAILABLE status")
    void testUnreachableServiceHandlesError() {
        // Points to an unused port to simulate unreachable microservice
        HttpMlRiskClient client = new HttpMlRiskClient(true, "http://127.0.0.1:59999", 500, null);
        MlRiskFeatures features = new MlRiskFeatures();
        features.setUrlLength(30);

        MlRiskResult result = client.predictRisk(features);

        assertNotNull(result);
        assertFalse(result.isAvailable());
        assertTrue(result.getStatus() == MlRiskStatus.TIMEOUT || result.getStatus() == MlRiskStatus.UNAVAILABLE || result.getStatus() == MlRiskStatus.ERROR);
    }
}
