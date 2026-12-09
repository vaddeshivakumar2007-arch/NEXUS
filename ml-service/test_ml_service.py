"""
Unit and Integration Tests for NEXUS ML Risk Intelligence Microservice.
"""

import pytest
from fastapi.testclient import TestClient

from app import app
from feature_extractor import extract_url_features, to_feature_vector
from model_loader import UrlRiskModelWrapper

client = TestClient(app)


def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "UP"
    assert "modelVersion" in data
    assert "featureVersion" in data
    assert data["modelLoaded"] is True


def test_predict_clean_url_features():
    payload = {
        "features": {
            "url_length": 25,
            "host_length": 15,
            "path_length": 5,
            "query_length": 0,
            "dot_count": 1,
            "subdomain_count": 0,
            "hyphen_count": 0,
            "special_char_count": 0,
            "digit_count": 0,
            "is_ip_address": 0,
            "is_https": 1,
            "query_param_count": 0,
            "has_at_symbol": 0,
            "has_percent_encoding": 0,
            "suspicious_keyword_count": 0,
            "has_suspicious_tld": 0,
            "has_non_standard_port": 0
        }
    }
    response = client.post("/predict", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert 0.0 <= data["riskProbability"] <= 0.40
    assert data["classification"] == "LOW_RISK"
    assert data["confidence"] in ("HIGH", "MEDIUM")


def test_predict_malicious_url_features():
    payload = {
        "features": {
            "url_length": 120,
            "host_length": 15,
            "path_length": 60,
            "query_length": 25,
            "dot_count": 5,
            "subdomain_count": 0,
            "hyphen_count": 3,
            "special_char_count": 8,
            "digit_count": 15,
            "is_ip_address": 1,
            "is_https": 0,
            "query_param_count": 3,
            "has_at_symbol": 1,
            "has_percent_encoding": 1,
            "suspicious_keyword_count": 3,
            "has_suspicious_tld": 0,
            "has_non_standard_port": 1
        }
    }
    response = client.post("/predict", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert data["riskProbability"] >= 0.70
    assert data["classification"] == "HIGH_RISK"
    assert "is_ip_address" in data["contributingFeatures"]


def test_predict_invalid_feature_range():
    # Negative count should trigger validation error (HTTP 422)
    payload = {
        "features": {
            "url_length": -10,
            "host_length": 15
        }
    }
    response = client.post("/predict", json=payload)
    assert response.status_code == 422


def test_feature_extractor_deterministic():
    url = "http://192.168.1.10:8080/login/verify?user=admin@test.xyz"
    feats = extract_url_features(url)

    assert feats["is_ip_address"] == 1
    assert feats["is_https"] == 0
    assert feats["has_at_symbol"] == 1
    assert feats["has_non_standard_port"] == 1
    assert feats["suspicious_keyword_count"] >= 2
    assert feats["url_length"] == len(url)

    vector = to_feature_vector(feats)
    assert len(vector) == 17
    assert all(isinstance(v, (int, float)) for v in vector)
