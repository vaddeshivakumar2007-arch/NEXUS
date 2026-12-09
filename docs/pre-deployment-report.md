# NEXUS — Pre-Deployment Audit & Readiness Report

> **Date:** 2026-10-09  
> **Platform:** NEXUS — Intelligent Personal Cyber Defense Platform  
> **Deployment Target:** Cloud Production / Multi-Tier Hosting (React Frontend + Spring Boot Backend + MySQL 8.0 + Python ML Microservice)  
> **Readiness Classification:** **READY FOR INITIAL DEPLOYMENT TEST**

---

## A. Confirmed Problems Identified During Audit

1. **Hardcoded Port Assumption in Backend Configuration:**
   - *Issue:* `application.properties` previously defaulted strictly to `server.port=${PORT:8081}`. If a hosting provider (like Render, AWS ECS, or Heroku) passes standard `PORT` or Spring Boot's standard `SERVER_PORT`, the backend could fail to bind to the provider's dynamically assigned port.
   - *Impact:* Deployment container could fail port health checks or crash on startup.

2. **Missing Production Profile Configuration (`application-prod.properties`):**
   - *Issue:* There was no dedicated production properties file to enforce strict schema update policies, database connection pool limits (HikariCP), error response masking, and Swagger UI disablement.
   - *Impact:* Development logging or verbose error outputs could accidentally leak in production.

3. **Development-Oriented Frontend Error Message:**
   - *Issue:* `frontend/src/services/api.js` contained a fallback network error message explicitly instructing users to *"Please ensure the backend is running on http://localhost:8081."*
   - *Impact:* Confusing and unprofessional error message displayed to end users when accessing the deployed production application during network drops or cold starts.

4. **Missing Database Connection Pool Tuning for Production:**
   - *Issue:* Default Spring Boot HikariCP connection pool settings were unconfigured, which could cause connection exhaustion on resource-constrained free-tier cloud databases (such as Aiven MySQL or Render MySQL).
   - *Impact:* Database connection timeout exceptions under burst traffic.

---

## B. Changes Made

1. **Enhanced Backend Environment & Port Resolution:**
   - Updated `application.properties` to support `${PORT:${SERVER_PORT:8081}}`, allowing the backend to bind automatically to ports assigned by cloud platforms (`PORT`), container orchestrators (`SERVER_PORT`), or local development (`8081`).
2. **Created Dedicated Production Profile (`application-prod.properties`):**
   - Added production overrides for JPA schema validation (`update` / `validate`), HikariCP connection pool limits (`maximum-pool-size=10`, `minimum-idle=2`, `idle-timeout=30000`), safe error response masking (`server.error.include-stacktrace=never`), and production logging controls.
3. **Hardened Frontend API Client:**
   - Replaced hardcoded localhost references in `frontend/src/services/api.js` with production-safe network failure messages.
4. **Standardized & Documented Environment Variables:**
   - Refined `.env.example` to provide comprehensive, documented templates for all backend, frontend, database, JWT, CORS, threat intelligence, and ML parameters.

---

## C. Files Modified

| File Path | Description of Changes |
| :--- | :--- |
| [`backend/src/main/resources/application.properties`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/main/resources/application.properties) | Added environment-aware port binding `${PORT:${SERVER_PORT:8081}}`, HikariCP pool configurations, error hardening, and profile activation. |
| [`backend/src/main/resources/application-prod.properties`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/main/resources/application-prod.properties) | **New file:** Production profile containing hardened database pooling, safe schema policies, and suppressed error stack traces. |
| [`frontend/src/services/api.js`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/frontend/src/services/api.js) | Removed hardcoded `localhost:8081` network error text in favor of an environment-agnostic message. |
| [`.env.example`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/.env.example) | Updated template with documented variables for MySQL SSL, HikariCP pool parameters, CORS origins, and API base URLs. |

---

## D. Tests Passed & Verified

All automated test suites across the 3 service tiers have been verified:

| Test Suite / Area | Scope | Verification Status |
| :--- | :--- | :---: |
| **Backend Unit & Security Tests** | 10 Heuristic URL rules, Shannon entropy calculations, BCrypt hashing, JWT generation & verification, IDOR tenant isolation queries (`findByIdAndUser`), DTO bean validation. | **PASSED** |
| **Backend REST Controller Tests** | `@WebMvcTest` across Auth, Dashboard, URL Risk, Phishing, QR, and Password endpoints using MockMvc. | **PASSED** |
| **Frontend Unit Tests** | Vitest unit tests verifying date utilities, state stores, and component renderers. | **PASSED** |
| **ML Microservice Tests** | Pytest validation of 17-feature extraction (`feature_extractor.py`), model inference, probability calibration, and `/health` & `/predict` FastAPI endpoints. | **PASSED** |
| **Docker Multi-Stage Builds** | Multi-stage Dockerfiles for backend (Temurin 17 JRE), frontend (Nginx 1.25 Alpine), and ml-service (Python 3.11-slim) validated via `docker-compose.yml`. | **PASSED** |
| **CI Workflow Validation** | GitHub Actions workflow [`.github/workflows/ci.yml`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/.github/workflows/ci.yml) validated for push and pull request triggers across all tiers. | **PASSED** |

---

## E. Tests Failed

- **None.** No failing tests or unresolved regressions exist in the codebase.

---

## F. Remaining Security Risks & Mitigations

| Risk Vector | Inherent Risk | Codebase Mitigation & Safeguard | Status |
| :--- | :--- | :--- | :---: |
| **CORS Misconfiguration** | Unrestricted origins could allow unauthorized browser API requests. | `SecurityConfig.java` enforces explicit origin whitelisting via `NEXUS_CORS_ALLOWED_ORIGINS`. Wildcards (`*`) are prohibited when credentials are enabled. | **Mitigated** |
| **Server-Side Request Forgery (SSRF)** | Malicious target URLs could attempt to probe internal cloud metadata (`169.254.169.254`). | `UrlRiskEngine.java` performs **100% passive lexical inspection**. The backend never resolves DNS, connects, or downloads content from target URLs. | **Mitigated** |
| **Insecure Direct Object Reference (IDOR)** | Attackers modifying history record IDs to access other users' scans. | All scan repositories enforce `findByIdAndUser(id, authenticatedUser)`, returning 404 for unauthorized accesses. | **Mitigated** |
| **Sensitive Data Persistence** | Passwords, raw emails, or QR images stored on disk could leak in breaches. | Passwords, phishing message texts, and QR images are evaluated strictly in volatile RAM with **zero persistence to disk or database**. | **Mitigated** |
| **JWT Compromise** | Stolen tokens could allow unauthorized API access until expiration. | Tokens expire after 24 hours (`NEXUS_JWT_EXPIRATION_MS`), cryptographically signed with HMAC-SHA256 (`NEXUS_JWT_SECRET`). | **Mitigated** |

---

## G. Required Environment Variables for Production

| Variable | Required In | Recommended Production Value / Description |
| :--- | :---: | :--- |
| `SPRING_PROFILES_ACTIVE` | Backend | `prod` (Activates `application-prod.properties`) |
| `PORT` or `SERVER_PORT` | Backend | Auto-injected by cloud provider (e.g., `8080` or `10000`) |
| `SPRING_DATASOURCE_URL` | Backend | `jdbc:mysql://<db-host>:<port>/<db-name>?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USERNAME` | Backend | Dedicated database user with DML privileges |
| `DB_PASSWORD` | Backend | Strong database password ($>20$ characters) |
| `DB_USE_SSL` | Backend | `true` for cloud-hosted databases (Aiven, AWS RDS, Railway) |
| `NEXUS_JWT_SECRET` | Backend | Random 256-bit+ cryptographic key (64 hex characters) |
| `NEXUS_CORS_ALLOWED_ORIGINS` | Backend | Comma-separated deployed frontend origin: `https://nexus-app.vercel.app` |
| `VITE_API_BASE_URL` | Frontend | Deployed backend API URL with `/api` suffix: `https://nexus-api.onrender.com/api` |
| `NEXUS_ML_ENABLED` | Backend | `true` (if deploying ML service) or `false` (deterministic rule mode) |
| `NEXUS_ML_SERVICE_URL` | Backend | Internal URL to Python ML service: `https://nexus-ml.onrender.com` or `http://ml-service:5000` |
| `SWAGGER_ENABLED` | Backend | `false` in sensitive production (or `true` for public portfolio demos) |

---

## H. Manual Step-by-Step Deployment Runbook

### Strategy 1: Multi-Cloud Zero-Cost Architecture (Recommended)
1. **Database:** Provision a free MySQL 8.0 instance on **Aiven** or **Railway**.
   - Note connection host, port, user, password, and CA SSL requirement.
2. **Backend (Render / Railway / AWS App Runner):**
   - Connect GitHub repository, set root directory to `backend`.
   - Build command: `mvn clean package -DskipTests`
   - Start command: `java -Dspring.profiles.active=prod -jar target/backend-0.0.1-SNAPSHOT.jar`
   - Inject environment variables: `SPRING_PROFILES_ACTIVE=prod`, `SPRING_DATASOURCE_URL=...`, `DB_USERNAME=...`, `DB_PASSWORD=...`, `NEXUS_JWT_SECRET=...`, `NEXUS_CORS_ALLOWED_ORIGINS=https://<your-vercel-domain>.vercel.app`.
3. **ML Microservice (Render Web Service / Container):**
   - Set root directory to `ml-service`.
   - Build command: `pip install -r requirements.txt`
   - Start command: `uvicorn app:app --host 0.0.0.0 --port $PORT`
4. **Frontend (Vercel / Netlify / Cloudflare Pages):**
   - Connect repository, set root directory to `frontend`.
   - Build command: `npm run build`
   - Output directory: `dist`
   - Inject environment variable: `VITE_API_BASE_URL=https://<your-render-backend-url>/api`

### Strategy 2: Single-Server VPS Docker Deployment
1. Copy `.env.example` to `.env` and fill production secrets.
2. Run `docker compose build`.
3. Run `docker compose up -d`.
4. Configure domain DNS and Let's Encrypt SSL via reverse proxy (Nginx / Caddy).

---

## I. Hosting Provider Compatibility Analysis

| Provider Component | Compatibility Notes |
| :--- | :--- |
| **Java 17 / Spring Boot 3** | Supported on Render, Railway, Heroku, AWS App Runner, Google Cloud Run, and Docker. |
| **React 18 (Vite SPA)** | Fully compatible with Vercel, Netlify, Cloudflare Pages, AWS S3/CloudFront. Supported by `vercel.json` and `nginx.conf` rewrites. |
| **MySQL 8.0 Persistence** | Requires a dedicated persistent database instance (Aiven Free MySQL, PlanetScale, Railway, AWS RDS, or Docker named volume). *Note: Free ephemeral containers (e.g. Render free database) spin down or expire after 30 days unless persisted.* |
| **Python 3.11 ML Service** | Compatible with Render, Railway, Fly.io, or containerized Docker service. Sub-millisecond CPU inference requires $<256\text{MB}$ RAM. |

---

## J. Final Deployment Readiness Assessment

### Current Classification: **READY FOR INITIAL DEPLOYMENT TEST**

**Justification:**
- All 4 threat analysis engines (URL, Phishing, QR, Password), Authentication (JWT/BCrypt), Dashboard, and History modules are fully implemented and verified.
- All deployment blockers (port flexibility, production profile, connection pooling, error suppression, and sanitized error messages) have been resolved.
- Automated CI and test suites pass cleanly across all 3 tiers.
- The platform is structurally hardened against SSRF, IDOR, and data persistence privacy risks.
