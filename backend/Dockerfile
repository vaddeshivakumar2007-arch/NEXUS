# ===================================================================
# NEXUS Backend Production Multi-Stage Dockerfile (Java 17 + Spring Boot)
# ===================================================================

# --- Stage 1: Build & Package Artifact ---
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder

WORKDIR /build

# Cache Maven dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy application source code and compile
COPY src ./src
RUN mvn clean package -DskipTests -B

# --- Stage 2: Minimal Production JRE Runtime ---
FROM eclipse-temurin:17-jre-alpine AS runner

# Security: Create non-root unprivileged service user
RUN addgroup -S nexusgroup && adduser -S nexususer -G nexusgroup

WORKDIR /app

# Copy executable Spring Boot JAR from build stage
COPY --from=builder /build/target/*.jar app.jar

# Enforce secure file ownership
RUN chown -R nexususer:nexusgroup /app

# Switch to non-root execution
USER nexususer

# Expose backend application port
EXPOSE 8081

# Container Healthcheck using existing /api/health endpoint
HEALTHCHECK --interval=15s --timeout=5s --start-period=30s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8081/api/health || exit 1

# Production JVM flags for optimal container memory and random entropy
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
