package com.nexus.backend.ml;

import com.nexus.backend.engine.url.UrlFeatureExtractor;
import com.nexus.backend.engine.url.model.UrlFeatures;
import com.nexus.backend.ml.model.MlRiskFeatures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MlFeatureMapperTest {

    private MlFeatureMapper mapper;
    private UrlFeatureExtractor extractor;

    @BeforeEach
    void setUp() {
        mapper = new MlFeatureMapper();
        extractor = new UrlFeatureExtractor();
    }

    @Test
    @DisplayName("1. Maps clean HTTPS URL features accurately")
    void testCleanUrlMapping() {
        String url = "https://example.com/path";
        UrlFeatures features = extractor.extractFeatures(url);
        MlRiskFeatures mapped = mapper.map(features);

        assertNotNull(mapped);
        assertEquals(url.length(), mapped.getUrlLength());
        assertEquals(1, mapped.getIsHttps());
        assertEquals(0, mapped.getIsIpAddress());
        assertEquals(0, mapped.getHasAtSymbol());
        assertEquals(0, mapped.getHasNonStandardPort());
        assertEquals(0, mapped.getSuspiciousKeywordCount());
    }

    @Test
    @DisplayName("2. Maps complex phishing URL features accurately")
    void testPhishingUrlMapping() {
        String url = "http://192.168.1.1:8080/login/verify-account?user=admin@alert.xyz";
        UrlFeatures features = extractor.extractFeatures(url);
        MlRiskFeatures mapped = mapper.map(features);

        assertNotNull(mapped);
        assertEquals(0, mapped.getIsHttps());
        assertEquals(1, mapped.getIsIpAddress());
        assertEquals(1, mapped.getHasAtSymbol());
        assertEquals(1, mapped.getHasNonStandardPort());
        assertTrue(mapped.getSuspiciousKeywordCount() >= 2);
        assertTrue(mapped.getSpecialCharCount() >= 4);
    }

    @Test
    @DisplayName("3. Handles null or empty features safely without exception")
    void testNullFeatures() {
        MlRiskFeatures mapped = mapper.map(null);
        assertNotNull(mapped);
        assertEquals(0, mapped.getUrlLength());
    }
}
