# NEXUS — Phishing Message & Social Engineering Analyzer

## 1. Overview & Architecture

The **NEXUS Phishing Message Analyzer** provides deep heuristic analysis of untrusted text messages (SMS, WhatsApp, emails, social media direct messages). It evaluates natural language cues, psychological pressure tactics, urgency indicators, and embedded links without ever clicking on links or transmitting data externally.

```
[ Untrusted Text Message ]
            │
            ▼
[ MessageFeatureExtractor ] ───── Tokenizes text, extracts keywords, captures embedded links
            │
            ▼
[ PhishingEngine Pipeline ]
            │
            ├─► UrgencyRule                  (Immediate action, deadlines)
            ├─► ThreatLanguageRule           (Suspension, legal action, fear)
            ├─► CredentialRequestRule        (Password, OTP, PIN, CVV)
            ├─► FinancialRequestRule         (Wire transfer, UPI, card update)
            ├─► RewardRule                   (Lottery, winner, free gift lure)
            ├─► SuspiciousLinkRule           (Extracts & evaluates URLs with local UrlRiskEngine)
            ├─► ImpersonationSignalRule      (Banks, PayPal, Amazon, tech support)
            └─► SocialEngineeringPatternRule (Compounding multi-vector threat patterns)
            │
            ▼
[ Score Aggregation & Explanations ]
            │
            ▼
[ PhishingAnalysis Entity Persistence ] ── Safe Assessment Metadata Only (Zero Raw Text)
            │
            ▼
[ PhishingAnalysisResponse JSON ]
```

---

## 2. Threat Categories & Scoring Model

| Category | Typical Threat Vector | Max Score | Severity |
| :--- | :--- | :---: | :---: |
| **`URGENCY`** | Artificial time pressure (`immediately`, `within 24 hours`) | 20 | MEDIUM |
| **`THREAT`** | Account suspension, legal threats, coercive fear | 25 | HIGH |
| **`CREDENTIAL_REQUEST`** | Requests for OTP, passwords, PINs, or CVV | 30 | CRITICAL |
| **`FINANCIAL`** | Requests for wire transfers, card updates, or payments | 25 | HIGH |
| **`REWARD`** | Lottery, prize, or unsolicited gift lures | 20 | MEDIUM |
| **`SUSPICIOUS_LINK`** | Embedded links (scored via local `UrlRiskEngine`) | 30 | MEDIUM / HIGH |
| **`IMPERSONATION`** | Spoofed brand or institutional authority signals | 10 | LOW |
| **`SOCIAL_ENGINEERING`**| Multi-signal attack patterns (e.g. Fear + OTP request) | 35 | CRITICAL |

### Risk Level Thresholds:
- **`0 – 29`**: **LOW** (Standard conversational tone or low-risk alert)
- **`30 – 59`**: **MEDIUM** (Presence of urgency or reward indicators; proceed with caution)
- **`60 – 79`**: **HIGH** (Multiple compounding indicators; do not provide credentials or payments)
- **`80 – 100`**: **CRITICAL** (High-confidence social engineering attack; ignore and block sender)

---

## 3. Privacy, Data Minimization & Security Model

1. **Zero Raw Message Persistence:**  
   The original message text is **NEVER** persisted to MySQL or cached. The `phishing_analyses` table strictly stores computed risk metadata (`risk_score`, `risk_level`, `reasons`, `recommendation`, `analyzed_at`, `user_id`).
2. **Zero Sensitive Data Logging:**  
   Potential passwords, OTPs, or PII contained inside message bodies are never written to application logs.
3. **Passive Offline Evaluation:**  
   The analyzer operates 100% offline. It does not contact senders, click embedded links, or follow redirects.
4. **Strict Tenant Isolation:**  
   All history records are strictly linked to the authenticated user's JWT identity (`user_id`). Cross-tenant access attempts return `404 Not Found` (denying confirmation of record existence).

---

## 4. REST API Contract

### A. Analyze Phishing Message (`POST /api/phishing/analyze`)
- **Header:** `Authorization: Bearer <JWT>`
- **Content-Type:** `application/json`

#### Request:
```json
{
  "message": "URGENT: Your bank account will be suspended today. Click here to verify your OTP immediately: http://192.168.1.10/login"
}
```

#### Response (`HTTP 200 OK`):
```json
{
  "id": 1,
  "riskScore": 95,
  "riskLevel": "CRITICAL",
  "signals": [
    {
      "ruleName": "ARTIFICIAL_URGENCY",
      "category": "URGENCY",
      "severity": "MEDIUM",
      "score": 20,
      "explanation": "Message creates artificial urgency or time pressure to force hasty action (Keywords: urgent, immediately, today)."
    },
    {
      "ruleName": "THREAT_COERCION_LANGUAGE",
      "category": "THREAT",
      "severity": "HIGH",
      "score": 12,
      "explanation": "Message uses fear, account suspension, or coercive threat language (Indicators: suspended)."
    },
    {
      "ruleName": "CREDENTIAL_HARVESTING_REQUEST",
      "category": "CREDENTIAL_REQUEST",
      "severity": "CRITICAL",
      "score": 15,
      "explanation": "Message requests highly sensitive authentication data (e.g. otp). Legitimate organizations never request passwords or OTPs via chat/SMS."
    },
    {
      "ruleName": "COMPOUND_SOCIAL_ENGINEERING_PATTERN",
      "category": "SOCIAL_ENGINEERING",
      "severity": "CRITICAL",
      "score": 35,
      "explanation": "High-confidence social engineering attack vector detected: Authority & Urgency Pairing; Fear & Credential Harvesting."
    }
  ],
  "reasons": [
    "Message creates artificial urgency...",
    "Message uses fear...",
    "Message requests highly sensitive authentication data..."
  ],
  "recommendation": "Treat this message as highly suspicious. Do not click links, provide credentials/OTPs, transfer money, or follow urgent instructions.",
  "analyzedAt": "2026-10-08T00:05:00Z"
}
```

---

### B. Retrieve Paginated Scan History (`GET /api/phishing/history`)
- **Header:** `Authorization: Bearer <JWT>`
- **Query Params:** `page=0&size=10`

#### Response (`HTTP 200 OK`):
```json
{
  "content": [
    {
      "id": 1,
      "riskScore": 95,
      "riskLevel": "CRITICAL",
      "reasons": [
        "Message creates artificial urgency or time pressure to force hasty action",
        "Message uses fear, account suspension, or coercive threat language"
      ],
      "recommendation": "Treat this message as highly suspicious. Do not click links, provide credentials/OTPs, transfer money, or follow urgent instructions.",
      "analyzedAt": "2026-10-08T00:05:00Z"
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 1,
  "totalPages": 1,
  "last": true
}
```

---

### C. Retrieve Single Analysis Record (`GET /api/phishing/history/{id}`)
- **Header:** `Authorization: Bearer <JWT>`

#### Response (`HTTP 200 OK`):
```json
{
  "id": 1,
  "riskScore": 95,
  "riskLevel": "CRITICAL",
  "reasons": [
    "Message creates artificial urgency...",
    "Message uses fear..."
  ],
  "recommendation": "Treat this message as highly suspicious. Do not click links, provide credentials/OTPs, transfer money, or follow urgent instructions.",
  "analyzedAt": "2026-10-08T00:05:00Z"
}
```
*Note: If the requested record ID does not belong to the authenticated user, the API returns `404 Not Found`.*
