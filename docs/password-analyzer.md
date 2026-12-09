# NEXUS Password Security & Entropy Analyzer

## 1. Overview & Architecture

The **NEXUS Password Security & Entropy Analyzer** is a defensive, explainable cybersecurity module designed to evaluate password complexity, predictability, dictionary patterns, and targeted credential vulnerabilities before passwords are ever accepted or reused across accounts.

```
                    ┌────────────────────────────┐
                    │  Authenticated User / UI   │
                    └─────────────┬──────────────┘
                                  │ POST /api/password/analyze
                                  │ (Protected via JWT)
                                  ▼
                    ┌────────────────────────────┐
                    │ PasswordAnalysisController │
                    └─────────────┬──────────────┘
                                  │
                                  ▼
                    ┌────────────────────────────┐
                    │  PasswordAnalyzerService   │
                    │  (Zero-Retention Layer)    │
                    └─────────────┬──────────────┘
                                  │
                                  ▼
                    ┌────────────────────────────┐
                    │  PasswordFeatureExtractor  │
                    │ (Structural & L33t Parser) │
                    └─────────────┬──────────────┘
                                  │
                                  ▼
                    ┌────────────────────────────┐
                    │   PasswordAnalysisEngine   │
                    └─────────────┬──────────────┘
                                  │
       ┌──────────────────────────┴──────────────────────────┐
       │                                                     │
       ▼                                                     ▼
┌──────────────┐ ┌──────────────────────┐ ┌────────────────┐ ┌────────────────┐ ┌──────────────────────┐
│ Length Rule  │ │ Diversity Rule       │ │ Repetition     │ │ Sequence Rule  │ │ Common Pattern /     │
│              │ │ (Upper/Lower/Num/Sym)│ │ Rule           │ │ (123, abc, QWE)│ │ Dictionary Rule      │
└──────────────┘ └──────────────────────┘ └────────────────┘ └────────────────┘ └──────────────────────┘
       │                                                     │
       └──────────────────────────┬──────────────────────────┘
                                  ▼
                    ┌────────────────────────────┐
                    │ Deterministic Scoring      │
                    │ (0-100 Score & Signals)    │
                    └─────────────┬──────────────┘
                                  │
                                  ▼
                    ┌────────────────────────────┐
                    │  PasswordAnalysisResponse  │
                    │ (Zero-Password Retention)  │
                    └────────────────────────────┘
```

---

## 2. Strict Privacy & Zero-Retention Security Model

Passwords represent high-risk sensitive credentials. NEXUS implements defense-in-depth confidentiality controls:

1. **No Database Persistence:** There is **NO** `Password` JPA entity or repository. Analyzed passwords are never persisted to MySQL.
2. **No Audit or History Log:** Password evaluation is stateless. No history logs or telemetry records ever retain the analyzed password.
3. **No Credential Logging:** All DTOs (`PasswordAnalysisRequest`) override `.toString()` to mask the password string with `[PROTECTED]`. Loggers strictly record transient user metadata (e.g. email) and never the password content.
4. **No Response Echoing:** The API response payload returns scores, granular signal categories, and recommendations, but **never** echoes the submitted password.
5. **No External Transmission:** Passwords are never sent to third-party APIs or remote breach services.

---

## 3. BCrypt Hashing vs. Password Strength Analysis

| Feature | BCrypt Password Hashing | NEXUS Password Security Analyzer |
| :--- | :--- | :--- |
| **Purpose** | Securely storing user credentials for authentication | Evaluating password strength, entropy, and weakness patterns |
| **Algorithm** | Adaptive one-way hashing with random salt & work factor | Heuristic, rule-based deterministic multi-signal engine |
| **Input / Output** | Plaintext password $\rightarrow$ 60-character salted hash | Plaintext password $\rightarrow$ Score (0-100), Signals & Recommendations |
| **Reversibility** | Computationally infeasible (one-way) | Evaluates patterns, length, sequences, and dictionary matching |
| **Execution Location** | `AuthService.register()` & `AuthService.login()` | `PasswordAnalyzerService.analyzePassword()` |

*Note:* BCrypt is not an analyzer; it hashes passwords for storage. The NEXUS Password Analyzer evaluates password resilience before or independently of hashing.

---

## 4. Deterministic Scoring Model & Strength Tiers

The engine calculates an explainable, deterministic score between **0 and 100**:

| Score Range | Strength Level | Description |
| :--- | :--- | :--- |
| **0 – 29** | `VERY_WEAK` | Trivial to guess or crack; matches dictionary words, predictable sequences, or personal info. |
| **30 – 49** | `WEAK` | Short length or low character diversity; vulnerable to automated dictionary & brute-force tools. |
| **50 – 69** | `MODERATE` | Moderate complexity and length; acceptable for non-critical assets, but improvements recommended. |
| **70 – 84** | `STRONG` | Good length (12+ characters) and diversity; strong resistance to offline and online attacks. |
| **85 – 100** | `VERY_STRONG` | High-entropy passphrase or complex string (16+ characters); maximum resistance to cracking. |

### Hard Security Caps & Overrides
- **Common Dictionary Password Match:** Score is hard-capped at **25** (`VERY_WEAK`).
- **Personal Information Reuse (Username/Email):** Score is hard-capped at **29** (`VERY_WEAK`).
- **Length < 8 Characters:** Score is hard-capped at **45** (`WEAK` or `VERY_WEAK`).
- **Single Character Class (e.g. Numbers Only):** Score is hard-capped at **40** (`WEAK`).

---

## 5. Security Rules Catalog

1. **`PasswordLengthRule` (`LENGTH`)**:
   - Analyzes raw character length.
   - Evaluates search space expansion against brute-force computational attacks.
2. **`CharacterDiversityRule` (`CHARACTER_DIVERSITY`)**:
   - Evaluates the composition across 4 character sets: Uppercase (`A-Z`), Lowercase (`a-z`), Digits (`0-9`), and Symbols (`!@#$%^&*...`).
   - Flags single-class passwords (e.g. numeric-only, lowercase-only).
3. **`RepetitionRule` (`REPETITION`)**:
   - Detects 3+ consecutive identical characters (e.g. `aaa`, `1111`).
   - Flags low distinct character counts (e.g. `abababab`).
4. **`SequentialPatternRule` (`SEQUENCE`)**:
   - Detects numerical sequences (`123456`, `654321`).
   - Detects alphabetical sequences (`abcdef`, `fedcba`).
   - Detects standard QWERTY keyboard layout sequences (`qwerty`, `asdfgh`, `zxcvbn`).
5. **`CommonPatternRule` (`COMMON_PATTERN`)**:
   - Checks against an in-memory dictionary of frequently breached and default credentials (`password`, `admin`, `welcome`, `letmein`, `iloveyou`, etc.).
6. **`PredictableSubstitutionRule` (`PREDICTABILITY`)**:
   - Unmasks common leetspeak substitutions (`@` for `a`, `0` for `o`, `1`/`!` for `i`, `3` for `e`, `$` for `s`, `7`/`+` for `t`).
   - Flags passwords attempting to disguise common dictionary words.
7. **`PersonalInfoSimilarityRule` (`PERSONAL_INFORMATION`)**:
   - Compares candidate passwords against the authenticated user's `username` and `email` address prefix.
   - Identifies high-risk targeted credential stuffing vulnerabilities without storing or logging either value.

---

## 6. API Reference

### `POST /api/password/analyze`
Requires valid JWT authentication (`Authorization: Bearer <token>`).

#### Request Headers
```http
POST /api/password/analyze HTTP/1.1
Host: localhost:8081
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

#### Request Payload
```json
{
  "password": "Correct-Horse-Battery-Staple-2026!"
}
```

#### Response Payload (`200 OK`)
```json
{
  "strengthScore": 95,
  "strengthLevel": "VERY_STRONG",
  "signals": [
    {
      "category": "LENGTH",
      "severity": "INFO",
      "scoreImpact": 20,
      "explanation": "Excellent password length (35 characters). Long passwords exponentially increase the search space."
    },
    {
      "category": "CHARACTER_DIVERSITY",
      "severity": "INFO",
      "scoreImpact": 15,
      "explanation": "Comprehensive character diversity combining uppercase letters, lowercase letters, numbers, and symbols."
    }
  ],
  "recommendations": [
    "Use a dedicated password manager to generate and store cryptographically secure, unique passwords for every service."
  ],
  "analyzedAt": "2026-10-08T00:15:00Z"
}
```

---

## 7. Limitations & Future Roadmap
- **No Breach Check (HIBP):** Current implementation is 100% offline and rule-based. Future steps will introduce secure k-Anonymity breach lookup (e.g. Have I Been Pwned API using SHA-1 prefixes).
- **Entropy Estimation:** Theoretical mathematical entropy ($\log_2(N^L)$) is an approximation and assumes uniform character distribution. NEXUS combines structural entropy with rule heuristics for real-world accuracy.
