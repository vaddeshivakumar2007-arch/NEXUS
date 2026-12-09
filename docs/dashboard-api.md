# NEXUS — Unified Security Dashboard API

## 1. Overview & Architecture

The **NEXUS Unified Security Dashboard API** aggregates cybersecurity telemetry, threat metrics, risk distributions, and recent scan activities across all platform analyzers (URL, Phishing, QR) for the authenticated user.

```
                    ┌────────────────────────────┐
                    │  Authenticated User / UI   │
                    └─────────────┬──────────────┘
                                  │ GET /api/dashboard
                                  │ (Protected via JWT)
                                  ▼
                    ┌────────────────────────────┐
                    │    DashboardController     │
                    └─────────────┬──────────────┘
                                  │
                                  ▼
                    ┌────────────────────────────┐
                    │      DashboardService      │
                    └─────────────┬──────────────┘
                                  │
       ┌──────────────────────────┼──────────────────────────┐
       │                          │                          │
       ▼                          ▼                          ▼
┌──────────────┐          ┌────────────────┐          ┌──────────────┐
│ UrlAnalysis  │          │ Phishing       │          │ QrAnalysis   │
│ Repository   │          │ Repository     │          │ Repository   │
│ (DB Counts)  │          │ (DB Counts)    │          │ (DB Counts)  │
└──────┬───────┘          └───────┬────────┘          └──────┬───────┘
       │                          │                          │
       └──────────────────────────┼──────────────────────────┘
                                  ▼
                    ┌────────────────────────────┐
                    │ In-Memory Activity Merge   │
                    │ (Sorted Newest First)      │
                    └─────────────┬──────────────┘
                                  │
                                  ▼
                    ┌────────────────────────────┐
                    │    DashboardResponse JSON  │
                    └────────────────────────────┘
```

---

## 2. High-Performance Database Aggregations

To ensure high performance and scalability without loading thousands of records into JVM memory, the dashboard executes database-level indexed count queries:

```sql
-- Fast indexed count per user
SELECT COUNT(*) FROM url_analyses WHERE user_id = ?;

-- Fast indexed count per user and risk level
SELECT COUNT(*) FROM url_analyses WHERE user_id = ? AND risk_level = ?;
```

Indexed on `(user_id, risk_level)` and `(user_id, analyzed_at)` for $<1\text{ms}$ query response times.

---

## 3. Privacy, Data Minimization & Security Model

1. **Strict Tenant Data Isolation:**  
   Ownership is strictly derived from the authenticated JWT `SecurityContext`. No `userId` parameter is accepted from requests.
2. **Zero Sensitive Data Exposure in Recent Activity:**  
   The recent activity feed provides high-level safe summaries (e.g., target URL, "Phishing Threat Assessment", "QR Code (WIFI)"). Raw message bodies, passwords, OTPs, and image bytes are **never** included.
3. **Graceful Zero Handling:**  
   New users receive valid `0` counts across all metrics and an empty `recentActivities: []` array. No `null` pointers.

---

## 4. REST API Contract

### `GET /api/dashboard`
- **Route:** `GET /api/dashboard`
- **Header:** `Authorization: Bearer <JWT>`

#### Sample Response (`HTTP 200 OK`):
```json
{
  "user": {
    "username": "shiva",
    "email": "shiva@example.com",
    "role": "ROLE_USER"
  },
  "summary": {
    "totalScans": 25,
    "lowRiskScans": 9,
    "mediumRiskScans": 7,
    "highRiskScans": 6,
    "criticalScans": 3
  },
  "url": {
    "total": 10,
    "low": 4,
    "medium": 3,
    "high": 2,
    "critical": 1
  },
  "phishing": {
    "total": 8,
    "low": 2,
    "medium": 2,
    "high": 3,
    "critical": 1
  },
  "qr": {
    "total": 7,
    "low": 3,
    "medium": 2,
    "high": 1,
    "critical": 1
  },
  "recentActivities": [
    {
      "id": 12,
      "type": "PHISHING",
      "riskScore": 95,
      "riskLevel": "CRITICAL",
      "summary": "Phishing Threat Assessment",
      "analyzedAt": "2026-10-08T00:15:00Z"
    },
    {
      "id": 10,
      "type": "URL",
      "riskScore": 63,
      "riskLevel": "HIGH",
      "summary": "http://192.168.1.10/login",
      "analyzedAt": "2026-10-08T00:12:30Z"
    },
    {
      "id": 5,
      "type": "QR",
      "riskScore": 25,
      "riskLevel": "LOW",
      "summary": "QR Code (WIFI)",
      "analyzedAt": "2026-10-08T00:10:00Z"
    }
  ]
}
```

---

## 5. Postman Testing Steps

### Step 1: Login to Obtain JWT
```http
POST http://localhost:8081/api/auth/login
Content-Type: application/json

{
  "email": "shiva@example.com",
  "password": "Password123!"
}
```

### Step 2: Retrieve Security Dashboard
```http
GET http://localhost:8081/api/dashboard
Authorization: Bearer <JWT_TOKEN>
```

- **Without JWT:** Returns `401 Unauthorized`.
- **With Valid User JWT:** Returns the authenticated user's complete cyber defense dashboard metrics and recent scan feed.
