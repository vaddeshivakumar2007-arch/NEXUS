package com.nexus.backend.controller;

import com.nexus.backend.dto.ApiErrorResponse;
import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.dto.UrlAnalysisRequest;
import com.nexus.backend.dto.UrlAnalysisResponse;
import com.nexus.backend.service.UrlAnalysisService;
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

@RestController
@RequestMapping("/api/url")
@Tag(name = "3. URL Risk Analyzer", description = "Multi-vector URL inspection, heuristic risk scoring, and scan history")
@SecurityRequirement(name = "bearerAuth")
public class UrlRiskController {

    private final UrlAnalysisService urlAnalysisService;

    // Constructor-based Dependency Injection
    public UrlRiskController(UrlAnalysisService urlAnalysisService) {
        this.urlAnalysisService = urlAnalysisService;
    }

    /**
     * Endpoint for analyzing and persisting cybersecurity risk assessments.
     * Route: POST /api/url/analyze
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @PostMapping("/analyze")
    @Operation(summary = "Analyze URL destination risk",
               description = "Analyzes a submitted URL using the NEXUS explainable risk engine. "
                       + "Evaluates IP address hostnames, suspicious TLDs, entropy, redirect indicators, keyword heuristics, "
                       + "and external threat intelligence. The submitted URL is analyzed strictly as data; "
                       + "NEXUS does not automatically open, fetch, or execute the submitted URL.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "URL risk analysis completed successfully",
                     content = @Content(schema = @Schema(implementation = UrlAnalysisResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid URL format or missing URL string",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UrlAnalysisResponse> analyzeUrl(@Valid @RequestBody UrlAnalysisRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();
        UrlAnalysisResponse response = urlAnalysisService.analyzeAndSave(request, userEmail);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint for retrieving paginated scan history of the authenticated user.
     * Route: GET /api/url/history?page=0&size=10
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @GetMapping("/history")
    @Operation(summary = "Get user's paginated URL scan history",
               description = "Retrieves paginated historical URL risk scans for the authenticated user, ordered newest first. Multi-tenant isolation ensures users only see their own records.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated URL scan history retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<PageResponse<UrlAnalysisResponse>> getScanHistory(
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (records per page)", example = "10") @RequestParam(defaultValue = "10") int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();
        PageResponse<UrlAnalysisResponse> response = urlAnalysisService.getUserHistory(userEmail, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint for retrieving a specific analysis record by ID.
     * Route: GET /api/url/history/{id}
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @GetMapping("/history/{id}")
    @Operation(summary = "Get specific URL scan details by ID",
               description = "Retrieves complete analysis details for a specific URL scan record. Enforces tenant ownership checks.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "URL scan details retrieved successfully",
                     content = @Content(schema = @Schema(implementation = UrlAnalysisResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Scan record not found or not owned by authenticated user",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UrlAnalysisResponse> getScanById(
            @Parameter(description = "Unique ID of the URL scan record", example = "1") @PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();
        UrlAnalysisResponse response = urlAnalysisService.getAnalysisById(id, userEmail);
        return ResponseEntity.ok(response);
    }
}
