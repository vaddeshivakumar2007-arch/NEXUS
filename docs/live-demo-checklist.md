# NEXUS — Live Demonstration Runbook & Checklist

> **Purpose:** Pre-flight verification, live execution checklist, and emergency troubleshooting guide for technical interviews, stakeholder demos, and portfolio presentations of the NEXUS Cyber Defense Platform.

---

## 1. Pre-Flight Verification Checklist (Before the Demo)

Execute these checks **15 minutes before** starting the presentation.

### Environment & Service Health
- [ ] **Database Connectivity:** Verify MySQL 8.0 is running and accepting connections on port `3306`:
  ```bash
  # Check MySQL status or test connection
  mysqladmin -u root -p ping
  ```
- [ ] **Backend Service Health:** Verify Spring Boot 3 API is running on port `8081` and returns HTTP 200:
  ```bash
  curl -i http://localhost:8081/api/health
  # Expected Response: {"status":"UP","application":"NEXUS-Backend","version":"1.0.0"}
  ```
- [ ] **ML Microservice Health (Optional/Inference):** If ML is enabled, verify FastAPI health on port `5000`:
  ```bash
  curl -i http://localhost:5000/health
  # Expected Response: {"status":"healthy","model_loaded":true}
  ```
- [ ] **Frontend Development Server:** Verify Vite/React is serving on port `5173` (or Docker port `3000`):
  ```bash
  curl -I http://localhost:5173
  # Expected: HTTP/1.1 200 OK
  ```
- [ ] **Swagger UI Accessibility:** Verify OpenAPI documentation renders at:
  `http://localhost:8081/swagger-ui/index.html`

---

### Data & Credential Preparation
- [ ] **Pre-seeded Demo User:** Ensure the demonstration account exists in the database:
  - **Email:** `demo@nexus.local`
  - **Username:** `demouser`
  - **Password:** `DemoPassword123!`
- [ ] **Test Payloads Prepared:** Copy test data into a scratchpad ready for pasting:
  - **Clean URL:** `https://www.wikipedia.org/`
  - **Suspicious URL:** `http://secure-login.paypal-security-update.xyz/verify-account.php?id=9284`
  - **Phishing Message:** `"URGENT: Your account access has been suspended due to unauthorized activity. You must verify your credentials immediately at http://secure-login.paypal-security-update.xyz/verify-account.php within 24 hours."`
  - **Safe QR Image:** Prepared sample PNG in easily accessible folder (`docs/screenshots/` or desktop).
  - **Strong Password Sample:** `kX9#mQ2$vL8*pZ5!`
  - **Weak Password Sample:** `Password123!`

---

### Hygiene & Data Privacy Checks
- [ ] **No Exposed Secrets:** Ensure terminal windows, IDE tabs, or browser consoles do not display real API keys, database root passwords, or JWT signing secrets.
- [ ] **Browser Console Clean:** Open Chrome DevTools (`F12`), clear console logs, and check for any unexpected 404/500 errors.
- [ ] **Browser Zoom & Theme:** Set browser zoom to 100% or 110% for crisp visibility over screen shares; ensure dark mode looks clean and high-contrast.

---

## 2. During the Demo (Execution Sequence)

Follow the 3-minute sequence from [`docs/demo-script.md`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docs/demo-script.md):

1. **Authentication Flow (0:20):**
   - Demonstrate `/login` with `demo@nexus.local`.
   - Mention Spring Security, salted BCrypt hashing, and stateless JWT token issuance.
2. **Dashboard Overview (0:40):**
   - Point out real-time telemetry: aggregate scan counts, risk posture gauge, and multi-vector distribution.
3. **URL Risk Analysis (1:10):**
   - Submit the suspicious URL (`http://secure-login.paypal-security-update.xyz...`).
   - Highlight the **10 heuristic rules**, explainable signal breakdown, and **zero-SSRF passive analysis**.
4. **Phishing Message Analyzer (1:35):**
   - Submit sample urgency message.
   - Explain NLP urgency heuristics and cascaded link extraction.
   - Emphasize **privacy guarantee: zero raw text persistence**.
5. **QR Code Security (1:55):**
   - Upload sample QR code image.
   - Explain **in-memory ZXing decoding**, bounded pixel dimensions ($4096 \times 4096$ DoS defense), and automatic anti-quishing link audit.
6. **Password Analyzer (2:10):**
   - Type candidate passwords (`Password123!` $\rightarrow$ `kX9#mQ2$vL8*pZ5!`).
   - Explain Shannon information entropy, character diversity, and zero server-side storage.
7. **Unified History & IDOR Defense (2:30):**
   - Navigate to `/history`.
   - Explain tenant data isolation via `findByIdAndUser` ensuring cross-tenant privacy.
8. **Architecture & Swagger Documentation (2:50):**
   - Display `docs/architecture.mmd` or Swagger UI at `/swagger-ui/index.html`.
   - Highlight Spring Boot 3, Java 17, React 18, isolated MySQL, and the Python ML service.
9. **Wrap-up & Questions (3:00):**
   - Conclude with roadmap highlights and transition smoothly into technical Q&A.

---

## 3. Post-Demo Discussion Points

When interviewers open for questions, emphasize these technical strengths:

1. **Defense-in-Depth:** Combining deterministic rules + external threat intelligence + ML inference provides both explainability and broad coverage.
2. **Privacy-by-Design:** NEXUS was explicitly engineered to protect user confidentiality—no passwords, no raw emails, and no uploaded QR images are ever stored in the database.
3. **Zero-SSRF Guarantee:** Emphasize that NEXUS never opens or resolves user-submitted links, preventing cloud metadata exfiltration or intranet attacks.
4. **Honest Discussion of Limitations:**
   - Heuristic entropy does not detect previously compromised passwords (needs HaveIBeenPwned breach API integration).
   - Dynamic JavaScript redirects on malicious pages require headless sandbox execution (future roadmap).

---

## 4. Troubleshooting & Emergency Recovery Matrix

| Symptom | Probable Cause | Immediate Remediation Step |
| :--- | :--- | :--- |
| **Frontend shows "Network Error" on scan** | Spring Boot backend stopped or port blocked | 1. Check terminal running backend.<br/>2. Verify backend port `8081` is listening.<br/>3. Re-run `mvn spring-boot:run` in `backend/`. |
| **HTTP 401 Unauthorized during scan** | JWT token expired or missing | 1. Log out and log back in at `/login`.<br/>2. Check `localStorage` has `nexus_jwt_token`. |
| **HTTP 403 Forbidden on API endpoints** | CORS origin mismatch | 1. Verify `NEXUS_CORS_ALLOWED_ORIGINS` in `application.properties` includes `http://localhost:5173`. |
| **Database Connection Refused (500 Error)** | MySQL service stopped | 1. Start MySQL: `net start mysql80` (Windows) or `systemctl start mysql` (Linux).<br/>2. Verify credentials in `backend/src/main/resources/application.properties`. |
| **ML Inference Section shows "Unavailable"** | Python ML service not running | 1. Explain graceful fallback: *"NEXUS automatically uses deterministic rule scoring when ML service is offline."*<br/>2. Start ML service: `cd ml-service && python app.py`. |
| **QR Code upload fails with 400 Bad Request** | Image exceeds 5MB or invalid format | 1. Use a standard PNG/JPG QR image $<2\text{MB}$.<br/>2. Verify image is a valid QR matrix. |
| **Vite Frontend fails to start** | Port 5173 occupied | Run `npm run dev -- --port 5174` and update CORS origins if necessary. |
