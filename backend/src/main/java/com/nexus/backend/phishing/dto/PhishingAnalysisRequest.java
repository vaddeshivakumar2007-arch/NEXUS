package com.nexus.backend.phishing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Phishing message analysis submission payload")
public class PhishingAnalysisRequest {

    @NotBlank(message = "Message text is required and cannot be blank")
    @Size(max = 10000, message = "Message text exceeds maximum allowed length of 10,000 characters")
    @Schema(description = "Untrusted email, SMS, or message text to analyze for social engineering indicators (never persisted)",
            example = "URGENT: Your account has been suspended due to suspicious activity. Click here to verify your identity immediately or your funds will be frozen.")
    private String message;

    public PhishingAnalysisRequest() {
    }

    public PhishingAnalysisRequest(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
