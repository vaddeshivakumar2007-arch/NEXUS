package com.nexus.backend.ml.model;

public class MlRiskRequest {

    private MlRiskFeatures features;

    public MlRiskRequest() {
    }

    public MlRiskRequest(MlRiskFeatures features) {
        this.features = features;
    }

    public MlRiskFeatures getFeatures() {
        return features;
    }

    public void setFeatures(MlRiskFeatures features) {
        this.features = features;
    }
}
