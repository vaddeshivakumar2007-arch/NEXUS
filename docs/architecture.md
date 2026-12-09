# NEXUS — System Architecture & Design Specification

## 1. System Overview

**NEXUS** is architected as a modular, defense-in-depth cyber defense platform. It combines deterministic offline heuristics, external multi-vendor threat intelligence, and isolated machine learning inference into a unified explainable security assessment pipeline.

```mermaid
graph TD
    User([User / Browser])
    
    subgraph Public_Zone ["Public Ingress Zone"]
        Frontend["Frontend UI (React 18 + Vite + Nginx)\nPort: 3000"]
        Backend["Backend REST API (Spring Boot 3 / Java 17)\nPort: 8081"]
    end
    
    subgraph Security_Boundary ["Spring Security Filter Chain"]
        JWT["JwtAuthenticationFilter"]
        CORS["CORS Handler"]
        PassEnc["BCrypt Password Encoder"]
    end
    
    subgraph Core_Engines ["NEXUS Analysis & Defense Layer"]
        UrlEngine["URL Risk Engine (10 Heuristic Rules)"]
        PhishEngine["Phishing Message Analyzer (NLP Cues)"]
        QrEngine["QR Code Security Analyzer (ZXing RAM Decode)"]
        PassEngine["Password Analyzer (Entropy & Diversity)"]
        ThreatIntel["Threat Intelligence Layer (VirusTotal v3)"]
        MLClient["ML Risk Client (RestClient)"]
    end
    
    subgraph Isolated_Zone ["Internal Docker Network (No External Routing)"]
        MySQL[("MySQL 8.0 Database\nPort: 3306")]
        MLService["Python ML Microservice (FastAPI + Scikit-Learn)\nPort: 5000"]
    end

    User -->|HTTPS/HTTP| Frontend
    User -->|REST API / JWT| Backend
    Frontend -->|API Requests| Backend
    Backend --> Security_Boundary
    Security_Boundary --> Core_Engines
    
    PhishEngine -->|Reuses Link Inspection| UrlEngine
    QrEngine -->|Reuses Extracted URL Inspection| UrlEngine
    UrlEngine --> ThreatIntel
    UrlEngine --> MLClient
    
    MLClient -->|HTTP / Loopback Only| MLService
    Backend -->|JPA / Hibernate| MySQL
```

---

## 2. Frontend Architecture (React 18 + Vite)

The frontend is a responsive Single-Page Application (SPA) built with vanilla CSS tokens, modular layout components, and a centralized Axios client.

```mermaid
graph LR
    subgraph Presentation_Layer ["React Presentation Layer"]
        Pages["Pages (Dashboard, URL, Phishing, QR, Password, History, Auth)"]
        Components["Reusable UI Components (ScoreMeter, SignalsList, PageHeader, NoticeBanner)"]
    end
    
    subgraph State_And_Routing ["State & Navigation"]
        Router["React Router v6 (Protected Routes)"]
        AuthContext["AuthContext (JWT Token & User Session)"]
    end
    
    subgraph API_Integration ["Centralized Service Layer"]
        AxiosInstance["Centralized Axios Client (api.js)"]
        AuthInterceptor["Bearer Token Request Interceptor"]
        ErrInterceptor["Uniform Error & 401 Session Interceptor"]
        Services["Domain Services (urlService, phishingService, qrService, passwordService, dashboardService, authService)"]
    end

    Pages --> Components
    Pages --> Router
    Router --> AuthContext
    Pages --> Services
    Services --> AxiosInstance
    AxiosInstance --> AuthInterceptor
    AxiosInstance --> ErrInterceptor
```

### Key Frontend Principles:
1. **Zero Secret Exposure:** Only public endpoints (`VITE_API_BASE_URL`) are read via `import.meta.env`.
2. **Deterministic Interception:** Automatically injects JWT Bearer tokens and purges expired sessions on HTTP 401.
3. **Responsive Cybersecurity Design:** Custom dark-mode theme utilizing CSS variables (`--bg-primary`, `--accent-cyan`, `--status-critical-bg`).

---

## 3. Backend Architecture (Java 17 + Spring Boot 3)

The backend follows a layered architecture with constructor dependency injection and stateless session management.

```mermaid
graph TD
    subgraph Web_Layer ["1. Web & Controller Layer"]
        AuthCtrl["AuthController (/api/auth)"]
        UserCtrl["UserController (/api/user)"]
        DashCtrl["DashboardController (/api/dashboard)"]
        UrlCtrl["UrlRiskController (/api/url)"]
        PhishCtrl["PhishingController (/api/phishing)"]
        QrCtrl["QrSecurityController (/api/qr)"]
        PassCtrl["PasswordAnalysisController (/api/password)"]
        HealthCtrl["HealthController (/api/health)"]
    end

    subgraph Service_Layer ["2. Application & Business Services"]
        AuthSvc["AuthService"]
        UserSvc["UserService"]
        DashSvc["DashboardService"]
        UrlSvc["UrlAnalysisService"]
        PhishSvc["PhishingAnalyzerService"]
        QrSvc["QrSecurityService"]
        PassSvc["PasswordAnalyzerService"]
        ThreatIntelSvc["ThreatIntelligenceService"]
        MlSvc["MlRiskService"]
    end

    subgraph Engine_Layer ["3. Explainable Risk Engines"]
        UrlRiskEngine["UrlRiskEngine"]
        PhishingEngine["PhishingAnalysisEngine"]
        PasswordEngine["PasswordAnalysisEngine"]
        QrDecoder["QrDecoder (ZXing)"]
    end

    subgraph Persistence_Layer ["4. Data Access Layer"]
        UserRepo["UserRepository"]
        UrlRepo["UrlAnalysisRepository"]
        PhishRepo["PhishingAnalysisRepository"]
        QrRepo["QrAnalysisRepository"]
    end

    Web_Layer --> Service_Layer
    Service_Layer --> Engine_Layer
    Service_Layer --> Persistence_Layer
```

---

## 4. Multi-Layer URL Risk Defense Pipeline

```mermaid
flowchart TD
    InputURL["Raw Target URL"] --> Extract["UrlFeatureExtractor (RFC 3986 Parsing)"]
    Extract --> FeatStruct["UrlFeatures Object (17 Metrics)"]
    
    FeatStruct --> L1["Layer 1: Local Rule Engine (10 Modular Security Rules)"]
    L1 --> ScoreL1["Baseline Score (0 - 100)"]
    
    ScoreL1 --> L2["Layer 2: Threat Intelligence Layer (ThreatIntelligenceService)"]
    L2 --> Cache{"In-Memory Cache (TTL: 10m)?"}
    Cache -- Hit --> CachedResult["Cached Vendor Reputation"]
    Cache -- Miss --> VT["VirusTotal API v3 (RFC 4648 Base64URL)"]
    VT --> CachedResult
    CachedResult --> ScoreL2["Calibrated Score after Threat Intel"]
    
    ScoreL2 --> L3["Layer 3: ML Risk Intelligence (MlRiskService)"]
    L3 --> MLMicroservice["Python FastAPI Microservice (Random Forest v1)"]
    MLMicroservice --> ScoreL3["Calibrated Final Score (0 - 100)"]
    
    ScoreL3 --> Synth["Synthesis & Human-Readable Explainability"]
    Synth --> Response["UrlAnalysisResponse (Score, Risk Level, Reasons, Recommendation)"]
```

---

## 5. Phishing & QR Code Pipeline Reusability

To maintain single-responsibility principles and prevent duplicate security logic:
- **Phishing Analyzer ([`SuspiciousLinkRule.java`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/main/java/com/nexus/backend/phishing/rule/SuspiciousLinkRule.java)):** Extracts links from messages and evaluates them through `UrlRiskEngine.analyze()`.
- **QR Analyzer ([`QrSecurityService.java`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/backend/src/main/java/com/nexus/backend/qr/service/QrSecurityService.java)):** Decodes QR images in RAM and routes detected destination URLs through `UrlRiskEngine.analyze()`.

```mermaid
graph TD
    PhishMsg["Phishing Message Input"] --> ExtractURLs["Extract Embedded URLs"]
    ExtractURLs --> SharedUrlEngine["UrlRiskEngine.analyze()"]
    
    QRImg["QR Code Image Upload"] --> ZXingDecode["Safe In-Memory QR Decoder"]
    ZXingDecode --> Classify{"Content Type?"}
    Classify -- URL Destination --> SharedUrlEngine
    Classify -- Wi-Fi / vCard / SMS --> SpecializedEvaluator["Specialized Payload Evaluator"]
    
    SharedUrlEngine --> UnifiedResult["Unified Security Evaluation & Signals"]
```

---

## 6. Database Entity-Relationship Architecture

```mermaid
erDiagram
    USERS ||--o{ URL_ANALYSIS : "owns"
    USERS ||--o{ PHISHING_ANALYSIS : "owns"
    USERS ||--o{ QR_ANALYSIS : "owns"

    USERS {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR full_name
        DATETIME created_at
    }

    URL_ANALYSIS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR url
        INT risk_score
        VARCHAR risk_level
        TEXT reasons_json
        TEXT recommendation
        DATETIME analyzed_at
    }

    PHISHING_ANALYSIS {
        BIGINT id PK
        BIGINT user_id FK
        INT risk_score
        VARCHAR risk_level
        INT message_length
        INT extracted_urls_count
        TEXT reasons_json
        TEXT recommendation
        DATETIME analyzed_at
    }

    QR_ANALYSIS {
        BIGINT id PK
        BIGINT user_id FK
        INT risk_score
        VARCHAR risk_level
        VARCHAR decoded_content_type
        TEXT reasons_json
        TEXT recommendation
        DATETIME analyzed_at
    }
```

> **Privacy Guarantee:** Passwords, original uploaded QR image binary bytes, and full raw phishing email bodies are **never persisted** to MySQL.

---

## 7. Container Isolation & Deployment Architecture

```mermaid
graph TD
    subgraph Host_Egress ["Host Network"]
        BrowserClient["User Web Browser"]
    end

    subgraph Docker_Compose ["Docker Compose Orchestration"]
        subgraph Public_Net ["nexus-public Network (Bridge)"]
            FrontendCont["nexus-frontend (Nginx :80 -> Host:3000)"]
            BackendCont["nexus-backend (Spring Boot :8081 -> Host:8081)"]
        end

        subgraph Private_Net ["nexus-internal Network (internal: true)"]
            MySQLCont[("nexus-mysql (MySQL :3306)")]
            MLCont["nexus-ml-service (FastAPI :5000)"]
        end
        
        Vol[("nexus_mysql_data (Persistent Named Volume)")]
    end

    BrowserClient -->|HTTP :3000| FrontendCont
    BrowserClient -->|REST :8081| BackendCont
    FrontendCont -.->|Optional API Proxy| BackendCont
    BackendCont -->|Internal TCP 3306| MySQLCont
    BackendCont -->|Internal HTTP 5000| MLCont
    MySQLCont --> Vol
```
