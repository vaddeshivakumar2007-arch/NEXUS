# NEXUS — Technical Interview Preparation & Architecture Q&A

This guide prepares software engineers and cybersecurity specialists to discuss the design, security, architecture, and implementation details of **NEXUS** during technical interviews.

All answers directly reflect the actual NEXUS codebase.

---

## Table of Contents
1. [Project Design & Architecture](#1-project-design--architecture)
2. [Java 17 & Spring Boot 3 Backend](#2-java-17--spring-boot-3-backend)
3. [Security, Cryptography & Threat Modeling](#3-security-cryptography--threat-modeling)
4. [Cybersecurity Analysis Engines & Heuristics](#4-cybersecurity-analysis-engines--heuristics)
5. [Database & Persistence (MySQL 8.0)](#5-database--persistence-mysql-80)
6. [Testing, CI/CD & Deployment](#6-testing-cicd--deployment)
7. [Machine Learning Integration (Python & Scikit-Learn)](#7-machine-learning-integration-python--scikit-learn)

---

## 1. Project Design & Architecture

### Q1: What problem does NEXUS solve?
**Answer:**  
Modern cyber attacks increasingly bypass traditional perimeter defenses and target individual users through deceptive links, social engineering phishing emails, malicious QR code ("quishing") payloads, and credential compromise. Most existing tools are either costly enterprise SOC platforms or simplistic, opaque "black box" scanners that provide no rationale for their verdicts.

**NEXUS** provides a unified personal cyber defense platform that evaluates threats across 4 distinct attack vectors (URLs, Phishing Messages, QR Codes, Passwords) using **deterministic, explainable rule engines**, multi-vendor threat intelligence, and isolated ML risk scoring—while strictly enforcing **privacy-by-design** (zero raw message storage, zero QR image persistence, zero password retention, and zero SSRF risk).

---

### Q2: Why did you choose this architecture?
**Answer:**  
NEXUS uses a decoupled multi-tier architecture:
- **Client Tier (React 18 SPA):** Provides an interactive, dark-mode cybersecurity dashboard with client-side routing, responsive data visualization, and instant feedback.
- **Application Core (Java 17 / Spring Boot 3):** Offers enterprise-grade type safety, mature security filtering, dependency injection, and deterministic rule execution with sub-50ms latency.
- **Persistence Tier (MySQL 8.0 InnoDB):** Ensures ACID compliance, relational integrity between users and their audit scans, and optimized index scanning.
- **Inference Tier (Python 3.11 / FastAPI):** Runs an isolated Scikit-Learn Random Forest model for ML URL risk scoring, decoupling heavy mathematical libraries from the JVM runtime.

---

### Q3: Why React for the frontend?
**Answer:**  
- **Component-Driven State Management:** React's component model enables modular UI widgets (e.g., custom radial score gauges, signal tag badges, paginated tables) that react instantaneously to scan results.
- **Stateless Token Management:** React Auth Context manages the JWT lifecycle in memory and injects Bearer headers via centralized Axios interceptors.
- **Fast Developer Iteration:** Vite provides near-instant hot module replacement (HMR) and optimized rollup production bundles.

---

### Q4: Why Spring Boot for the backend?
**Answer:**  
- **Enterprise Security Framework:** Spring Security 6 provides a robust servlet filter chain for stateless JWT authentication, CORS policies, and security header enforcement.
- **Clean Separation of Concerns:** Rigid architectural layers (Controllers $\rightarrow$ Services $\rightarrow$ Engines $\rightarrow$ Repositories) facilitate comprehensive unit and integration testing with Mockito.
- **High Concurrency & Low Latency:** The embedded Tomcat server handles hundreds of concurrent scan requests with minimal overhead.

---

### Q5: Why MySQL for persistence?
**Answer:**  
- **Relational Integrity & Foreign Keys:** Audit records (`UrlAnalysis`, `PhishingAnalysis`, `QrAnalysis`) have strict `ON DELETE CASCADE` foreign-key relationships linked to the `User` entity.
- **B-Tree Indexing:** High-frequency query patterns (such as fetching user history ordered by scan timestamp: `(user_id, created_at DESC)`) benefit from composite B-Tree indexes.
- **ACID Reliability:** Critical for ensuring audit consistency and preventing partial state corruption.

---

### Q6: Why separate the frontend and backend instead of a monolithic SSR app?
**Answer:**  
- **Independent Scaling & Deployment:** The React SPA can be statically hosted on CDNs (e.g., Vercel or Nginx Alpine), while the Spring Boot REST API scales independently on containerized application clusters.
- **API-First Architecture:** The REST API serves both the web frontend and can seamlessly support future mobile apps or Chrome extensions without changing backend logic.
- **Security Boundary:** Frontend vulnerabilities (like DOM-based XSS) cannot compromise backend memory or bypass Spring Security API filters.

---

## 2. Java 17 & Spring Boot 3 Backend

### Q1: How does Dependency Injection (DI) work in NEXUS?
**Answer:**  
Spring's Inversion of Control (IoC) container manages the lifecycle of beans. In NEXUS, we use **constructor-based dependency injection** across all controllers and services:
```java
@Service
public class UrlAnalysisService {
    private final UrlAnalysisRepository repository;
    private final UrlRiskEngine riskEngine;

    @Autowired
    public UrlAnalysisService(UrlAnalysisRepository repository, UrlRiskEngine riskEngine) {
        this.repository = repository;
        this.riskEngine = riskEngine;
    }
}
```
**Benefits:**
1. Immutability via `final` fields.
2. Eliminates circular dependency traps at startup.
3. Simplifies unit testing by allowing easy passing of Mockito mocks without reflection.

---

### Q2: How is the backend layered (Controllers, Services, Engines, Repositories)?
**Answer:**  
- **Controllers (`controller/`):** Responsible solely for HTTP transport, request mapping, status codes, and input validation annotations (`@Valid`, `@NotBlank`, `@Size`).
- **Services (`service/`):** Orchestrate business workflows, transaction boundaries (`@Transactional`), user authorization resolution, and DTO-to-entity mapping.
- **Engines (`engine/`):** Pure, deterministic computation components (e.g., `UrlRiskEngine`, `PhishingAnalysisEngine`, `PasswordAnalysisEngine`) that execute security rules and calculate risk metrics without database side-effects.
- **Repositories (`repository/`):** Spring Data JPA interfaces extending `JpaRepository` providing type-safe CRUD operations and custom JPQL queries.

---

### Q3: Why use Data Transfer Objects (DTOs) instead of exposing JPA Entities?
**Answer:**  
1. **Security & Data Sanitization:** Entities contain sensitive fields like `passwordHash` or internal database IDs. DTOs ensure only intentional, safe attributes are serialized to clients.
2. **Decoupling Contracts from Schemas:** Internal database migrations can alter table columns without breaking existing REST API client contracts.
3. **Over-Posting / Mass-Assignment Defense:** Attackers cannot bind arbitrary JSON fields into entity properties (such as injecting `roles` or `user_id`).

---

### Q4: How does Spring Data JPA and Hibernate handle persistence and the N+1 problem?
**Answer:**  
- NEXUS defines `@ManyToOne(fetch = FetchType.LAZY)` on user relationships inside scan entities.
- Lazy fetching prevents loading the entire `User` entity graph when scanning or reading history.
- For queries requiring parent user verification, specific JPQL queries or projection queries (`findByIdAndUser`) avoid cartesian product overhead.

---

### Q5: How is global exception handling implemented?
**Answer:**  
We use a `@RestControllerAdvice` class (`GlobalExceptionHandler`) to intercept application-wide exceptions and return uniform, standardized RFC 7807 problem details:
- `MethodArgumentNotValidException` $\rightarrow$ Returns `400 Bad Request` with field-by-field validation error maps.
- `ResourceNotFoundException` $\rightarrow$ Returns `404 Not Found`.
- `UnauthorizedException` / `BadCredentialsException` $\rightarrow$ Returns `401 Unauthorized`.
- Generic `Exception` $\rightarrow$ Logs stack traces server-side and returns a generic `500 Internal Server Error` to avoid leaking stack traces to attackers.

---

### Q6: How does Bean Validation work?
**Answer:**  
Jakarta Validation annotations (`@NotBlank`, `@Size(min=8, max=128)`, `@Email`, `@Pattern`) validate incoming DTOs before controller execution:
```java
public record RegisterRequest(
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    String username,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    String password
) {}
```

---

## 3. Security, Cryptography & Threat Modeling

### Q1: How does JWT authentication work in NEXUS?
**Answer:**  
1. **Issuance:** On `/api/auth/login`, upon validating credentials against the BCrypt hash, `JwtTokenProvider` generates a cryptographically signed JWT containing `sub` (username), `iat`, and `exp` (24-hour expiration) using HMAC-SHA256 and a 256-bit secret key.
2. **Verification:** `JwtAuthenticationFilter` intercepts incoming requests, extracts the `Authorization: Bearer <token>` header, verifies signature integrity and expiration, loads the `UserDetails`, and sets the `SecurityContextHolder.getContext().setAuthentication(auth)`.
3. **Statelessness:** No session state or token strings are stored in memory or MySQL, enabling horizontal scalability.

---

### Q2: Why BCrypt for password hashing instead of SHA-256 or MD5?
**Answer:**  
- **Work Factor (Adaptive Cost):** BCrypt uses an adaptive key derivation function with an adjustable work factor (default 10 = $2^{10}$ iterations), deliberately slowing down brute-force and GPU dictionary attacks.
- **Automatic Salting:** BCrypt generates a cryptographically secure 128-bit random salt per hash, mitigating rainbow table attacks.
- **SHA-256/MD5 Vulnerability:** Standard cryptographic hashes are designed for high throughput (billions of hashes/sec on GPUs), making them insecure for password storage.

---

### Q3: What is the difference between Authentication and Authorization?
**Answer:**  
- **Authentication (AuthN):** Verifying *who* the user is (e.g., matching email + password to return a valid JWT).
- **Authorization (AuthZ):** Verifying *what* an authenticated user is permitted to do (e.g., ensuring User A cannot read or delete User B's scan history records).

---

### Q4: How do you prevent Insecure Direct Object References (IDOR / BOLA)?
**Answer:**  
NEXUS enforces tenant isolation at the database query level in `UrlAnalysisRepository`, `PhishingAnalysisRepository`, and `QrAnalysisRepository`:
```java
Optional<UrlAnalysis> findByIdAndUser(Long id, User user);
```
When a user requests `GET /api/url/history/{id}`, the service passes the authenticated `User` object from `SecurityContext`. If an attacker requests an ID belonging to another user, the query returns empty, triggering a `404 Not Found`.

---

### Q5: What is Server-Side Request Forgery (SSRF) and how does NEXUS eliminate it?
**Answer:**  
**SSRF** occurs when a server fetches a remote URL provided by a user, potentially accessing internal cloud metadata endpoints (`http://169.254.169.254`), private subnet IPs (`10.0.0.1`), or triggering intranet exploits.

**NEXUS Defense:** NEXUS is architected with **100% passive text-based analysis**. The backend **never** opens HTTP connections, resolves DNS via `InetAddress`, follows redirects, or downloads payloads from target URLs. It performs pure lexical RFC 3986 parsing in memory, making SSRF structurally impossible.

---

### Q6: How do you handle CORS and CSRF?
**Answer:**  
- **CORS (Cross-Origin Resource Sharing):** Explicitly whitelists allowed origins (e.g., `http://localhost:3000`, `http://localhost:5173`) and methods (`GET, POST, PUT, DELETE, OPTIONS`), prohibiting wildcard (`*`) origins when credentials are enabled.
- **CSRF (Cross-Site Request Forgery):** Because NEXUS uses **stateless Bearer JWT tokens** passed via HTTP headers (and not ambient cookie authentication), browsers do not automatically attach credentials on cross-site requests, making CSRF attacks ineffective (`http.csrf(AbstractHttpConfigurer::disable)`).

---

### Q7: What are the privacy guarantees for passwords, QR images, and phishing text?
**Answer:**  
1. **Passwords:** Analyzed in RAM; `PasswordAnalysisService` never persists, logs, or caches candidate strings.
2. **Phishing Text:** Only the character length, calculated risk score, and extracted URLs are saved in `PhishingAnalysis`; raw email/message text is discarded immediately after analysis.
3. **QR Codes:** Decoded in-memory from `MultipartFile.getInputStream()`; zero raw image bytes or temp files are stored on disk or in the database.

---

## 4. Cybersecurity Analysis Engines & Heuristics

### Q1: How does the URL Risk Engine score a target link?
**Answer:**  
The `UrlRiskEngine` normalizes the input link and runs **10 deterministic modular heuristic rules**:
1. **Unencrypted HTTP Protocol:** Adds $+15$ risk.
2. **Direct IP Hostname:** Detects raw IPv4/IPv6 addresses (e.g., `http://192.168.1.1/login`), adding $+25$ risk.
3. **Suspicious Top-Level Domains:** Checks known high-abuse TLDs (`.xyz`, `.top`, `.tk`, `.zip`, `.mov`), adding $+20$ risk.
4. **Excessive Subdomain Depth:** Flags $>3$ subdomains (e.g., `secure.login.paypal.attacker.com`), adding $+20$ risk.
5. **Brand Impersonation & Keyword Squatting:** Detects sensitive tokens (`paypal`, `bank`, `login`, `verify`, `account`, `wallet`), adding $+15$ to $+25$ risk.
6. **Obfuscated Percent Encoding:** Flags excessive `%` symbols or hidden characters, adding $+15$ risk.
7. **Excessive URL Length:** Flags $>100$ characters commonly used to hide query redirects, adding $+10$ risk.
8. **Suspicious File Extensions in Query:** Flags `.exe`, `.scr`, `.bat`, `.sh`, `.vbs`, adding $+30$ risk.
9. **At-Symbol (`@`) Auth Spoofing:** Flags URLs like `http://google.com@evil.com/`, adding $+30$ risk.
10. **Open Redirect Query Patterns:** Flags `?redirect=`, `?url=`, `?next=`, adding $+15$ risk.

Scores are capped at 100 and mapped to Risk Levels:
- $0–25$: **Low Risk (Safe)**
- $26–50$: **Moderate Risk (Suspicious)**
- $51–75$: **Elevated Risk**
- $76–100$: **High / Critical Risk (Malicious)**

---

### Q2: Why is explainability critical in cybersecurity tools?
**Answer:**  
Binary "Safe/Unsafe" verdicts fail because:
1. **User Education:** Explaining *why* a link is dangerous (e.g., "Contains direct IP address and .xyz TLD") trains users to identify social engineering.
2. **SOC Analyst Triage:** Security teams need atomic indicator breakdowns to correlate indicators with SIEM logs.
3. **Auditing & Trust:** Deterministic reasoning allows verification against security policies without relying blindly on probabilistic models.

---

### Q3: How does the Phishing Message Analyzer work?
**Answer:**  
`PhishingAnalysisEngine` performs two-phase evaluation:
1. **Linguistic Social Engineering Signals:** Scans text for high-pressure urgency patterns (`"URGENT"`, `"ACCOUNT SUSPENDED"`, `"24 HOURS"`, `"IMMEDIATE ACTION"`), financial lures (`"CRYPTO"`, `"WIRE"`, `"REFUND"`), and credential lures (`"VERIFY PASSWORD"`, `"RESET PIN"`).
2. **Cascaded URL Risk Inspection:** Automatically extracts all embedded URLs using regex, runs each through `UrlRiskEngine`, and integrates the highest link risk score into the composite message score.

---

### Q4: How is QR code content safely decoded and evaluated?
**Answer:**  
- **In-Memory Decoding:** The uploaded file stream is converted to a `BufferedImage` and processed via Google ZXing's `MultiFormatReader`.
- **Pixel-Flood DoS Protection:** Rejects images exceeding $4096 \times 4096$ pixels or $5\text{MB}$ payload size.
- **Payload Classification:** Categorizes the payload into `URL`, `WIFI_CONFIG`, `VCARD_CONTACT`, `SMS_PROMPT`, or `PLAIN_TEXT`.
- **Anti-Quishing Audit:** If the QR contains a URL, it automatically cascades the destination link into the URL risk pipeline before the user scans it on mobile.

---

### Q5: How is password strength calculated and what are its limitations?
**Answer:**  
- **Shannon Entropy Calculation:** Measures information density: $H = -\sum_{i=1}^N P(c_i) \log_2 P(c_i)$, multiplied by length $L$.
- **Pattern & Repetition Checks:** Penalizes sequential sequences (`12345`, `abcdef`, `qwerty`), character repetitions (`aaaa`), and missing character classes (uppercase, lowercase, digits, symbols).
- **Limitations:** Heuristic entropy cannot determine if a high-entropy password has already been leaked in a public data breach (e.g., HaveIBeenPwned k-anonymity API), which represents a planned future integration.

---

## 5. Database & Persistence (MySQL 8.0)

### Q1: Describe the Entity Relationships in NEXUS.
**Answer:**  
- `User` entity has `@OneToMany` relationships with `UrlAnalysis`, `PhishingAnalysis`, and `QrAnalysis` with `CascadeType.ALL` and `orphanRemoval = true`.
- Foreign keys (`user_id`) in scan tables reference `users(id)` with `ON DELETE CASCADE`.
- Unidirectional lazy fetching avoids memory bloat.

---

### Q2: What indexing strategy is used?
**Answer:**  
- `users(email)`: Unique index for $O(1)$ login lookups.
- `users(username)`: Unique index for $O(1)$ registration collisions.
- `url_analyses(user_id, created_at DESC)`: Composite B-tree index enabling $O(\log N)$ paginated history queries without filesort operations.
- `phishing_analyses(user_id, created_at DESC)` and `qr_analyses(user_id, created_at DESC)`: Similar composite indexes.

---

### Q3: How is pagination implemented?
**Answer:**  
Using Spring Data's `Pageable` (`PageRequest.of(page, size, Sort.by("createdAt").descending())`):
```java
Page<UrlAnalysis> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
```
This maps to SQL `LIMIT :size OFFSET :offset`, preventing memory exhaustion when users have thousands of audit records.

---

## 6. Testing, CI/CD & Deployment

### Q1: What is the difference between Unit and Integration tests in NEXUS?
**Answer:**  
- **Unit Tests:** Test individual classes in isolation using Mockito. For example, `UrlRiskEngineTest` tests 10 heuristic rules without starting a Spring context or database.
- **Integration Tests:** Use `@SpringBootTest` and `@AutoConfigureMockMvc` with an in-memory H2 database to verify the entire servlet filter chain, JWT authentication, DTO validation, and repository queries end-to-end.

---

### Q2: How does the GitHub Actions CI Pipeline work?
**Answer:**  
The workflow [`.github/workflows/ci.yml`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/.github/workflows/ci.yml) triggers on every push/PR across 3 parallel jobs:
1. **Backend CI:** Sets up JDK 17, caches Maven dependencies, and runs `mvn clean test`.
2. **Frontend CI:** Sets up Node.js 20, installs npm dependencies, and runs `npm test` and `npm run build`.
3. **ML Service CI:** Sets up Python 3.11, installs dependencies, and runs `pytest test_ml_service.py`.

---

### Q3: How is multi-container Docker configured?
**Answer:**  
`docker-compose.yml` orchestrates 4 isolated services:
1. `frontend`: Multi-stage build with Nginx 1.25 Alpine serving static assets on port 3000.
2. `backend`: Multi-stage build with Eclipse Temurin 17 JRE running Spring Boot on port 8081.
3. `ml-service`: Python 3.11-slim FastAPI microservice on internal port 5000.
4. `mysql`: MySQL 8.0 with persistent named volumes and healthcheck probe.
- **Network Isolation:** Frontend and Backend share `nexus-public`; Backend, ML-Service, and MySQL communicate on the isolated `nexus-internal` bridge network.

---

## 7. Machine Learning Integration (Python & Scikit-Learn)

### Q1: How does the ML service integrate with Spring Boot?
**Answer:**  
Spring Boot communicates with the Python ML microservice over internal HTTP REST calls using Spring's `RestClient` (`MlRiskService.java`).
- **Resilient Fallback:** If the ML service is unreachable, times out, or returns a 5xx error, `MlRiskService` catches the exception, logs a warning, and returns an empty optional, allowing the deterministic rule engine to proceed smoothly without failing the user's request.

---

### Q2: What features does the ML model extract?
**Answer:**  
`feature_extractor.py` extracts **17 deterministic lexical and structural features** from raw URL strings:
- Total length, hostname length, path length, query length.
- Subdomain count, dot count, hyphen count, underscore count, slash count, question mark count, equals count, ampersand count.
- Digit count, letter count, digit-to-letter ratio.
- Raw IP hostname flag (binary `0/1`), Suspicious TLD flag (binary `0/1`).

---

### Q3: What ML algorithm is used and why?
**Answer:**  
We use a **Random Forest Classifier** (`RandomForestClassifier(n_estimators=100, max_depth=15)`):
1. **Tabular Feature Efficacy:** Tree ensembles outperform deep learning on structured tabular features with small inference footprints.
2. **Explainability & Feature Importance:** Gini impurity metrics reveal exactly which features contribute to the phishing probability score.
3. **Sub-Millisecond Inference:** Serialized via `joblib`, model evaluation executes in $<2\text{ms}$ per URL with minimal CPU and memory overhead.
