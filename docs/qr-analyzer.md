# NEXUS — QR Code Security Analyzer

## 1. Overview & Architecture

The **NEXUS QR Code Security Analyzer** inspects QR codes uploaded by users to detect hidden attack vectors, such as malicious phishing redirects, unencrypted rogue Wi-Fi beacons, and automated calling/SMS triggers.

```
[ Uploaded QR Image (Multipart) ]
                │
                ▼
[ 1. In-Memory Validation & Decode ] ──► (ZXing Decodes BinaryBitmap in RAM; no files written to disk)
                │
                ▼
[ 2. Content-Type Classification ]
                │
                ├─► URL (https://...) ────────► [ Existing UrlRiskEngine (10 Heuristic Rules) ]
                ├─► Wi-Fi Configuration ──────► [ Evaluates open/unencrypted Wi-Fi credentials ]
                ├─► vCard / Contacts ─────────► [ Evaluates embedded contact payloads ]
                ├─► Tel / SMS / Mailto ───────► [ Evaluates automated communication vectors ]
                └─► Plain Text ───────────────► [ Evaluates text commands and instructions ]
                │
                ▼
[ 3. QrAnalysis Entity Persistence ] ── Safe Classification & Scores Only (Zero Image / Raw Payload)
                │
                ▼
[ QrAnalysisResponse JSON ]
```

---

## 2. Supported QR Payloads & Risk Classification

| Content Type | Payload Example | Threat Assessment & Handling |
| :--- | :--- | :--- |
| **`URL`** | `https://nexus.defense` or `http://192.168.1.10/login` | Evaluated directly by NEXUS **URL Risk Engine** (heuristics for IP obfuscation, HTTP, phishing keywords). |
| **`WIFI`** | `WIFI:T:WPA;S:SecureCorp;P:Secret;;` | Flags open/unencrypted Wi-Fi configurations (`T:nopass`) susceptible to traffic sniffing. |
| **`CONTACT_VCARD`**| `BEGIN:VCARD...` | Evaluates contact fields to guard against spoofed vCards. |
| **`TEL` / `SMS`** | `tel:+18005550199` | Flags automated dial/SMS triggers that could induce toll-fraud. |
| **`TEXT`** | Plain text / Notes | Reviews text and warns against executing raw terminal instructions. |

---

## 3. Privacy, Data Minimization & Security Model

1. **In-Memory Decoding:**  
   Uploaded images are read directly from `InputStream` in memory using `BufferedImage`. No image files or raw byte arrays are ever saved to the server disk or database.
2. **Zero Sensitive Decoded Content Storage:**  
   The `qr_analyses` table persists only classification metadata (`decoded_content_type`, `risk_score`, `risk_level`, `reasons`, `recommendation`, `analyzed_at`, `user_id`). It deliberately **omits** raw decoded strings (such as embedded Wi-Fi passwords, personal vCards, or SMS body text).
3. **SSRF Safe & Passive:**  
   Decoded URLs are **never** opened, followed, or requested over the internet.
4. **Strict Tenant Isolation:**  
   History queries are bound to the authenticated JWT identity. Accessing another user's scan ID returns `404 Not Found`.

---

## 4. Configuration (`application.properties`)

```properties
# Multipart File Upload Configuration for QR Analyzer (Max 5MB)
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB
```

---

## 5. REST API Contract

### A. Analyze Uploaded QR Code (`POST /api/qr/analyze`)
- **Header:** `Authorization: Bearer <JWT>`
- **Content-Type:** `multipart/form-data`
- **Form Field:** `file` (Image: `.png`, `.jpg`, `.webp`, `.gif`)

#### Sample Response (`HTTP 200 OK`):
```json
{
  "id": 1,
  "contentType": "URL",
  "decodedContent": "http://192.168.1.10/login",
  "riskScore": 63,
  "riskLevel": "HIGH",
  "reasons": [
    "QR code contains an encoded web destination URL.",
    "Connection uses unencrypted HTTP protocol (vulnerable to Man-in-the-Middle interception)",
    "Destination is a raw IP address instead of a domain name (frequently used in phishing and malware drop sites)",
    "Contains sensitive authentication or urgency keyword(s): login"
  ],
  "recommendation": "High risk detected. Avoid entering passwords, banking credentials, or downloading any attachments.",
  "analyzedAt": "2026-10-08T00:10:00Z"
}
```

---

### B. Retrieve Paginated Scan History (`GET /api/qr/history`)
- **Header:** `Authorization: Bearer <JWT>`
- **Query Params:** `page=0&size=10`

#### Sample Response (`HTTP 200 OK`):
```json
{
  "content": [
    {
      "id": 1,
      "riskScore": 63,
      "riskLevel": "HIGH",
      "decodedContentType": "URL",
      "reasons": [
        "QR code contains an encoded web destination URL.",
        "Connection uses unencrypted HTTP protocol"
      ],
      "recommendation": "High risk detected. Avoid entering passwords, banking credentials, or downloading any attachments.",
      "analyzedAt": "2026-10-08T00:10:00Z"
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

### C. Retrieve Single Analysis Record (`GET /api/qr/history/{id}`)
- **Header:** `Authorization: Bearer <JWT>`

#### Sample Response (`HTTP 200 OK`):
```json
{
  "id": 1,
  "riskScore": 63,
  "riskLevel": "HIGH",
  "decodedContentType": "URL",
  "reasons": [
    "QR code contains an encoded web destination URL.",
    "Connection uses unencrypted HTTP protocol"
  ],
  "recommendation": "High risk detected. Avoid entering passwords, banking credentials, or downloading any attachments.",
  "analyzedAt": "2026-10-08T00:10:00Z"
}
```
*Note: If the requested record ID does not belong to the authenticated user, the API returns `404 Not Found`.*
