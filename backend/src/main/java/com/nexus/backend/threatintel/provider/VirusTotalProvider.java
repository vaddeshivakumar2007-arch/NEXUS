package com.nexus.backend.threatintel.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.backend.threatintel.ThreatIntelligenceProvider;
import com.nexus.backend.threatintel.model.ThreatIntelligenceResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

/**
 * Production-Grade Threat Intelligence Integration for VirusTotal API v3.
 * Official Documentation: https://docs.virustotal.com/reference/url-info
 *
 * SPECIFICATION:
 * - Method: GET
 * - Endpoint: https://www.virustotal.com/api/v3/urls/{id}
 * - ID Encoding: Base64URL without padding (RFC 4648) of the target URL
 * - Header: x-apikey: <api_key>
 *
 * SECURITY & PRIVACY GUARANTEES:
 * - SSRF Protection: Request is sent strictly to the fixed VirusTotal API endpoint; target URL is never used as a destination.
 * - Secret Isolation: API key is read via Spring environment/properties and never logged or exposed to the client.
 * - Resilience: Connection & read timeouts prevent hanging; all HTTP errors degrade gracefully into normalized results.
 */
@Component
public class VirusTotalProvider implements ThreatIntelligenceProvider {

    private static final Logger logger = LoggerFactory.getLogger(VirusTotalProvider.class);
    private static final String VT_API_BASE_URL = "https://www.virustotal.com/api/v3/urls/";

    private final boolean enabled;
    private final String apiKey;
    private final int timeoutMs;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @org.springframework.beans.factory.annotation.Autowired
    public VirusTotalProvider(
            @Value("${nexus.threat-intel.enabled:false}") boolean enabled,
            @Value("${nexus.threat-intel.api-key:}") String apiKey,
            @Value("${nexus.threat-intel.timeout-ms:3000}") int timeoutMs,
            ObjectMapper objectMapper) {
        this(enabled, apiKey, timeoutMs, objectMapper, null);
    }

    // Package-private constructor for dependency injection and testing with custom RestClient
    public VirusTotalProvider(
            boolean enabled,
            String apiKey,
            int timeoutMs,
            ObjectMapper objectMapper,
            RestClient customRestClient) {
        this.enabled = enabled;
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.timeoutMs = timeoutMs > 0 ? timeoutMs : 3000;
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();

        if (customRestClient != null) {
            this.restClient = customRestClient;
        } else {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
            requestFactory.setConnectTimeout(Duration.ofMillis(this.timeoutMs));
            requestFactory.setReadTimeout(Duration.ofMillis(this.timeoutMs));

            this.restClient = RestClient.builder()
                    .requestFactory(requestFactory)
                    .build();
        }
    }

    @Override
    public String getProviderName() {
        return "VirusTotal";
    }

    @Override
    public boolean isConfigured() {
        return enabled && !apiKey.isEmpty();
    }

    /**
     * Calculates the official VirusTotal v3 URL identifier: Base64URL without '=' padding (RFC 4648).
     */
    public String computeUrlIdentifier(String targetUrl) {
        if (targetUrl == null || targetUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Target URL cannot be null or empty.");
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(targetUrl.trim().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public ThreatIntelligenceResult checkUrl(String targetUrl) {
        if (!isConfigured()) {
            return ThreatIntelligenceResult.unconfigured(
                    getProviderName(),
                    "Threat intelligence is disabled or API key is unconfigured."
            );
        }

        if (targetUrl == null || targetUrl.trim().isEmpty()) {
            return ThreatIntelligenceResult.error(getProviderName(), "Cannot query threat intelligence for an empty URL.");
        }

        try {
            String urlId = computeUrlIdentifier(targetUrl);
            String endpoint = VT_API_BASE_URL + urlId;

            // SSRF Protection: Request is sent ONLY to the official VirusTotal API endpoint
            String responseBody = restClient.get()
                    .uri(endpoint)
                    .header("x-apikey", this.apiKey)
                    .header(HttpHeaders.ACCEPT, "application/json")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, resp) -> {
                        // Handled via exceptions below
                    })
                    .body(String.class);

            if (responseBody == null || responseBody.trim().isEmpty()) {
                return ThreatIntelligenceResult.unavailable(getProviderName(), "Empty response received from threat intelligence provider.");
            }

            return parseVirusTotalResponse(responseBody);

        } catch (HttpClientErrorException.NotFound e) {
            logger.info("URL indicator not found in VirusTotal database (HTTP 404)");
            return ThreatIntelligenceResult.notFound(
                    getProviderName(),
                    "URL indicator not found in external threat intelligence database."
            );
        } catch (HttpClientErrorException.TooManyRequests e) {
            logger.warn("VirusTotal API rate limit reached (HTTP 429)");
            return ThreatIntelligenceResult.rateLimited(
                    getProviderName(),
                    "Threat intelligence query rate limit reached (HTTP 429)."
            );
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            logger.warn("VirusTotal API authentication failed (HTTP {})", e.getStatusCode());
            return ThreatIntelligenceResult.unconfigured(
                    getProviderName(),
                    "Threat intelligence API key is invalid or unauthorized."
            );
        } catch (HttpServerErrorException e) {
            logger.warn("VirusTotal server error (HTTP {})", e.getStatusCode());
            return ThreatIntelligenceResult.unavailable(
                    getProviderName(),
                    "External threat intelligence provider temporarily unavailable (HTTP " + e.getStatusCode().value() + ")."
            );
        } catch (ResourceAccessException e) {
            logger.warn("VirusTotal request timed out or network unreachable: {}", e.getMessage());
            return ThreatIntelligenceResult.unavailable(
                    getProviderName(),
                    "External threat intelligence request timed out."
            );
        } catch (Exception e) {
            logger.warn("Threat intelligence check failed for provider '{}': {}", getProviderName(), e.getMessage());
            return ThreatIntelligenceResult.error(
                    getProviderName(),
                    "External threat intelligence error (" + e.getClass().getSimpleName() + ")."
            );
        }
    }

    public ThreatIntelligenceResult parseVirusTotalResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode dataNode = root.path("data");
            JsonNode attributesNode = dataNode.path("attributes");
            JsonNode statsNode = attributesNode.path("last_analysis_stats");

            if (statsNode.isMissingNode() || statsNode.isNull()) {
                return ThreatIntelligenceResult.notFound(getProviderName(), "URL indicator report attributes not found.");
            }

            int malicious = statsNode.path("malicious").asInt(0);
            int suspicious = statsNode.path("suspicious").asInt(0);
            int harmless = statsNode.path("harmless").asInt(0);
            int undetected = statsNode.path("undetected").asInt(0);
            int total = malicious + suspicious + harmless + undetected;
            int reputation = attributesNode.path("reputation").asInt(0);

            boolean isMalicious = malicious > 0;
            boolean isSuspicious = suspicious > 0;

            String message;
            if (isMalicious) {
                message = "Flagged as malicious by " + malicious + " / " + total + " security vendor(s).";
            } else if (isSuspicious) {
                message = "Flagged as suspicious by " + suspicious + " / " + total + " security vendor(s).";
            } else {
                message = "Verified clean across " + total + " external security vendor databases.";
            }

            return ThreatIntelligenceResult.available(
                    getProviderName(),
                    isMalicious,
                    isSuspicious,
                    malicious,
                    suspicious,
                    harmless,
                    undetected,
                    total,
                    reputation,
                    message
            );
        } catch (Exception e) {
            logger.warn("Failed to parse VirusTotal JSON response: {}", e.getMessage());
            return ThreatIntelligenceResult.error(getProviderName(), "Failed to parse threat intelligence response.");
        }
    }
}
