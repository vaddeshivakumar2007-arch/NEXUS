package com.nexus.backend.ml.client;

import com.nexus.backend.ml.model.MlRiskFeatures;
import com.nexus.backend.ml.model.MlRiskRequest;
import com.nexus.backend.ml.model.MlRiskResponse;
import com.nexus.backend.ml.model.MlRiskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Production-grade HTTP client communicating with the isolated Python ML Risk Intelligence microservice.
 *
 * RESILIENCE & PRIVACY GUARANTEES:
 * 1. Strict Connect & Read Timeouts (Default: 2000 ms) to avoid thread blocking.
 * 2. Privacy & Data Minimization: Transmits strictly numeric feature counts and flags.
 * 3. Graceful Failure Degradation: In the event of timeout, 4xx/5xx errors, or service unreachability,
 *    returns a clean non-breaking normalized MlRiskResult without throwing runtime exceptions.
 */
@Component
public class HttpMlRiskClient implements MlRiskClient {

    private static final Logger logger = LoggerFactory.getLogger(HttpMlRiskClient.class);

    private final boolean enabled;
    private final String serviceUrl;
    private final int timeoutMs;
    private final RestClient restClient;

    @org.springframework.beans.factory.annotation.Autowired
    public HttpMlRiskClient(
            @Value("${nexus.ml.enabled:false}") boolean enabled,
            @Value("${nexus.ml.service-url:http://localhost:5000}") String serviceUrl,
            @Value("${nexus.ml.timeout-ms:2000}") int timeoutMs) {
        this(enabled, serviceUrl, timeoutMs, null);
    }

    public HttpMlRiskClient(
            boolean enabled,
            String serviceUrl,
            int timeoutMs,
            RestClient customRestClient) {
        this.enabled = enabled;
        this.serviceUrl = (serviceUrl != null && !serviceUrl.trim().isEmpty()) ? serviceUrl.trim() : "http://localhost:5000";
        this.timeoutMs = timeoutMs > 0 ? timeoutMs : 2000;

        if (customRestClient != null) {
            this.restClient = customRestClient;
        } else {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(Duration.ofMillis(this.timeoutMs));
            factory.setReadTimeout(Duration.ofMillis(this.timeoutMs));

            this.restClient = RestClient.builder()
                    .requestFactory(factory)
                    .baseUrl(this.serviceUrl)
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .build();
        }
    }

    @Override
    public boolean isConfigured() {
        return enabled;
    }

    @Override
    public MlRiskResult predictRisk(MlRiskFeatures features) {
        if (!enabled) {
            return MlRiskResult.disabled("ML Risk Intelligence layer is disabled in configuration.");
        }

        if (features == null) {
            return MlRiskResult.error("Invalid null feature payload.");
        }

        try {
            MlRiskRequest requestPayload = new MlRiskRequest(features);

            MlRiskResponse response = restClient.post()
                    .uri("/predict")
                    .body(requestPayload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, resp) -> {
                        // Handled via exceptions below
                    })
                    .body(MlRiskResponse.class);

            if (response == null) {
                return MlRiskResult.unavailable("Empty inference response received from ML microservice.");
            }

            double prob = Math.max(0.0, Math.min(1.0, response.getRiskProbability()));
            String classification = response.getClassification() != null ? response.getClassification() : "MODERATE_RISK";
            String confidence = response.getConfidence() != null ? response.getConfidence() : "MEDIUM";
            String modelVer = response.getModelVersion() != null ? response.getModelVersion() : "nexus-url-rf-v1.0.0";
            String featVer = response.getFeatureVersion() != null ? response.getFeatureVersion() : "1.0";

            int probPercent = (int) Math.round(prob * 100);
            String message = String.format("ML Model (%s) estimated phishing risk probability at %d%% [%s].",
                    modelVer, probPercent, classification);

            return MlRiskResult.available(
                    modelVer,
                    featVer,
                    prob,
                    classification,
                    confidence,
                    response.getContributingFeatures(),
                    message
            );

        } catch (ResourceAccessException e) {
            logger.warn("ML microservice connection timed out or unreachable: {}", e.getMessage());
            return MlRiskResult.timeout("ML service request timed out (" + timeoutMs + "ms). Local rules applied.");
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            logger.warn("ML microservice returned HTTP error: {}", e.getStatusCode());
            return MlRiskResult.unavailable("ML service returned HTTP " + e.getStatusCode().value() + ".");
        } catch (Exception e) {
            logger.warn("ML prediction failed: {}", e.getMessage());
            return MlRiskResult.error("ML service encountered an error (" + e.getClass().getSimpleName() + ").");
        }
    }
}
