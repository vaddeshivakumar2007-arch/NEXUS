# NEXUS — Security Architecture, Privacy & Threat Model

## 1. Authentication & Session Management

- **Stateless JWT Tokens:** Authentication relies on cryptographic JSON Web Tokens (JJWT) signed with HMAC-SHA256. The server maintains zero session state in memory or database.
- **BCrypt Password Hashing:** User passwords submitted during registration are salted and hashed using `BCryptPasswordEncoder` (10 rounds) before database storage. Raw passwords are never stored in database or logs.
- **Automatic Token Expiration:** Tokens carry an `exp` claim (default: 24 hours). Expired, truncated, or tampered tokens are rejected by `JwtAuthenticationFilter` with HTTP 401 Unauthorized.
- **Client-Side Storage:** Tokens are held in `localStorage` by the React client and forwarded via standard `Authorization: Bearer <token>` HTTP request headers.

---

## 2. Multi-Tenant Authorization & IDOR Defense

- **Strict Tenant Isolation:** All security scan history records (`UrlAnalysis`, `PhishingAnalysis`, `QrAnalysis`) maintain foreign keys to the authenticated `User`.
- **Ownership Verification:** Querying a specific scan by ID executes `findByIdAndUser(id, authenticatedUser)`. If a user attempts to access a record belonging to another user, the server returns `404 Not Found` (Insecure Direct Object Reference / IDOR defense).

---

## 3. Server-Side Request Forgery (SSRF) Defense

> [!IMPORTANT]
> **SSRF Protection Model:**
> Untrusted, user-submitted URLs are treated strictly as **passive data** and are **NEVER** used as the target host, IP, or destination for outbound backend network requests.

1. **No Target Resolution:** The backend never opens user URLs, never performs DNS lookups on user hostnames, never follows HTTP redirects, and never downloads webpage assets.
2. **Fixed External Targets:** Outbound HTTP requests are hardcoded exclusively to trusted third-party endpoints:
   - Threat Intelligence: `https://www.virustotal.com/api/v3/urls/{id}`
   - ML Microservice: `http://ml-service:5000/predict`
3. **No Internal Probing:** Target URLs attempting to reference `127.0.0.1`, `localhost`, or cloud metadata endpoints (`169.254.169.254`) are safely encoded as string identifiers sent to VirusTotal rather than fetched directly.

---

## 4. Privacy & Data Minimization Guarantees

| Security Vector | Data Ingestion | Persistence Policy | Privacy Guarantee |
| :--- | :--- | :--- | :--- |
| **Password Analyzer** | Plaintext candidate password | **Zero Persistence** | Password is evaluated strictly in RAM and immediately garbage-collected. Never logged, never stored. |
| **Phishing Analyzer** | Suspicious message body | **Metadata Only** | Saves character length and URL counts. Raw message text is **never saved to the database**. |
| **QR Code Analyzer** | Uploaded image file | **Metadata Only** | Decoded in RAM via ZXing. Image binary bytes, filenames, and image streams are **never stored on disk or DB**. |
| **URL Risk Engine** | Destination URL | **Normalized Record** | Saves normalized URL string and explainable reasons for user history audit. |

---

## 5. Input Validation & Request Sanitization

- **Bean Validation:** Jakarta validation annotations (`@NotBlank`, `@Size`, `@Email`, `@Pattern`) enforce constraints on all controller DTOs before business logic execution.
- **Resource Limits:**
  - URL length capped at 2048 characters.
  - Phishing text capped at 10,000 characters.
  - QR Code image uploads capped at 5MB via Spring multipart configuration.
  - QR Image dimensions bounded at 4096x4096 pixels to prevent pixel-flood decompression bomb attacks.
  - History pagination capped at max 50 items per page to prevent denial-of-service.

---

## 6. Safe Logging & Exception Handling

- **Zero Sensitive Data Logging:** Application logs (`SLF4J` / `Logback`) never record JWT tokens, user passwords, database credentials, API keys, or raw uploaded file bytes.
- **Sanitized Error Responses:** Global exception handling (`GlobalExceptionHandler`) returns uniform JSON error envelopes (`{ "error": "...", "message": "..." }`) and suppresses internal JVM stack traces, database schema details, and vendor secrets.

---

## 7. Network Security & CORS

- **Explicit Origin Whitelisting:** CORS is configured via `NEXUS_CORS_ALLOWED_ORIGINS` to allow only authorized frontend origins (e.g. `http://localhost:3000`). Wildcard origins (`*`) with credentials are prohibited.
- **Internal Network Isolation:** In Docker deployment, MySQL and the Python ML service reside on an isolated bridge network (`internal: true`) with no published host ports.
- **Security Headers:** Enforces `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: strict-origin-when-cross-origin`, and XSS protection headers.

---

## 8. Security Audit Findings & Hardening (Step 37)

| ID | Finding Category | Severity | Status | Hardening Measure |
| :--- | :--- | :---: | :---: | :--- |
| **SEC-01** | Missing Spring Security HTTP Headers | `LOW` | **FIXED** | Configured `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy`, and XSS protection in `SecurityConfig.java`. |
| **SEC-02** | Image Decompression Bomb Attack | `MEDIUM` | **FIXED** | Added dimension validation checks ($4096 \times 4096$ px) in `QrDecoder.java` prior to raster allocation. |
| **SEC-03** | Server-Side Request Forgery (SSRF) | `INFO` | **VERIFIED SAFE** | Architecture verified: submitted URLs are treated purely as text data; no direct socket connections or fetches are made to user URLs. |
| **SEC-04** | Insecure Direct Object Reference (IDOR) | `INFO` | **VERIFIED SAFE** | Multi-tenant ownership queries verified in `UrlAnalysisService`, `PhishingAnalyzerService`, and `QrSecurityService`. |
| **SEC-05** | Sensitive Data Persistence | `INFO` | **VERIFIED SAFE** | Zero persistence verified for passwords, QR images, and phishing text. |
| **SEC-06** | Secret Exposure & CI Hygiene | `INFO` | **VERIFIED SAFE** | Zero hardcoded keys or production secrets in source code, Dockerfiles, or CI workflows. |

---

## 9. Security Limitations & Honest Disclosures

1. **Heuristic & Probabilistic Nature:** High risk scores or ML classifications indicate risk indicators and statistical probability, not cryptographic proof of malice.
2. **Threat Intelligence Availability:** External telemetry depends on provider uptime and API quotas. When unconfigured or rate-limited, NEXUS relies on local heuristic rules.
3. **Password Evaluation:** High entropy does not guarantee that a password has not been exposed in external third-party data breaches.
4. **Client-Side Token Storage:** While standard for SPAs, storing JWTs in `localStorage` requires defense against Cross-Site Scripting (XSS). NEXUS implements strict input escaping and security headers.
