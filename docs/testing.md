# NEXUS — Automated Testing & CI/CD Strategy

This document outlines the testing architecture, test suites, database isolation strategy, mocked services, security tests, and CI/CD pipelines for the **NEXUS Intelligent Personal Cyber Defense Platform**.

---

## 1. Testing Philosophy & Architecture

NEXUS enforces a multi-tier testing strategy designed to validate core deterministic risk heuristics, machine learning inference fallbacks, multi-tenant data boundaries, authentication integrity, and frontend state behaviors without reliance on live external third-party threat services or production databases.

```
+-----------------------------------------------------------------------------------+
|                                NEXUS CI PIPELINE                                  |
+---------------------+---------------------+-------------------+-------------------+
|      Backend        |      Frontend       |    ML Service     | Docker Validation |
|    (Java 17/H2)     |  (React 18/Vitest)  |  (Python/Pytest)  | (Compose Config)  |
|                     |                     |                   |                   |
| * Unit Tests        | * Date Utilities    | * Health Endpoint | * Config Lint     |
| * Security/JWT      | * Risk Formatter    | * Determinism     | * Multi-Stage     |
| * IDOR / Tenancy    | * LocalStorage Mock | * Safe Fallback   |   Builds          |
| * Heuristic Engines | * Production Build  | * Outlier Bounds  |                   |
+---------------------+---------------------+-------------------+-------------------+
```

---

## 2. Test Suites Overview

### 2.1 Backend Test Suites (`backend/src/test/java/com/nexus/backend/`)

| Test Class | Scope | Key Validations |
| :--- | :--- | :--- |
| [`JwtUtilsTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/security/JwtUtilsTest.java) | Security / Crypto | Token generation, HMAC SHA-256 validation, subject extraction, expiration rejection, signature tampering detection. |
| [`AuthServiceTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/service/AuthServiceTest.java) | Auth / Service | Successful BCrypt registration, duplicate email/username `409 CONFLICT`, valid JWT login, unknown user `401`, bad password `401`. |
| [`TenantOwnershipTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/service/TenantOwnershipTest.java) | Security / IDOR | Multi-tenant isolation for URL, Phishing, and QR scan history. User A cannot view, mutate, or query scans belonging to User B. |
| [`HealthControllerTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/controller/HealthControllerTest.java) | API Integration | Unauthenticated access to `/api/health`, JSON status response `UP`. |
| [`UrlRiskEngineTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/engine/url/UrlRiskEngineTest.java) | Heuristic Engine | IP address hostnames, suspicious TLDs (`.xyz`, `.top`, `.tk`), deep subdomain nesting, credential keywords (`login`, `verify`), explainability breakdown. |
| [`PhishingAnalyzerTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/engine/phishing/PhishingAnalyzerTest.java) | Heuristic Engine | Urgency indicators, credential harvesting language, wire transfer triggers, brand impersonation keywords, risk threshold boundaries. |
| [`QrSecurityAnalyzerTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/engine/qr/QrSecurityAnalyzerTest.java) | Heuristic Engine | URL payload extraction, Wi-Fi payload parsing, SMS/phone scheme detection, corrupted/malformed image rejection. |
| [`PasswordAnalyzerTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/engine/password/PasswordAnalyzerTest.java) | Heuristic Engine | Entropy scoring, sequential pattern detection (`12345`, `qwerty`), repeated characters (`aaaa`), dictionary matches, zxcvbn integration. |
| [`ThreatIntelServiceTest`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/java/com/nexus/backend/threatintel/ThreatIntelServiceTest.java) | Resilience / Provider | `NOT_CONFIGURED` state handling, HTTP timeout fallback, 429 rate limit fallback, graceful degradation without breaking core analysis. |

---

### 2.2 Frontend Test Suite (`frontend/src/`)

Frontend unit tests use **Vitest** for fast, native Vite-compatible testing:

| Test File | Target Module | Key Validations |
| :--- | :--- | :--- |
| [`dateUtils.test.js`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/frontend/src/utils/dateUtils.test.js) | `dateUtils.js` | Formatting ISO dates, calculating relative timestamps ("5m ago", "2d ago"), risk level badge color mapping, and localStorage key sanitization. |

---

### 2.3 ML Service Test Suite (`ml-service/`)

Python microservice tests use **pytest** and FastAPI's `TestClient`:

| Test File | Target Endpoint | Key Validations |
| :--- | :--- | :--- |
| [`test_ml_service.py`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/ml-service/test_ml_service.py) | `/health`, `/predict/url`, `/predict/phishing` | Service health status, model artifact loading, deterministic scoring on known features, payload validation (missing/invalid fields), boundary checking (0.0 to 1.0 probability). |

---

## 3. Database Test Strategy

To ensure zero dependencies on live external infrastructure during automated testing and CI runs:
- **Production / Docker**: Uses MySQL 8.0 with InnoDB and connection pooling.
- **Automated Tests**: Utilizes an isolated, transient **H2 in-memory database** operating in MySQL compatibility mode.

Configuration located in [`backend/src/test/resources/application.properties`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/test/resources/application.properties):

```properties
spring.datasource.url=jdbc:h2:mem:nexus_test_db;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=TRUE
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

### Benefits:
1. **Hermetic & Isolated**: Tests execute independently without state pollution.
2. **Speed**: Eliminates network and disk I/O overhead.
3. **No External Dependencies**: CI runners do not need a running MySQL service for unit/service test phases.

---

## 4. Security & Privacy Test Guardrails

Automated test suites explicitly enforce the following cybersecurity and privacy properties:

1. **Zero Credential / Secret Exposure**:
   - Tests assert that `User` DTOs and API responses never serialize password hashes or raw secrets.
   - JWT secrets are loaded via environment variables and never logged.
2. **Multi-Tenant Ownership (IDOR Prevention)**:
   - Tests explicitly simulate cross-user access attempts to ensure security history is partitioned strictly by authenticated user ID.
3. **Zero Persistence of Sensitive Content**:
   - Scanned passwords, raw uploaded QR images, and sensitive phishing email text are processed in memory and never persisted in database scan logs.
4. **No Automated Egress / SSRF Protection**:
   - URL risk analysis is strictly passive heuristic and metadata-driven; no automated HTTP GET/POST requests are made to user-supplied targets during analysis.
5. **Mocked Threat Intelligence**:
   - Third-party APIs (e.g. VirusTotal) are never contacted in CI or unit tests. The threat intelligence client is either disabled (`enabled=false`) or simulated using deterministic mock responses.

---

## 5. Local Test Execution Commands

### 5.1 Running Backend Tests
```bash
cd backend
# Run all unit, service, and security tests
mvn clean test

# Run a specific test class
mvn test -Dtest=TenantOwnershipTest
```

### 5.2 Running Frontend Tests
```bash
cd frontend
# Run Vitest test runner
npm test

# Build production bundle
npm run build
```

### 5.3 Running ML Service Tests
```bash
cd ml-service
# Activate virtual environment if configured
pytest test_ml_service.py -v
```

---

## 6. GitHub Actions CI Pipeline

The CI workflow is defined in [`.github/workflows/ci.yml`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/.github/workflows/ci.yml) and executes on every `push` and `pull_request` targeting `main`, `master`, or `develop`.

### Pipeline Stages:

```
[ Push / PR Event ]
        │
        ├───► [ Job 1: Backend (Java 17 + Maven + H2) ]
        │         ├── Set up OpenJDK 17 & Maven cache
        │         ├── Run Unit & Security Tests (`mvn clean test`)
        │         └── Package Production JAR (`mvn package -DskipTests`)
        │
        ├───► [ Job 2: Frontend (Node 20 + Vite) ]
        │         ├── Set up Node 20 & npm cache
        │         ├── Install dependencies (`npm install`)
        │         ├── Run Unit Tests (`npm test`)
        │         └── Build Production Bundle (`npm run build`)
        │
        ├───► [ Job 3: ML Service (Python 3.11 + FastAPI) ]
        │         ├── Set up Python 3.11 & pip cache
        │         ├── Install requirements (`pip install -r requirements.txt`)
        │         └── Run Pytest Suite (`pytest test_ml_service.py -v`)
        │
        └───► [ Job 4: Docker Multi-Stage Build Validation ]
                  ├── Wait for Jobs 1, 2, 3 to succeed
                  ├── Lint Docker Compose config (`docker compose config`)
                  └── Build Production Containers (`docker compose build`)
```

---

## 7. Continuous Integration Best Practices

- **Concurrency Control**: Redundant builds on the same branch/PR are automatically cancelled via `concurrency.cancel-in-progress`.
- **Dependency Caching**: Maven `.m2`, npm `node_modules`, and Python pip wheels are cached across CI runs for sub-2-minute pipeline execution.
- **Fail-Fast Policy**: Any test assertion failure immediately breaks the build and prevents merge.
