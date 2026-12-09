package com.nexus.backend.qr.controller;

import com.nexus.backend.dto.ApiErrorResponse;
import com.nexus.backend.dto.PageResponse;
import com.nexus.backend.qr.dto.QrAnalysisResponse;
import com.nexus.backend.qr.dto.QrHistoryResponse;
import com.nexus.backend.qr.service.QrSecurityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST Controller for analyzing uploaded QR code images and managing authenticated scan history.
 * Protected: All endpoints require valid JWT authentication.
 */
@RestController
@RequestMapping("/api/qr")
@Tag(name = "5. QR Code Security Analyzer", description = "In-memory QR code payload extraction and security risk assessment")
@SecurityRequirement(name = "bearerAuth")
public class QrSecurityController {

    private final QrSecurityService qrSecurityService;

    public QrSecurityController(QrSecurityService qrSecurityService) {
        this.qrSecurityService = qrSecurityService;
    }

    /**
     * Endpoint for decoding and analyzing cybersecurity risks of uploaded QR images.
     * Route: POST /api/qr/analyze
     * Content-Type: multipart/form-data
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload and analyze QR code image",
               description = "Decodes QR image payloads (URLs, Wi-Fi credentials, SMS, text) in volatile memory using ZXing and evaluates cybersecurity risks. "
                       + "NOTE: Uploaded image files are processed strictly in RAM and are NEVER persisted to disk or database.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "QR code decoded and risk assessed successfully",
                     content = @Content(schema = @Schema(implementation = QrAnalysisResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid/unsupported image file or QR code could not be decoded",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<QrAnalysisResponse> analyzeQrCode(
            @Parameter(description = "QR code image file (PNG, JPEG, WebP, max 5MB)", required = true)
            @RequestParam("file") MultipartFile file) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        QrAnalysisResponse response = qrSecurityService.analyzeAndSave(file, userEmail);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint for retrieving paginated scan history of the authenticated user.
     * Route: GET /api/qr/history?page=0&size=10
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @GetMapping("/history")
    @Operation(summary = "Get user's paginated QR scan history",
               description = "Retrieves paginated historical QR code payload analysis records for the authenticated user.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated QR scan history retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<PageResponse<QrHistoryResponse>> getScanHistory(
            @Parameter(description = "Zero-based page index", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (records per page)", example = "10") @RequestParam(defaultValue = "10") int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        PageResponse<QrHistoryResponse> response = qrSecurityService.getUserHistory(userEmail, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint for retrieving a specific QR analysis record by ID.
     * Route: GET /api/qr/history/{id}
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @GetMapping("/history/{id}")
    @Operation(summary = "Get specific QR scan details by ID",
               description = "Retrieves detailed analysis of a specific QR scan record with tenant ownership isolation.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "QR scan details retrieved successfully",
                     content = @Content(schema = @Schema(implementation = QrHistoryResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Scan record not found or not owned by authenticated user",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<QrHistoryResponse> getScanById(
            @Parameter(description = "Unique ID of the QR scan record", example = "1") @PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        QrHistoryResponse response = qrSecurityService.getAnalysisById(id, userEmail);
        return ResponseEntity.ok(response);
    }
}
