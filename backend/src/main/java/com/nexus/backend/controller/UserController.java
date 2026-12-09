package com.nexus.backend.controller;

import com.nexus.backend.dto.ApiErrorResponse;
import com.nexus.backend.dto.UserProfileResponse;
import com.nexus.backend.service.UserService;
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

@RestController
@RequestMapping("/api/user")
@Tag(name = "2. User Profile", description = "Authenticated user profile management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    // Constructor-based Dependency Injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Protected endpoint returning the profile of the currently authenticated user.
     * Route: GET /api/user/me
     * Requires Header: Authorization: Bearer <JWT>
     */
    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile", 
               description = "Returns profile metadata (User ID, Email, Username, CreatedAt) for the user identified by the Bearer JWT token.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User profile retrieved successfully",
                     content = @Content(schema = @Schema(implementation = UserProfileResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized: Missing, expired, or invalid JWT token",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "User profile not found",
                     content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UserProfileResponse> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();
        UserProfileResponse response = userService.getCurrentUserProfile(userEmail);
        return ResponseEntity.ok(response);
    }
}
