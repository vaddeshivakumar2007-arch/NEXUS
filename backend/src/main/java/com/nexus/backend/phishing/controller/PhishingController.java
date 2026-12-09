package com.nexus.backend.phishing.controller;

import com.nexus.backend.dto.ApiErrorResponse;
import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.phishing.dto.PhishingAnalysisRequest;
import com.nexus.backend.phishing.dto.PhishingAnalysisResponse;
import com.nexus.backend.phishing.dto.PhishingHistoryResponse;
import com.nexus.backend.phishing.service.PhishingAnalyzerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for analyzing phishing messages and managing authenticated scan history.
 * Protected: All endpoints require valid JWT authentication.
 */
@RestController
@RequestMapping("/api/phishing")
@Tag(name = "4. Phishing Message Analyzer", description = "Linguistic and structural phishing threat detection")
@SecurityRequirement(name = "bearerAuth")
public class PhishingController {

    private final PhishingAnalyzerService phishingAnalyzerService;

    public PhishingController(PhishingAnalyzerService phishingAnalyzerService) {
        this.phishingAnalyzerService = phishingAnalyzerService;
    }

    /**
     * Analyzes untrusted text messages and saves the safe security evaluation to user history.
     * Route: POST /api/phishing/analyze
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @PostMapping("/analyze")
    @Operation(summary = "Analyze message for phishing and social engineering indicators",
               description = "Evaluates untrusted text messages (emails, SMS, chat transcripts) for urgency cues, "
                       + "credential harvesting attempts, financial requests, brand impersonation, and embedded link threats. "
                       + "IMPORTANT: The original message text is processed in volatile memory and NEVER persisted in the database; "
                       + "only non-sensitive metrics (length, risk score, detected signals) are saved.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Phishing analysis completed successfully",
                     content = @Content(schema = @Schema(implementation = PhishingAnalysisResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request or empty message payload",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<PhishingAnalysisResponse> analyzeMessage(
            @Valid @RequestBody PhishingAnalysisRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        PhishingAnalysisResponse response = phishingAnalyzerService.analyzeAndSave(request, userEmail);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves paginated scan history for the authenticated user (newest first).
     * Route: GET /api/phishing/history?page=0&size=10
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @GetMapping("/history")
    @Operation(summary = "Get user's paginated phishing scan history",
               description = "Retrieves paginated historical phishing analysis records for the authenticated user. Multi-tenant isolation is strictly enforced.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated phishing scan history retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<PageResponse<PhishingHistoryResponse>> getScanHistory(
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (records per page)", example = "10") @RequestParam(defaultValue = "10") int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        PageResponse<PhishingHistoryResponse> response = phishingAnalyzerService.getUserHistory(userEmail, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a single phishing analysis by ID belonging to the authenticated user.
     * Route: GET /api/phishing/history/{id}
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @GetMapping("/history/{id}")
    @Operation(summary = "Get specific phishing scan details by ID",
               description = "Retrieves detailed analysis of a specific phishing scan record. Enforces tenant ownership checks.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Phishing scan details retrieved successfully",
                     content = @Content(schema = @Schema(implementation = PhishingHistoryResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Scan record not found or not owned by authenticated user",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<PhishingHistoryResponse> getScanById(
            @Parameter(description = "Unique ID of the phishing scan record", example = "1") @PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        PhishingHistoryResponse response = phishingAnalyzerService.getAnalysisById(id, userEmail);
        return ResponseEntity.ok(response);
    }
}
