# NEXUS — Production-Grade Threat Intelligence Integration

## 1. Overview & Architecture

The **NEXUS Threat Intelligence Layer** enriches local heuristic risk analysis with external multi-vendor security telemetry. It acts as an optional, secondary verification layer without compromising the local deterministic risk engine or introducing single-provider dependency.

```
[ User Input (URL / Phishing Message / QR Code) ]
                       │
                       ▼
          [ Local Heuristic Engine ]
                       │
                       ▼
          [ Threat Intelligence Layer ] ──► (Disabled by default: nexus.threat-intel.enabled=false)
                       │
         ┌─────────────┴─────────────┐
         ▼                           ▼
[ In-Memory Cache (TTL: 10m) ]   [ Active Provider ]
                                     │
                        ┌────────────┴────────────┐
                        ▼                         ▼
             [ VirusTotal API v3 ]      [ Future Providers ]
```

---

## 2. Verified External Provider & API Specification

| Parameter | Specification |
| :--- | :--- |
| **Provider** | **VirusTotal API v3** |
| **Official Documentation** | [VirusTotal API v3 URL Endpoint Reference](https://docs.virustotal.com/reference/url-info) |
| **HTTP Method** | `GET` |
| **Endpoint URL** | `https://www.virustotal.com/api/v3/urls/{id}` |
| **URL Identifier (`{id}`)** | RFC 4648 Base64URL encoding without `=` padding of UTF-8 target URL |
| **Authentication Header** | `x-apikey: <NEXUS_THREAT_INTEL_API_KEY>` |
| **Rate Limit Handling** | Graceful degradation on HTTP 429 (`RATE_LIMITED` status) |

---

## 3. Server-Side Request Forgery (SSRF) Protection

> [!IMPORTANT]
> **SSRF Protection Model:**  
> Untrusted, user-submitted URLs are treated strictly as **passive data** and are **NEVER** used as the target host, IP, or destination for outbound backend network requests.

1. **Fixed Outbound Target:** Outbound HTTP requests are hardcoded exclusively to `https://www.virustotal.com/api/v3/urls/{id}`.
2. **No Arbitrary Fetching:** The backend never resolves user-submitted domain names, follows redirects, downloads page content, or opens user links.
3. **No Internal IP Probing:** User inputs can never target `localhost`, `127.0.0.1`, cloud metadata endpoints (`169.254.169.254`), or private VPC subnets.

---

## 4. Configuration & Environment Variables

External threat intelligence is **disabled by default** to ensure zero unsolicited network egress and enable full offline local defense.

### Configuration Properties (`application.properties`):
```properties
# Enable / Disable External Threat Intelligence (Default: false)
nexus.threat-intel.enabled=${NEXUS_THREAT_INTEL_ENABLED:false}

# Active Provider
nexus.threat-intel.provider=${NEXUS_THREAT_INTEL_PROVIDER:virustotal}

# Provider API Key (Never hardcoded or committed to version control)
nexus.threat-intel.api-key=${NEXUS_THREAT_INTEL_API_KEY:}

# Connect and Read Timeout (Milliseconds)
nexus.threat-intel.timeout-ms=${NEXUS_THREAT_INTEL_TIMEOUT_MS:3000}

# In-Memory Cache TTL (Milliseconds) - Default: 10 minutes
nexus.threat-intel.cache-ttl-ms=${NEXUS_THREAT_INTEL_CACHE_TTL_MS:600000}

# In-Memory Cache Maximum Capacity - Default: 500 entries
nexus.threat-intel.cache-max-entries=${NEXUS_THREAT_INTEL_CACHE_MAX_ENTRIES:500}
```

### How to Enable in Local Environment:
```bash
# Linux / macOS
export NEXUS_THREAT_INTEL_ENABLED=true
export NEXUS_THREAT_INTEL_API_KEY=your_virustotal_api_key_here

# Windows PowerShell
$env:NEXUS_THREAT_INTEL_ENABLED="true"
$env:NEXUS_THREAT_INTEL_API_KEY="your_virustotal_api_key_here"
```

---

## 5. In-Memory Bounded Caching & Rate Limiting

To minimize external network latency and protect against API rate limits (e.g., VirusTotal free public tier 4 requests/minute limit), NEXUS implements `ThreatIntelCache`:

1. **Cache-First Lookup:** Every URL query checks the local in-memory cache before initiating an external request.
2. **Bounded TTL:** Cached entries expire after 10 minutes (`600,000 ms`).
3. **Bounded Capacity:** Maximum 500 entries with automatic eviction to prevent heap memory exhaustion.
4. **Normalized Results Cached:** `AVAILABLE`, `NOT_FOUND`, and `RATE_LIMITED` results are cached.

---

## 6. Resilience & Graceful Degradation

If the external threat intelligence service encounters any issue:
- **HTTP 404 (Not Found):** URL indicator is not in provider database; baseline local rules apply with explanatory note.
- **HTTP 429 (Too Many Requests):** Rate limit reached; falls back gracefully to local engine without retrying aggressively.
- **HTTP 401 / 403 (Unauthorized / Forbidden):** Invalid/missing API key; returns `UNCONFIGURED` status without crashing.
- **HTTP 5xx (Server Error):** External provider outage; returns `UNAVAILABLE` status.
- **Timeout (> 3000ms):** Thread read/connect timeout; aborted without hanging user request.

In all failure modes, **the local NEXUS risk engine produces a deterministic baseline result**.

---

## 7. Deterministic Scoring Strategy

Threat intelligence enriches the local baseline score using bounded, non-additive scaling:

1. **Baseline Score ($S_{\text{local}}$):** Computed by 10 local offline security rules ($0 \le S_{\text{local}} \le 100$).
2. **Threat Intelligence Enrichment:**
   - **Malicious Consensus ($N_{\text{malicious}} > 0$):** Escalates score to critical threat threshold:
     $$\text{Final Score} = \min(100, \max(S_{\text{local}} + 40, 85))$$
   - **Suspicious Consensus ($N_{\text{suspicious}} > 0$):** Elevates score to elevated threat threshold:
     $$\text{Final Score} = \min(100, \max(S_{\text{local}} + 20, 60))$$
   - **Clean / Unknown / Unavailable:** Score remains unchanged ($S_{\text{local}}$).
3. **Invariant:** The final score is strictly clamped to $0 \le \text{Final Score} \le 100$.

---

## 8. Multi-Vector Pipeline Integration

```
1. URL Analyzer ──────► UrlRiskEngine ──► ThreatIntelligenceService
                             ▲
                             │
2. Phishing Analyzer ──► Extract URLs ──► UrlRiskEngine
                             ▲
                             │
3. QR Code Analyzer ──► Decode URL ────► UrlRiskEngine
```

- **Phishing Analyzer:** `SuspiciousLinkRule` extracts embedded URLs and evaluates them through `UrlRiskEngine` (inheriting local heuristics + threat intel + cache).
- **QR Analyzer:** `QrSecurityService` decodes QR images in RAM and routes detected URLs through `UrlRiskEngine`.
- **Zero Duplication:** All modules share a unified URL risk and threat intelligence pipeline.

---

## 9. Privacy & Data Minimization Guarantees

- **Never Transmitted to External Providers:** Passwords, user IDs, usernames, email addresses, JWT tokens, session cookies, database records, raw uploaded QR image files, or complete phishing message bodies.
- **Transmitted to External Provider:** Only the sanitized target URL string required for domain reputation verification.
