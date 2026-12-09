# NEXUS — REST API Reference & OpenAPI Specification

This document details the REST API specifications, interactive OpenAPI/Swagger UI endpoints, authentication schemas, and request/response contracts for the **NEXUS Intelligent Personal Cyber Defense Platform**.

---

## 1. OpenAPI 3.0 & Interactive Swagger UI

NEXUS integrates **Springdoc OpenAPI 3.0** with an interactive Swagger UI for testing and exploring API endpoints:

- **Interactive Swagger UI:** [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html) *(or [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html))*
- **OpenAPI 3.0 JSON Specification:** [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)
- **Base API Path:** `http://localhost:8081/api`

### 1.1 Testing Authenticated Endpoints in Swagger UI
1. Navigate to `POST /api/auth/login` or `POST /api/auth/register` in Swagger UI.
2. Submit valid credentials and copy the returned `token` string from the JSON response.
3. Click the green **Authorize** button at the top right of the Swagger UI page.
4. Enter `Bearer <your_token>` (or just the token string) in the `Value` input field and click **Authorize**.
5. All subsequent test requests made from the Swagger interface will automatically attach the `Authorization: Bearer <JWT>` header.

---

## 2. API Groups

Endpoints are categorized into logical security groups:

| Group Tag | Path Pattern | Scope & Functionality |
| :--- | :--- | :--- |
| **1. Authentication** | `/api/auth/**` | User registration, credential authentication, and JWT token issuance. |
| **2. User Profile** | `/api/user/**` | Authenticated user profile retrieval and metadata. |
| **3. URL Risk Analyzer** | `/api/url/**` | Heuristic URL threat scoring, IP detection, explainability breakdown, and scan history. |
| **4. Phishing Message Analyzer** | `/api/phishing/**` | Text analysis for urgency, credential theft, and wire transfers (zero raw text storage). |
| **5. QR Code Security Analyzer** | `/api/qr/**` | In-memory multipart QR image decoding and payload risk evaluation (zero image persistence). |
| **6. Password Security Analyzer** | `/api/password/**` | Real-time Shannon entropy and vulnerability analysis (zero password storage). |
| **7. Security Dashboard** | `/api/dashboard/**` | Multi-module telemetry, risk severity distributions, and unified activity feed. |
| **8. System Health** | `/api/health` | Application liveness probe and version info. |

---

## 3. Endpoints Specification

### 3.1 Authentication

#### User Registration
- **Route:** `POST /api/auth/register`
- **Auth:** Public (None)
- **Headers:** `Content-Type: application/json`

**Request Body (`RegisterRequest`):**
```json
{
  "username": "security_analyst",
  "email": "analyst@nexus-defense.io",
  "password": "Str0ngP@ssw0rd!2026"
}
```

**Success Response (`201 Created` - `AuthResponse`):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "security_analyst",
  "email": "analyst@nexus-defense.io",
  "role": "ROLE_USER",
  "message": "User registered successfully."
}
```

**Error Responses:**
- `400 Bad Request`: Validation failure (e.g. invalid email format, password < 8 characters).
- `409 Conflict`: Email or username already registered.

---

#### User Login
- **Route:** `POST /api/auth/login`
- **Auth:** Public (None)
- **Headers:** `Content-Type: application/json`

**Request Body (`LoginRequest`):**
```json
{
  "email": "analyst@nexus-defense.io",
  "password": "Str0ngP@ssw0rd!2026"
}
```

**Success Response (`200 OK` - `AuthResponse`):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "security_analyst",
  "email": "analyst@nexus-defense.io",
  "role": "ROLE_USER",
  "message": "Authentication successful."
}
```

**Error Responses:**
- `400 Bad Request`: Missing email or password.
- `401 Unauthorized`: Invalid email or password.

---

### 3.2 User Profile

#### Get Current User Profile
- **Route:** `GET /api/user/me`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

**Success Response (`200 OK` - `UserProfileResponse`):**
```json
{
  "id": 1,
  "username": "security_analyst",
  "email": "analyst@nexus-defense.io",
  "role": "ROLE_USER",
  "createdAt": "2026-10-08T18:30:00Z"
}
```

---

### 3.3 Security Dashboard

#### Get Unified Dashboard Telemetry
- **Route:** `GET /api/dashboard`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

**Success Response (`200 OK` - `DashboardResponse`):**
```json
{
  "user": {
    "username": "security_analyst",
    "email": "analyst@nexus-defense.io",
    "role": "ROLE_USER"
  },
  "summary": {
    "totalScans": 142,
    "lowRiskScans": 85,
    "mediumRiskScans": 35,
    "highRiskScans": 18,
    "criticalScans": 4
  },
  "url": {
    "total": 60,
    "low": 35,
    "medium": 15,
    "high": 8,
    "critical": 2
  },
  "phishing": {
    "total": 48,
    "low": 28,
    "medium": 12,
    "high": 6,
    "critical": 2
  },
  "qr": {
    "total": 34,
    "low": 22,
    "medium": 8,
    "high": 4,
    "critical": 0
  },
  "recentActivities": [
    {
      "id": 105,
      "type": "URL",
      "riskScore": 85,
      "riskLevel": "HIGH",
      "summary": "http://secure-login.paypal-update.xyz/verify.php",
      "analyzedAt": "2026-10-08T18:35:00Z"
    }
  ]
}
```

---

### 3.4 URL Risk Analyzer

> **Passive Analysis Notice:** The submitted URL is analyzed strictly as text data. NEXUS does not automatically open, ping, or execute the submitted destination URL.

#### Analyze URL Risk
- **Route:** `POST /api/url/analyze`
- **Auth:** Required (`Authorization: Bearer <JWT>`)
- **Headers:** `Content-Type: application/json`

**Request Body (`UrlAnalysisRequest`):**
```json
{
  "url": "http://secure-login.paypal-update.xyz/verify.php?token=abc"
}
```

**Success Response (`200 OK` - `UrlAnalysisResponse`):**
```json
{
  "id": 15,
  "url": "http://secure-login.paypal-update.xyz/verify.php?token=abc",
  "riskScore": 85,
  "riskLevel": "HIGH",
  "reasons": [
    "Unencrypted HTTP protocol detected",
    "Suspicious high-risk TLD (.xyz)",
    "Deceptive credential harvesting keywords detected: [login, verify]"
  ],
  "recommendation": "CRITICAL: Do NOT navigate to this URL or submit credentials.",
  "analyzedAt": "2026-10-08T18:35:00Z"
}
```

#### Get URL History (Paginated)
- **Route:** `GET /api/url/history?page=0&size=10`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

#### Get URL Scan by ID
- **Route:** `GET /api/url/history/{id}`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

---

### 3.5 Phishing Message Analyzer

> **Privacy Notice:** The original message text is processed in volatile memory and is **never persisted** to the database or written to log files.

#### Analyze Phishing Message
- **Route:** `POST /api/phishing/analyze`
- **Auth:** Required (`Authorization: Bearer <JWT>`)
- **Headers:** `Content-Type: application/json`

**Request Body (`PhishingAnalysisRequest`):**
```json
{
  "message": "URGENT: Your account has been suspended due to suspicious activity. Click here to verify your identity immediately or your funds will be frozen."
}
```

**Success Response (`200 OK` - `PhishingAnalysisResponse`):**
```json
{
  "id": 8,
  "riskScore": 90,
  "riskLevel": "CRITICAL",
  "signals": [
    {
      "signalName": "URGENCY_PRESSURE",
      "severity": "CRITICAL",
      "description": "High urgency pressure tactic detected ('URGENT', 'immediately', 'suspended')"
    }
  ],
  "reasons": [
    "High urgency pressure tactic detected",
    "Threat of account suspension / fund freezing",
    "Call-to-action requesting credential verification"
  ],
  "recommendation": "CRITICAL: Do NOT click any links, enter credentials, or reply to this message.",
  "analyzedAt": "2026-10-08T18:36:00Z"
}
```

#### Get Phishing History (Paginated)
- **Route:** `GET /api/phishing/history?page=0&size=10`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

#### Get Phishing Scan by ID
- **Route:** `GET /api/phishing/history/{id}`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

---

### 3.6 QR Code Security Analyzer

> **Privacy Notice:** Uploaded QR code image files are decoded in-memory via streams and are **never saved to disk or persisted** in the database.

#### Upload & Analyze QR Code
- **Route:** `POST /api/qr/analyze`
- **Auth:** Required (`Authorization: Bearer <JWT>`)
- **Headers:** `Content-Type: multipart/form-data`
- **Multipart Field Name:** `file` (Supported: PNG, JPEG, WebP, max 5MB)

**Success Response (`200 OK` - `QrAnalysisResponse`):**
```json
{
  "id": 5,
  "contentType": "URL",
  "decodedContent": "https://nexus-security.io/login",
  "riskScore": 25,
  "riskLevel": "LOW",
  "reasons": [
    "HTTPS encryption verified",
    "Known legitimate top-level domain"
  ],
  "recommendation": "SAFE: Destination URL conforms to standard trusted patterns.",
  "analyzedAt": "2026-10-08T18:37:00Z"
}
```

#### Get QR Scan History (Paginated)
- **Route:** `GET /api/qr/history?page=0&size=10`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

#### Get QR Scan by ID
- **Route:** `GET /api/qr/history/{id}`
- **Auth:** Required (`Authorization: Bearer <JWT>`)

---

### 3.7 Password Security Analyzer

> **Strict Confidentiality Notice:** Submitted passwords are evaluated in volatile RAM and immediately discarded. Passwords are **never stored in the database, never logged, and never returned** in API responses.

#### Analyze Password Security Strength
- **Route:** `POST /api/password/analyze`
- **Auth:** Required (`Authorization: Bearer <JWT>`)
- **Headers:** `Content-Type: application/json`

**Request Body (`PasswordAnalysisRequest`):**
```json
{
  "password": "Tr0ub4dor&3Password!"
}
```

**Success Response (`200 OK` - `PasswordAnalysisResponse`):**
```json
{
  "strengthScore": 82,
  "strengthLevel": "STRONG",
  "signals": [
    {
      "category": "ENTROPY",
      "severity": "INFO",
      "scoreImpact": 25,
      "explanation": "High Shannon entropy (64.2 bits)."
    },
    {
      "category": "CHARACTER_DIVERSITY",
      "severity": "INFO",
      "scoreImpact": 20,
      "explanation": "Includes uppercase, lowercase, numbers, and special characters."
    }
  ],
  "recommendations": [
    "Excellent length and entropy. Suitable for high-security accounts."
  ],
  "analyzedAt": "2026-10-08T18:38:00Z"
}
```

---

### 3.8 System Health & Diagnostics

#### Health Status Probe
- **Route:** `GET /api/health`
- **Auth:** Public (None)

**Success Response (`200 OK`):**
```json
{
  "status": "UP",
  "service": "NEXUS Core Defense Engine",
  "version": "1.0.0",
  "timestamp": "2026-10-08T18:40:00Z"
}
```

---

## 4. Standard Error Response Contract

All errors returned by NEXUS adhere to the unified `ApiErrorResponse` structure:

```json
{
  "timestamp": "2026-10-08T18:40:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request payload contains validation errors.",
  "path": "/api/auth/register",
  "fieldErrors": {
    "email": "Email format is invalid",
    "password": "Password must be at least 8 characters long"
  }
}
```

### Common HTTP Status Codes:
- `400 Bad Request`: Malformed JSON or Bean validation failure.
- `401 Unauthorized`: Missing, invalid, or expired JWT bearer token.
- `403 Forbidden`: Authenticated user lacks permission.
- `404 Not Found`: Target entity not found or cross-tenant query rejected.
- `409 Conflict`: Unique constraint violation (duplicate email/username).
- `500 Internal Server Error`: Unhandled server exception (stack traces omitted).

---

## 5. Production Security Considerations

In production environments, access to Swagger UI and raw OpenAPI JSON should be governed according to organizational security policy:

### Disabling Swagger in Production:
Set the following environment variables in your production `.env` or container configuration:

```env
SWAGGER_ENABLED=false
OPENAPI_DOCS_ENABLED=false
```

When set to `false`, `/swagger-ui/**` and `/v3/api-docs/**` endpoints return `404 Not Found`, completely shutting down public schema introspection while preserving application REST functionality.
