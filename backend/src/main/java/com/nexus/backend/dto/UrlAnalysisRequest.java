package com.nexus.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "URL analysis submission payload")
public class UrlAnalysisRequest {

    @NotBlank(message = "URL is required and cannot be blank")
    @Size(max = 2048, message = "URL exceeds maximum allowed length of 2048 characters")
    @Schema(description = "Target destination URL to inspect (passive text analysis only; not automatically opened)",
            example = "http://secure-login.paypal-update.xyz/verify.php?token=abc")
    private String url;

    public UrlAnalysisRequest() {
    }

    public UrlAnalysisRequest(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
