package com.nexus.backend.password.controller;

import com.nexus.backend.dto.ApiErrorResponse;
import com.nexus.backend.password.dto.PasswordAnalysisRequest;
import com.nexus.backend.password.dto.PasswordAnalysisResponse;
import com.nexus.backend.password.service.PasswordAnalyzerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller providing authenticated password strength and security vulnerability analysis.
 * Implements strict zero-persistence and confidentiality guarantees.
 */
@RestController
@RequestMapping("/api/password")
@Tag(name = "6. Password Security Analyzer", description = "Real-time password strength, Shannon entropy, and vulnerability evaluation")
@SecurityRequirement(name = "bearerAuth")
public class PasswordAnalysisController {

    private final PasswordAnalyzerService passwordAnalyzerService;

    public PasswordAnalysisController(PasswordAnalyzerService passwordAnalyzerService) {
        this.passwordAnalyzerService = passwordAnalyzerService;
    }

    /**
     * Evaluates the strength, entropy, and vulnerability signals of a submitted password.
     * Route: POST /api/password/analyze
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @PostMapping("/analyze")
    @Operation(summary = "Analyze password security strength & entropy",
               description = "Calculates Shannon entropy, character diversity, sequential/repeated patterns, dictionary weaknesses, "
                       + "and cracking time estimations using zxcvbn. "
                       + "CONFIDENTIALITY GUARANTEE: Submitted passwords are evaluated purely in volatile RAM and immediately discarded. "
                       + "Passwords are NEVER persisted to the database, NEVER written to log files, and NEVER returned in API responses.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Password strength and vulnerability analysis completed successfully",
                     content = @Content(schema = @Schema(implementation = PasswordAnalysisResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request or password exceeds maximum length (128 characters)",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<PasswordAnalysisResponse> analyzePassword(
            @Valid @RequestBody PasswordAnalysisRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication != null ? authentication.getName() : null;

        PasswordAnalysisResponse response = passwordAnalyzerService.analyzePassword(request.getPassword(), userEmail);
        return ResponseEntity.ok(response);
    }
}
