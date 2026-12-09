package com.nexus.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3 / Swagger Documentation Configuration for NEXUS.
 * Defines API metadata, JWT Bearer authentication scheme, and endpoint group filters.
 */
@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH_SCHEME = "bearerAuth";

    @Value("${server.port:8081}")
    private String serverPort;

    @Bean
    public OpenAPI nexusOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("NEXUS — Intelligent Personal Cyber Defense Platform")
                        .description("Professional cybersecurity analysis REST API for destination links, phishing messages, "
                                + "QR code payloads, and password credentials. Features explainable risk heuristics, "
                                + "threat intelligence telemetry, and multi-tenant security history.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("NEXUS Security Team")
                                .url("https://github.com/nexus/nexus-cyber-defense"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Local Development Server"),
                        new Server().url("http://backend:" + serverPort).description("Internal Docker Network Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH_SCHEME, new SecurityScheme()
                                .name(BEARER_AUTH_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT token (obtained via POST /api/auth/login or /api/auth/register). Example: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")));
    }

    @Bean
    public GroupedOpenApi allApis() {
        return GroupedOpenApi.builder()
                .group("1-all-endpoints")
                .pathsToMatch("/api/**")
                .build();
    }

    @Bean
    public GroupedOpenApi authApis() {
        return GroupedOpenApi.builder()
                .group("2-authentication")
                .pathsToMatch("/api/auth/**", "/api/user/**")
                .build();
    }

    @Bean
    public GroupedOpenApi analyzerApis() {
        return GroupedOpenApi.builder()
                .group("3-security-analyzers")
                .pathsToMatch("/api/url/**", "/api/phishing/**", "/api/qr/**", "/api/password/**")
                .build();
    }

    @Bean
    public GroupedOpenApi dashboardApis() {
        return GroupedOpenApi.builder()
                .group("4-dashboard-and-health")
                .pathsToMatch("/api/dashboard/**", "/api/health")
                .build();
    }
}
