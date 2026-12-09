package com.nexus.backend.ml.client;

import com.nexus.backend.ml.model.MlRiskFeatures;
import com.nexus.backend.ml.model.MlRiskResult;

public interface MlRiskClient {

    /**
     * Executes ML risk probability inference for an extracted feature vector.
     */
    MlRiskResult predictRisk(MlRiskFeatures features);

    /**
     * Returns whether the ML microservice client is enabled and configured.
     */
    boolean isConfigured();
}
