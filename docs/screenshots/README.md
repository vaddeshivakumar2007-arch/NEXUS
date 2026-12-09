# NEXUS — UI/UX Screenshots Gallery & Capture Runbook

This directory contains visual documentation of the NEXUS Intelligent Personal Cyber Defense Platform interface.

---

## 1. Portfolio Screenshot Checklist

| # | View | Target Artifact Path | Description & Verified Elements |
| :-: | :--- | :--- | :--- |
| **01** | **Login Page** | `docs/screenshots/01_login_page.png` | Dark-mode cybersecurity SaaS authentication portal with validation badges. |
| **02** | **Registration Page** | `docs/screenshots/02_register_page.png` | Account registration interface showing password requirements and input checks. |
| **03** | **Security Dashboard** | `docs/screenshots/03_dashboard_overview.png` | Aggregated threat telemetry: total scans, risk distribution gauge, and recent activity. |
| **04** | **URL Risk Analysis Result** | `docs/screenshots/04_url_analyzer_result.png` | 10-heuristic explainable risk breakdown with radial risk meter and guidance. |
| **05** | **Phishing Analysis Result** | `docs/screenshots/05_phishing_analyzer_result.png` | Linguistic urgency analysis, financial panic triggers, and cascaded link risks. |
| **06** | **QR Security Analysis Result**| `docs/screenshots/06_qr_analyzer_result.png` | In-memory QR matrix decode, payload taxonomy (URL/Wi-Fi/vCard), and anti-quishing audit. |
| **07** | **Password Strength Result** | `docs/screenshots/07_password_analyzer_result.png` | Real-time Shannon entropy meter, character diversity checks, and zero-persistence badge. |
| **08** | **Unified Security History** | `docs/screenshots/08_security_history.png` | Paginated, multi-vector threat audit log with tenant-isolated filtering. |
| **09** | **Swagger UI / OpenAPI** | `docs/screenshots/09_swagger_ui.png` | Interactive OpenAPI 3.0 specification console at `/swagger-ui/index.html`. |
| **10** | **Application Architecture** | `docs/screenshots/10_application_architecture.png`| Rendered multi-tier architecture diagram showing React, Spring Boot, MySQL, and ML service. |

---

## 2. Screenshot Capture Procedure (Manual Runbook)

To capture pristine, publication-grade screenshots for portfolio and presentation use:

### Step 1: Launch Local Services
1. Start MySQL 8.0: `net start mysql80` (or Docker `docker compose up -d mysql`).
2. Start Spring Boot backend: `cd backend && mvn spring-boot:run` (listening on `:8081`).
3. Start React frontend: `cd frontend && npm run dev` (listening on `:5173`).
4. Start ML service (optional): `cd ml-service && python app.py` (listening on `:5000`).

### Step 2: Configure Browser Display
1. Open Google Chrome or Firefox in an Incognito / Clean profile.
2. Set viewport dimensions to **1920x1080 (Full HD)** at **100% zoom**.
3. Open Developer Tools (`F12`), toggle Device Toolbar if setting custom dimensions, and close DevTools before capturing.

### Step 3: Capture Each View
- **01. Login Page:** Navigate to `http://localhost:5173/login`. Take screenshot.
- **02. Registration Page:** Navigate to `http://localhost:5173/register`. Take screenshot.
- **03. Dashboard:** Log in with demo account (`demo@nexus.local`). Land on `http://localhost:5173/dashboard`. Take screenshot.
- **04. URL Analyzer:** Navigate to `/url-analyzer`. Submit `http://secure-login.paypal-security-update.xyz/verify-account.php?id=9284`. Capture full results card and risk meter.
- **05. Phishing Analyzer:** Navigate to `/phishing-analyzer`. Submit sample urgency text. Capture heuristic cues and link analysis cards.
- **06. QR Analyzer:** Navigate to `/qr-analyzer`. Upload sample QR code. Capture decoded payload and classification card.
- **07. Password Analyzer:** Navigate to `/password-analyzer`. Type `kX9#mQ2$vL8*pZ5!`. Capture Shannon entropy breakdown and security checklist.
- **08. History:** Navigate to `/history`. Capture paginated table showing URL, phishing, and QR records.
- **09. Swagger UI:** Navigate to `http://localhost:8081/swagger-ui/index.html`. Expand `/api/url` or `/api/dashboard`. Take screenshot.
- **10. Architecture Diagram:** Open `docs/architecture.mmd` in a Mermaid viewer (e.g., [mermaid.live](https://mermaid.live)) and export at 2x resolution.

---

## 3. Data Privacy & Redaction Standards

All visual assets must comply with strict privacy and security standards:
- **No Passwords:** Never capture screenshots with real passwords visible in cleartext.
- **No JWT Tokens:** Redact or crop any raw token strings in headers or URL query parameters.
- **No Private API Keys:** Redact external VirusTotal API keys or proprietary cloud credentials.
- **No Database Credentials:** Redact database passwords or connection strings.
- **No Real User Data:** Use strictly fictional usernames (e.g., `demouser`, `analyst@nexus.local`).
