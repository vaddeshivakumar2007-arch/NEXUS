package com.nexus.backend.ml.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Normalized Java representation of ML Risk Intelligence inference.
 * Exposes calibrated risk probabilities, classification thresholds, and explainable feature signals.
 */
public class MlRiskResult {

    private MlRiskStatus status;
    private boolean available;
    private String modelVersion;
    private String featureVersion;
    private double riskProbability;
    private String classification;
    private String confidence;
    private List<String> contributingFeatures = new ArrayList<>();
    private String message;

    public MlRiskResult() {
        this.status = MlRiskStatus.DISABLED;
        this.available = false;
    }

    public MlRiskResult(MlRiskStatus status, boolean available, String modelVersion,
                        String featureVersion, double riskProbability, String classification,
                        String confidence, List<String> contributingFeatures, String message) {
        this.status = status;
        this.available = available;
        this.modelVersion = modelVersion;
        this.featureVersion = featureVersion;
        this.riskProbability = riskProbability;
        this.classification = classification;
        this.confidence = confidence;
        this.contributingFeatures = contributingFeatures != null ? contributingFeatures : new ArrayList<>();
        this.message = message;
    }

    public static MlRiskResult available(String modelVersion, String featureVersion, double prob,
                                         String classification, String confidence,
                                         List<String> contributingFeatures, String message) {
        return new MlRiskResult(
                MlRiskStatus.AVAILABLE,
                true,
                modelVersion,
                featureVersion,
                prob,
                classification,
                confidence,
                contributingFeatures,
                message
        );
    }

    public static MlRiskResult disabled(String message) {
        return new MlRiskResult(
                MlRiskStatus.DISABLED,
                false,
                null,
                null,
                0.0,
                "NONE",
                "NONE",
                List.of(),
                message
        );
    }

    public static MlRiskResult unavailable(String message) {
        return new MlRiskResult(
                MlRiskStatus.UNAVAILABLE,
                false,
                null,
                null,
                0.0,
                "NONE",
                "NONE",
                List.of(),
                message
        );
    }

    public static MlRiskResult timeout(String message) {
        return new MlRiskResult(
                MlRiskStatus.TIMEOUT,
                false,
                null,
                null,
                0.0,
                "NONE",
                "NONE",
                List.of(),
                message
        );
    }

    public static MlRiskResult error(String message) {
        return new MlRiskResult(
                MlRiskStatus.ERROR,
                false,
                null,
                null,
                0.0,
                "NONE",
                "NONE",
                List.of(),
                message
        );
    }

    // Getters and Setters

    public MlRiskStatus getStatus() {
        return status;
    }

    public void setStatus(MlRiskStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public String getFeatureVersion() {
        return featureVersion;
    }

    public void setFeatureVersion(String featureVersion) {
        this.featureVersion = featureVersion;
    }

    public double getRiskProbability() {
        return riskProbability;
    }

    public void setRiskProbability(double riskProbability) {
        this.riskProbability = riskProbability;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getConfidence() {
        return confidence;
    }

    public void setConfidence(String confidence) {
        this.confidence = confidence;
    }

    public List<String> getContributingFeatures() {
        return contributingFeatures;
    }

    public void setContributingFeatures(List<String> contributingFeatures) {
        this.contributingFeatures = contributingFeatures;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
