# NEXUS — Intelligent Personal Cyber Defense Platform

[![CI Pipeline](https://github.com/nexus/nexus-cyber-defense/actions/workflows/ci.yml/badge.svg)](https://github.com/nexus/nexus-cyber-defense/actions/workflows/ci.yml)
[![Java: 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot: 3.x](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React: 18](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![MySQL: 8.0](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Python: 3.11](https://img.shields.io/badge/Python-3.11-3776AB?logo=python&logoColor=white)](https://www.python.org/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.110-009688?logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com/)
[![Docker: Compose](https://img.shields.io/badge/Docker-Multi--Container-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](https://opensource.org/licenses/MIT)

> **NEXUS** is an enterprise-grade, explainable personal cyber defense platform. It equips individuals and security operations teams with multi-vector threat inspection across destination links, phishing messages, QR code payloads, and password credentials through deterministic heuristic rules, multi-vendor threat intelligence, and isolated machine learning risk estimation.

---

## Table of Contents
- [1. Problem Statement](#1-problem-statement)
- [2. Key Features](#2-key-features)
- [3. System Architecture](#3-system-architecture)
- [4. Multi-Layer URL Risk Defense Pipeline](#4-multi-layer-url-risk-defense-pipeline)
- [5. Technology Stack](#5-technology-stack)
- [6. Project Structure](#6-project-structure)
- [7. Security Architecture & Threat Model](#7-security-architecture--threat-model)
- [8. Analyzer Overview](#8-analyzer-overview)
- [9. REST API & Swagger Documentation](#9-rest-api--swagger--openapi-documentation)
- [10. Portfolio & Interview Resources](#10-portfolio--interview-resources)
- [11. Screenshots](#11-screenshots)
- [12. Demo Flow (2–3 Minutes)](#12-demo-flow-23-minutes)
- [13. Local Development Setup](#13-local-development-setup)
- [14. Production Deployment & Docker Setup](#14-production-deployment--docker-setup)
- [15. Environment Variables](#15-environment-variables)
- [16. Automated Testing & CI/CD](#16-automated-testing--cicd)
- [17. Security & Privacy Guarantees](#17-security--privacy-guarantees)
- [18. Future Roadmap](#18-future-roadmap)
- [19. License](#19-license)

---

## 1. Problem Statement

Modern cyber threats increasingly target personal end-users through fragmented, deceptive attack vectors:
- **Obfuscated & Malicious URLs:** Attackers deploy homoglyphs, IP address hostnames, deep subdomain nesting, and open redirects to bypass basic reputation lists.
- **Phishing & Social Engineering:** High-pressure linguistic cues and brand impersonation lure victims into credential submission.
- **Quishing (QR Code Phishing):** Encoded QR destinations conceal malicious links and rogue Wi-Fi/SMS configurations from visual inspection.
- **Weak & Compromised Passwords:** Predictable dictionary patterns and low-entropy credentials remain the leading initial access vector.
- **The "Black Box" Problem:** Traditional tools provide binary "safe/unsafe" flags without explainability or actionable mitigation guidance.

**NEXUS solves this by providing a unified, multi-vector personal defense platform featuring deterministic, explainable security scoring grounded in privacy and zero unsolicited network egress.**

---

## 2. Key Features

- 🌐 **Explainable URL Risk Engine:** Deterministic RFC 3986 feature extraction with 10 modular security rules evaluating transport encryption, IP hosts, subdomain depth, percent-encoding, and credential keywords.
- 🎣 **Phishing Message Analyzer:** Evaluates high-pressure artificial urgency cues, financial triggers, and automatically extracts and analyzes embedded links via the URL engine.
- 📱 **QR Code Security Analyzer:** Safely decodes uploaded QR images in RAM (using ZXing) to classify and assess encoded URLs, Wi-Fi configs, vCards, SMS, and mailto triggers.
- 🔑 **Password Security Analyzer:** Calculates real-time Shannon entropy, character diversity, dictionary roots, and sequential patterns with zero server-side persistence.
- 🛡️ **Threat Intelligence Layer:** Multi-vendor reputation lookup via VirusTotal API v3 with in-memory caching and non-blocking failure tolerance.
- 🤖 **ML-Based Risk Intelligence:** Isolated Python FastAPI microservice running an interpretable Random Forest classifier (`nexus-url-rf-v1.0.0`) trained on benchmark cybersecurity datasets.
- 📊 **Unified Security Dashboard:** Aggregates real-time telemetry, risk distributions, and recent multi-vector scan histories.
- 📜 **Tenant-Isolated History:** Paginated, filterable audit trail for authenticated users with strict ownership verification.

---

## 3. System Architecture

```mermaid
graph TD
    User([User Web Browser])
    
    subgraph Public_Network ["nexus-public Network (Bridge)"]
        Frontend["React 18 Frontend UI (Nginx)\nPort: 3000"]
        Backend["Spring Boot 3 REST API (Java 17)\nPort: 8081"]
    end
    
    subgraph Security_Layer ["Security & Authentication Boundary"]
        JWT["JwtAuthenticationFilter (HMAC-SHA256)"]
        BCrypt["BCrypt Password Encoder"]
        CORS["Configurable CORS Whitelist"]
    end
    
    subgraph Core_Engines ["NEXUS Analysis & Defense Layer"]
        UrlEngine["URL Risk Engine (10 Modular Rules)"]
        PhishEngine["Phishing Message Analyzer"]
        QrEngine["QR Code Security Analyzer"]
        PassEngine["Password Analyzer (In-Memory)"]
        ThreatIntel["Threat Intelligence Layer (VirusTotal v3)"]
        MLClient["ML Risk Client (RestClient)"]
    end
    
    subgraph Internal_Network ["nexus-internal Network (Isolated)"]
        MySQL[("MySQL 8.0 Database\nPort: 3306")]
        MLService["Python ML Microservice (FastAPI)\nPort: 5000"]
    end

    User -->|HTTP :3000| Frontend
    User -->|REST :8081| Backend
    Frontend -->|API Requests| Backend
    Backend --> Security_Layer
    Security_Layer --> Core_Engines
    
    PhishEngine -->|Reuses Link Inspection| UrlEngine
    QrEngine -->|Reuses URL Inspection| UrlEngine
    UrlEngine --> ThreatIntel
    UrlEngine --> MLClient
    
    MLClient -->|HTTP / Internal| MLService
    Backend -->|JPA / Hibernate| MySQL
```

---

## 4. Multi-Layer URL Risk Defense Pipeline

$$\text{Final Risk Score} = f(S_{\text{local}}, S_{\text{threat\_intel}}, S_{\text{ml}})$$

```mermaid
flowchart LR
    Input["Target URL"] --> L1["1. Local Heuristics\n(10 Rules Baseline)"]
    L1 --> L2["2. Threat Intelligence\n(VirusTotal v3 + Cache)"]
    L2 --> L3["3. ML Intelligence\n(Random Forest v1)"]
    L3 --> Synthesis["Unified Synthesis &\nExplainable Reasons"]
    Synthesis --> Output["Final Score: 0-100\nRisk Level & Recommendation"]
```

1. **Layer 1 — Local Deterministic Rules ($S_{\text{local}} \in [0, 100]$):** Evaluates structural, protocol, host, and obfuscation heuristics.
2. **Layer 2 — Threat Intelligence ($S_{\text{ti}}$):** Malicious telemetry escalates risk: $\min(100, \max(S_{\text{local}} + 40, 85))$.
3. **Layer 3 — Machine Learning ($S_{\text{final}}$):** High phishing probability ($P \ge 0.85$) adds bounded calibration: $\min(100, \max(S_{\text{ti}} + 15, 65))$.

---

## 5. Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend REST API** | Java 17, Spring Boot 3.x, Spring Security 6, JJWT 0.12, Spring Data JPA, Hibernate, ZXing 3.5 |
| **Frontend SPA** | React 18, JavaScript (ES6+), Vite 5, React Router 6, Axios, Lucide React, CSS Custom Properties |
| **ML Microservice** | Python 3.11, FastAPI, Scikit-Learn 1.4, Uvicorn, Pydantic 2, NumPy, Joblib |
| **Database & Persistence**| MySQL 8.0, Persistent Docker Named Volumes |
| **Containerization** | Docker, Docker Compose, Multi-Stage Builds, Eclipse Temurin 17 JRE, Nginx 1.25 Alpine |
| **Testing Tools** | JUnit 5, Mockito, Spring Boot Test, Pytest, HTTPX, RestClient Test |

---

## 6. Project Structure

```
NEXUS/
├── backend/                  # Java 17 + Spring Boot 3 REST API
│   ├── src/main/java/        # Security, controllers, engines, threat intel, ML client
│   ├── src/main/resources/   # Application properties & configurations
│   ├── src/test/java/        # Comprehensive unit & integration test suites
│   ├── Dockerfile            # Multi-stage Maven + Temurin 17 JRE Dockerfile
│   └── pom.xml               # Maven dependency manifest
├── frontend/                 # React 18 + Vite Web Application
│   ├── src/components/       # Modular UI components, score meters, signal lists
│   ├── src/pages/            # Dashboard, Analyzers, History, Auth pages
│   ├── src/services/         # Centralized Axios API integration layer
│   ├── nginx.conf            # Production SPA routing & security headers config
│   ├── Dockerfile            # Multi-stage Node.js build + Nginx Alpine runtime
│   └── package.json          # Node dependencies
├── ml-service/               # Python ML Risk Intelligence Microservice
│   ├── app.py                # FastAPI inference server (/health, /predict)
│   ├── feature_extractor.py  # RFC 3986 deterministic 17-feature extractor
│   ├── model_loader.py       # Model wrapper, probability calibration, explainability
│   ├── train.py              # Reproducible training pipeline on ISCX-URL2016 benchmark
│   ├── models/               # Serialized Random Forest model & metadata JSON
│   ├── Dockerfile            # Production Python 3.11-slim Dockerfile
│   └── requirements.txt      # Python dependencies
├── docs/                     # Technical specifications & documentation
│   ├── architecture.md       # Comprehensive System Architecture & Design
│   ├── api-documentation.md  # Full REST API Reference & Request/Response Schemas
│   ├── security.md           # Security Architecture, Privacy Guarantees & Threat Model
│   ├── deployment.md         # Production Docker Deployment & Configuration Guide
│   ├── threat-intelligence.md# Threat Intelligence Architecture & VirusTotal v3 Spec
│   ├── ml-risk-engine.md     # ML Model Architecture, Evaluation & Feature Spec
│   ├── development.md        # Local Developer Setup & Contribution Guidelines
│   └── screenshots/          # UI/UX screenshot gallery references
├── docker-compose.yml        # Multi-container orchestration specification
├── .env.example              # Environment variables template with safe placeholders
├── .gitignore                # Root gitignore excluding secrets, build outputs & caches
└── README.md                 # Primary platform documentation
```

---

## 7. Security Architecture & Threat Model

- **Stateless JWT Authentication:** Cryptographically signed tokens (HMAC-SHA256) with 24-hour expiration. Zero server-side session state.
- **BCrypt Password Hashing:** Salted hashes generated via `BCryptPasswordEncoder`. Raw passwords are never stored.
- **Tenant Ownership Verification (IDOR Defense):** Queries execute `findByIdAndUser(id, authenticatedUser)`, returning 404 on unauthorized cross-tenant requests.
- **SSRF Immunity:** Target URLs are treated strictly as passive data. The backend **never** opens, resolves DNS, follows redirects, or downloads assets from user links.
- **Zero Sensitive Data Persistence:** Passwords, uploaded QR image bytes, and raw phishing messages are evaluated in RAM and **never stored in the database**.
- **Configurable CORS Whitelist:** Prohibits wildcard (`*`) origins with credentials.

---

## 8. Analyzer Overview

| Analyzer | Target Input | Primary Outputs | Security & Defense Purpose |
| :--- | :--- | :--- | :--- |
| **URL Risk Engine** | Destination URL String | Score (0–100), Level, Signals, Recommendation | Identifies homoglyph spoofing, raw IP hosts, evasion characters, and malicious vendor consensus. |
| **Phishing Analyzer** | Suspicious Text Message | Score (0–100), Level, Linguistic Cues, Extracted Links | Detects artificial urgency, financial lures, and cascades embedded links to the URL Risk Engine. |
| **QR Code Analyzer** | QR Image (PNG/JPG/WebP) | Decoded Content, Content Type, Risk Assessment | Decodes QR matrix in RAM; routes web links to the URL engine; audits Wi-Fi, vCard, and SMS payloads. |
| **Password Analyzer**| Candidate Password String| Entropy, Strength Level, Diversity, Vulnerabilities | Evaluates Shannon entropy, dictionary roots, and sequential patterns in RAM with zero storage. |

---

## 9. REST API & Swagger / OpenAPI Documentation

NEXUS provides an interactive **Swagger UI** and OpenAPI 3.0 specification for testing all endpoints directly in the browser:

- **Swagger UI Interactive Console:** [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)
- **OpenAPI 3.0 JSON Schema:** [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)

### API Endpoint Summary

| Method | Endpoint | Auth | Purpose |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Registers a new user account with BCrypt hashing |
| `POST` | `/api/auth/login` | Public | Authenticates credentials and returns signed JWT |
| `GET` | `/api/user/me` | JWT | Returns current authenticated user profile |
| `GET` | `/api/dashboard` | JWT | Aggregates risk telemetry, module counts, and recent activity |
| `POST` | `/api/url/analyze` | JWT | Evaluates URL risk (Passive text analysis; zero auto-opening) |
| `GET` | `/api/url/history` | JWT | Returns paginated URL scan history for user |
| `GET` | `/api/url/history/{id}`| JWT | Returns specific URL scan record by ID (Tenant isolated) |
| `POST` | `/api/phishing/analyze` | JWT | Evaluates phishing message cues (Zero raw text storage) |
| `GET` | `/api/phishing/history` | JWT | Returns paginated phishing scan history for user |
| `GET` | `/api/phishing/history/{id}` | JWT | Returns specific phishing scan record by ID |
| `POST` | `/api/qr/analyze` | JWT | Decodes QR image via multipart form (Zero image storage) |
| `GET` | `/api/qr/history` | JWT | Returns paginated QR scan history for user |
| `GET` | `/api/qr/history/{id}` | JWT | Returns specific QR scan record by ID |
| `POST` | `/api/password/analyze`| JWT | Evaluates entropy & patterns in RAM (Zero storage/logging) |
| `GET` | `/api/health` | Public | Returns backend service liveness status and version |

*Comprehensive request/response schemas, DTO models, and error structures are documented in [`docs/api-documentation.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/api-documentation.md).*

---

## 10. Portfolio & Interview Resources

For hiring managers, engineering recruiters, and technical interviewers, NEXUS provides complete demonstration and interview documentation:

| Resource | Document Link | Description |
| :--- | :--- | :--- |
| **3-Minute Live Demo Script** | [`docs/demo-script.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/demo-script.md) | Timed, spoken dialogue walkthrough across all four security analyzers. |
| **Technical Interview Guide** | [`docs/interview-preparation.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/interview-preparation.md) | Deep Q&A covering Spring Boot, Security, SSRF/IDOR, Shannon entropy, and ML. |
| **Live Demo Runbook & Checklist** | [`docs/live-demo-checklist.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/live-demo-checklist.md) | Pre-flight verifications, seed test data, and troubleshooting matrix. |
| **Mermaid Architecture Spec** | [`docs/architecture.mmd`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/architecture.mmd) | Formal architectural model mapping React, Spring Boot, MySQL, and ML tiers. |
| **Screenshots & Capture Runbook**| [`docs/screenshots/README.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/screenshots/README.md) | 10-point UI screenshot inventory and privacy capture guidelines. |

---

## 11. Screenshots

The NEXUS user interface is built with a responsive cybersecurity SaaS design system:

| View | Screenshot Artifact | Status |
| :--- | :--- | :--- |
| **01. Login Page** | `docs/screenshots/01_login_page.png` | *(Runbook Ready)* |
| **02. Registration Page** | `docs/screenshots/02_register_page.png` | *(Runbook Ready)* |
| **03. Security Dashboard** | `docs/screenshots/03_dashboard_overview.png` | *(Runbook Ready)* |
| **04. URL Risk Engine Result** | `docs/screenshots/04_url_analyzer_result.png` | *(Runbook Ready)* |
| **05. Phishing Analysis Result**| `docs/screenshots/05_phishing_analyzer_result.png` | *(Runbook Ready)* |
| **06. QR Code Analysis Result**| `docs/screenshots/06_qr_analyzer_result.png` | *(Runbook Ready)* |
| **07. Password Strength Result**| `docs/screenshots/07_password_analyzer_result.png` | *(Runbook Ready)* |
| **08. Unified Security History**| `docs/screenshots/08_security_history.png` | *(Runbook Ready)* |
| **09. Swagger UI Console** | `docs/screenshots/09_swagger_ui.png` | *(Runbook Ready)* |
| **10. Application Architecture** | `docs/screenshots/10_application_architecture.png` | *(Runbook Ready)* |

---

## 12. Demo Flow (2–3 Minutes)

1. **Authentication:** Register a new user at `/register` or login at `/login` to acquire a JWT token.
2. **Dashboard Overview:** View aggregated metrics at `/dashboard` (total scans, risk distribution gauge, and recent activity).
3. **URL Risk Analysis:** Navigate to `/url-analyzer`, test a sample link (e.g., `http://192.168.1.10/login`), and inspect the multi-layer explainable signals list.
4. **Phishing Analysis:** Navigate to `/phishing-analyzer`, paste a high-urgency message containing an embedded link, and observe composite social engineering scoring.
5. **QR Code Security:** Navigate to `/qr-analyzer`, upload a QR image, and review in-memory classification (URL, Wi-Fi, or vCard) with actionable recommendations.
6. **Password Strength:** Navigate to `/password-analyzer`, enter a test password, and review real-time Shannon entropy and vulnerability detection.
7. **Audit Trail:** Navigate to `/history` to review paginated, multi-vector historical records.

---

## 13. Local Development Setup

### 1. Database (MySQL 8.0)
```sql
CREATE DATABASE nexus_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Python ML Microservice
```bash
cd ml-service
python -m venv venv
# Linux/macOS: source venv/bin/activate | Windows: .\venv\Scripts\Activate.ps1
pip install -r requirements.txt
python app.py
```

### 3. Spring Boot Backend
```bash
cd backend
mvn spring-boot:run
```

### 4. React Frontend
```bash
cd frontend
npm install
npm run dev
```

---

## 14. Production Deployment & Docker Setup

NEXUS supports multi-container containerization via Docker Compose as well as zero-cost multi-cloud hosting (Vercel + Render + Aiven Free MySQL). For comprehensive cloud provider setup blueprints, environment configurations, and verification runbooks, see [`docs/deployment.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/deployment.md).

### Local & VPS Docker Quickstart
```bash
# 1. Copy environment template
cp .env.example .env

# 2. Build multi-stage production images
docker compose build

# 3. Launch all services in background
docker compose up -d

# 4. Verify health of all services
docker compose ps
```

- **Frontend:** [http://localhost:3000](http://localhost:3000)
- **Backend Health Check:** [http://localhost:8081/api/health](http://localhost:8081/api/health)
- **Swagger UI Console:** [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)

---

## 15. Environment Variables

| Variable | Default (Local) | Docker Value | Purpose |
| :--- | :--- | :--- | :--- |
| `DB_NAME` | `nexus_db` | `nexus_db` | MySQL database name |
| `DB_USERNAME` | `root` | `nexus_user` | Application MySQL user |
| `DB_PASSWORD` | `Shiva@2007` | `nexus_db_password_2026` | Application MySQL password |
| `NEXUS_JWT_SECRET` | *Dev Hex Secret* | *Injected via .env* | 256-bit HMAC SHA key for JWT signing |
| `NEXUS_CORS_ALLOWED_ORIGINS`| `http://localhost:5173,...` | `http://localhost:3000,...` | Whitelisted browser CORS origins |
| `NEXUS_THREAT_INTEL_ENABLED`| `false` | `false` | VirusTotal API toggle |
| `NEXUS_ML_ENABLED` | `false` | `true` | Machine Learning inference toggle |
| `NEXUS_ML_SERVICE_URL` | `http://localhost:5000`| `http://ml-service:5000` | Internal URL to Python ML service |

---

## 16. Automated Testing & CI/CD

NEXUS employs an automated multi-tier testing pipeline across backend services, frontend components, and machine learning microservices. For full architecture details and security test guarantees, see [`docs/testing.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/testing.md).

### Run Backend Unit & Security Tests
```bash
cd backend
mvn clean test
```

### Run Frontend Unit Tests
```bash
cd frontend
npm test
```

### Run Python ML Microservice Tests
```bash
cd ml-service
pytest test_ml_service.py -v
```

### GitHub Actions CI Pipeline
The automated CI workflow [`.github/workflows/ci.yml`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/.github/workflows/ci.yml) validates all three tiers on every push and pull request.

---

## 17. Security & Privacy Guarantees

NEXUS is architected according to strict privacy and least-privilege principles. For full threat model details and the Step 37 security audit report, see [`docs/security.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/security.md) and [`docs/security-audit.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/security-audit.md).

1. **Passwords Never Stored:** Analyzed passwords are evaluated strictly in volatile RAM and immediately discarded.
2. **Messages Not Persisted:** Phishing email texts are not stored in the database; only character counts and extracted URL metrics are saved.
3. **QR Images Not Persisted:** Uploaded image files are decoded in-memory via streams; no image bytes or files are saved to disk or database.
4. **Passive Link Analysis (Zero SSRF):** Destination links are evaluated purely as textual data; NEXUS never opens, fetches, or pings target hosts.
5. **Tenant Isolation (IDOR Defense):** All historical records enforce foreign-key user ownership checks.
6. **Hardened HTTP Headers:** Enforces `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, and `Referrer-Policy: strict-origin-when-cross-origin`.

---

## 18. Future Roadmap

- [ ] **Batch URL & Message Scanner:** Support bulk ingestion and CSV export for security operations triage.
- [ ] **Custom Threat Intel Feeds:** Direct integration with MISP, AlienVault OTX, and URLhaus.
- [ ] **Browser Extension Companion:** On-the-fly URL inspection directly inside Chrome and Firefox.
- [ ] **Database Migration Tooling:** Integration of Liquibase / Flyway for automated enterprise schema versioning.

---

## 19. License

This project is licensed under the [MIT License](LICENSE) — see the LICENSE file for details.
