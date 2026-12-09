package com.nexus.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springdoc.core.models.GroupedOpenApi;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiConfigTest {

    private final OpenApiConfig openApiConfig = new OpenApiConfig();

    @Test
    @DisplayName("1. OpenAPI bean defines correct metadata, title, and MIT license")
    void testOpenApiMetadata() {
        OpenAPI openAPI = openApiConfig.nexusOpenAPI();

        assertNotNull(openAPI);
        assertNotNull(openAPI.getInfo());
        assertEquals("NEXUS — Intelligent Personal Cyber Defense Platform", openAPI.getInfo().getTitle());
        assertEquals("1.0.0", openAPI.getInfo().getVersion());
        assertNotNull(openAPI.getInfo().getLicense());
        assertEquals("MIT License", openAPI.getInfo().getLicense().getName());
    }

    @Test
    @DisplayName("2. OpenAPI bean defines HTTP Bearer JWT security scheme")
    void testSecuritySchemeConfiguration() {
        OpenAPI openAPI = openApiConfig.nexusOpenAPI();

        assertNotNull(openAPI.getComponents());
        assertNotNull(openAPI.getComponents().getSecuritySchemes());
        SecurityScheme scheme = openAPI.getComponents().getSecuritySchemes().get(OpenApiConfig.BEARER_AUTH_SCHEME);

        assertNotNull(scheme);
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
    }

    @Test
    @DisplayName("3. GroupedOpenApi beans match appropriate path patterns")
    void testGroupedOpenApis() {
        GroupedOpenApi allGroup = openApiConfig.allApis();
        assertEquals("1-all-endpoints", allGroup.getGroup());
        assertTrue(allGroup.getPathsToMatch().contains("/api/**"));

        GroupedOpenApi authGroup = openApiConfig.authApis();
        assertEquals("2-authentication", authGroup.getGroup());
        assertTrue(authGroup.getPathsToMatch().contains("/api/auth/**"));

        GroupedOpenApi analyzerGroup = openApiConfig.analyzerApis();
        assertEquals("3-security-analyzers", analyzerGroup.getGroup());
        assertTrue(analyzerGroup.getPathsToMatch().contains("/api/url/**"));

        GroupedOpenApi dashboardGroup = openApiConfig.dashboardApis();
        assertEquals("4-dashboard-and-health", dashboardGroup.getGroup());
        assertTrue(dashboardGroup.getPathsToMatch().contains("/api/dashboard/**"));
    }
}
