# ===================================================================
# NEXUS ML Risk Intelligence Microservice Production Dockerfile (Python 3.11)
# ===================================================================

FROM python:3.11-slim AS runner

# Install lightweight curl for container health checks
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Security: Create non-root unprivileged service user
RUN useradd -u 1001 -m -s /bin/sh nexususer

WORKDIR /app

# Install Python dependencies
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Copy ML application source and serialized model artifacts
COPY app.py feature_extractor.py model_loader.py train.py ./
COPY models/ ./models/

# Enforce secure file ownership
RUN chown -R nexususer:nexususer /app

# Switch to non-root execution
USER nexususer

# Expose internal microservice port (internal Docker network only)
EXPOSE 5000

# Container Healthcheck using /health endpoint
HEALTHCHECK --interval=15s --timeout=5s --start-period=10s --retries=3 \
  CMD curl -f http://localhost:5000/health || exit 1

# Launch FastAPI inference server via uvicorn
CMD ["uvicorn", "app:app", "--host", "0.0.0.0", "--port", "5000", "--workers", "2", "--log-level", "info"]
