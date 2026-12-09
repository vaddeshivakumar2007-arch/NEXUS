package com.nexus.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "8. System Health", description = "Application liveness and monitoring probe endpoints")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "System health check probe",
               description = "Public status endpoint returning application health status, service name, UTC timestamp, and version. Does not expose database credentials or internal secrets.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Service is operational and running",
                     content = @Content(mediaType = "application/json",
                                        examples = @ExampleObject(value = "{\"status\": \"UP\", \"service\": \"NEXUS Core Defense Engine\", \"timestamp\": \"2026-10-08T18:40:00Z\", \"version\": \"1.0.0\"}")))
    })
    public ResponseEntity<Map<String, Object>> getHealthStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "NEXUS Core Defense Engine");
        response.put("timestamp", Instant.now().toString());
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }
}
