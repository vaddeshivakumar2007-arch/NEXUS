"""
NEXUS Machine Learning Risk Intelligence - API Service
Lightweight, secure FastAPI service for URL risk probability inference.
Never makes outbound network connections, opens URLs, or logs sensitive user indicators.
"""

import logging
from typing import Dict, Any, List, Optional
from fastapi import FastAPI, HTTPException, status
from pydantic import BaseModel, Field, field_validator

from model_loader import UrlRiskModelWrapper

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger("nexus_ml_api")

app = FastAPI(
    title="NEXUS ML Risk Intelligence Service",
    description="Isolated ML inference microservice providing explainable risk probabilities for the NEXUS platform.",
    version="1.0.0"
)

# Initialize model loader singleton
model_wrapper = UrlRiskModelWrapper()


class FeaturePayload(BaseModel):
    url_length: int = Field(default=0, ge=0, le=10000)
    host_length: int = Field(default=0, ge=0, le=1000)
    path_length: int = Field(default=0, ge=0, le=5000)
    query_length: int = Field(default=0, ge=0, le=5000)
    dot_count: int = Field(default=0, ge=0, le=100)
    subdomain_count: int = Field(default=0, ge=0, le=50)
    hyphen_count: int = Field(default=0, ge=0, le=100)
    special_char_count: int = Field(default=0, ge=0, le=500)
    digit_count: int = Field(default=0, ge=0, le=1000)
    is_ip_address: int = Field(default=0, ge=0, le=1)
    is_https: int = Field(default=0, ge=0, le=1)
    query_param_count: int = Field(default=0, ge=0, le=100)
    has_at_symbol: int = Field(default=0, ge=0, le=1)
    has_percent_encoding: int = Field(default=0, ge=0, le=1)
    suspicious_keyword_count: int = Field(default=0, ge=0, le=50)
    has_suspicious_tld: int = Field(default=0, ge=0, le=1)
    has_non_standard_port: int = Field(default=0, ge=0, le=1)


class PredictRequest(BaseModel):
    features: FeaturePayload


class PredictResponse(BaseModel):
    modelVersion: str
    featureVersion: str
    riskProbability: float
    classification: str
    confidence: str
    contributingFeatures: List[str]


class HealthResponse(BaseModel):
    status: str
    modelVersion: str
    featureVersion: str
    modelLoaded: bool


@app.get("/health", response_model=HealthResponse, tags=["Diagnostics"])
def health_check():
    """Health check endpoint for Spring Boot diagnostics and monitoring."""
    metadata = model_wrapper.metadata
    return HealthResponse(
        status="UP",
        modelVersion=metadata.get("model_version", "nexus-url-rf-v1.0.0"),
        featureVersion=metadata.get("feature_version", "1.0"),
        modelLoaded=model_wrapper.model is not None
    )


@app.post("/predict", response_model=PredictResponse, tags=["Inference"])
def predict_risk(request: PredictRequest):
    """
    Evaluates numeric URL security features and returns calibrated ML risk probabilities.
    Treats input purely as numeric data; never executes or fetches URLs.
    """
    try:
        feature_dict = request.features.model_dump()
        result = model_wrapper.predict(feature_dict)
        return PredictResponse(**result)
    except Exception as e:
        logger.error("Error during prediction: %s", e)
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="Inference failed due to internal model error."
        )


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="127.0.0.1", port=5000, log_level="info")
