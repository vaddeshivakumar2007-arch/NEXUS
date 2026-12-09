package com.nexus.backend.ml.model;

import java.util.ArrayList;
import java.util.List;

public class MlRiskResponse {

    private String modelVersion;
    private String featureVersion;
    private double riskProbability;
    private String classification;
    private String confidence;
    private List<String> contributingFeatures = new ArrayList<>();

    public MlRiskResponse() {
    }

    public MlRiskResponse(String modelVersion, String featureVersion, double riskProbability,
                          String classification, String confidence, List<String> contributingFeatures) {
        this.modelVersion = modelVersion;
        this.featureVersion = featureVersion;
        this.riskProbability = riskProbability;
        this.classification = classification;
        this.confidence = confidence;
        this.contributingFeatures = contributingFeatures != null ? contributingFeatures : new ArrayList<>();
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
}
