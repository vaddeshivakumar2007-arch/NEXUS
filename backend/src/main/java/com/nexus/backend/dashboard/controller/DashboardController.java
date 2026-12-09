package com.nexus.backend.dashboard.controller;

import com.nexus.backend.dashboard.dto.DashboardResponse;
import com.nexus.backend.dashboard.service.DashboardService;
import com.nexus.backend.dto.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller providing the authenticated user's unified cybersecurity defense dashboard.
 * Protected: Requires Authorization: Bearer <JWT>
 */
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "7. Security Dashboard", description = "Aggregated cybersecurity metrics, module breakdowns, and recent activity")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Retrieves aggregated cybersecurity analytics, module breakdowns, and recent activity.
     * Route: GET /api/dashboard
     * Protected: Requires Authorization: Bearer <JWT>
     */
    @GetMapping
    @Operation(summary = "Get unified cyber defense dashboard overview",
               description = "Returns aggregated statistics across URL, Phishing, QR, and Password scans, "
                       + "including risk severity distributions (Low, Moderate, High, Critical) and the 10 most recent security scan events.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dashboard analytics retrieved successfully",
                     content = @Content(schema = @Schema(implementation = DashboardResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "User profile not found",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<DashboardResponse> getDashboard() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        DashboardResponse response = dashboardService.getDashboardData(userEmail);
        return ResponseEntity.ok(response);
    }
}
