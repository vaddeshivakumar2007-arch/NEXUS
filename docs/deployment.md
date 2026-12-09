# NEXUS — Production Deployment & Cloud Infrastructure Guide

This guide provides exhaustive, provider-specific deployment blueprints for hosting the **NEXUS Intelligent Personal Cyber Defense Platform** online for live portfolio demonstrations, evaluation, and security testing.

---

## 1. System Topology & Deployment Architecture

NEXUS comprises four decoupled tiers designed for high security, privacy, and horizontal scalability:

```
                                      [ Internet / End Users ]
                                                 │
                             ┌───────────────────┴───────────────────┐
                             │  HTTPS (Port 443)                     │  HTTPS (Port 443)
                             ▼                                       ▼
                   ┌───────────────────┐                   ┌───────────────────┐
                   │ React 18 Frontend │                   │ Spring Boot 3 API │
                   │  (Vercel/Render)  │ ───[ REST API ]──►│  (Render/Docker)  │
                   └───────────────────┘                   └─────────┬─────────┘
                                                                     │
                                             ┌───────────────────────┴───────────────────────┐
                                             │ Private Network                               │ Private Network
                                             ▼                                               ▼
                                   ┌───────────────────┐                           ┌───────────────────┐
                                   │  MySQL 8.0 Engine │                           │  Python 3.11 ML   │
                                   │  (Aiven/TiDB/VM)  │                           │  (Internal Only)  │
                                   └───────────────────┘                           └───────────────────┘
```

---

## 2. Cloud Provider Comparison & Free-Tier Suitability

| Provider / Tier | Component | Free-Tier Specs & Limits | Cold-Start Behavior | Database Included? | Est. Cost |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Vercel** | Frontend | 100 GB bandwidth/mo, global edge CDN, auto-HTTPS | Instant (0 ms) | No | **$0 / mo** |
| **Render Static** | Frontend | 100 GB bandwidth/mo, auto-HTTPS, custom domains | Instant (0 ms) | No | **$0 / mo** |
| **Render Web Service** | Backend / ML | 512 MB RAM, 0.1 CPU, 750 free instance hrs/mo | Sleeps after 15m inactivity (~50s cold start) | PostgreSQL free 30d; **No free MySQL** | **$0 / mo** |
| **Railway** | Backend / ML / DB | $5 free trial credit for first month; usage-based thereafter | Active while credits last | Yes (One-click MySQL plugin) | **$5 credit $\to$ ~$5/mo** |
| **Aiven Cloud** | Database | **100% Free Forever MySQL 8.0**: 1 CPU, 1GB RAM, 5GB storage | None (24/7 dedicated node) | Yes (Dedicated MySQL) | **$0 / mo** |
| **TiDB Cloud** | Database | **Serverless Free Tier**: 5GB storage, MySQL 8.0 compatible | None (Serverless) | Yes (MySQL dialect) | **$0 / mo** |
| **Oracle Cloud (OCI)** | All (via Docker) | **Always Free Tier**: 4 OCPU ARM Ampere, 24GB RAM, 200GB block storage | None (24/7 Dedicated VM) | Yes (Runs MySQL in Docker) | **$0 / mo** |
| **Hetzner / DO / Linode** | All (via Docker) | 1-2 vCPU, 2-4GB RAM Linux VPS | None (24/7 Dedicated VM) | Yes (Runs MySQL in Docker) | **$4 – $6 / mo** |

---

## 3. Recommended Deployment Blueprints

### Blueprint A: Multi-Provider 100% Free-Tier (Zero Cost for Student Portfolios)
Best for showcasing live portfolio projects without recurring credit card bills:
- **Frontend:** **Vercel** or **Render Static Site** (Fast, global CDN, automated HTTPS).
- **Backend:** **Render Web Service** (Java 17 Spring Boot via Docker).
- **Database:** **Aiven Free MySQL** (Managed MySQL 8.0 with automated daily backups & SSL).
- **ML Service:** **Render Web Service** (Python 3.11 FastAPI).

### Blueprint B: Single Linux VPS via Docker Compose (Recommended for True Production Feel)
Best for zero cold starts and unified single-server management:
- **Platform:** **Oracle Cloud Always Free ARM Instance** or a **$4-6/mo Cloud VPS** (DigitalOcean / Hetzner).
- **Architecture:** Runs the verified [`docker-compose.yml`](file:///c:/Users/Shiva%20Kumar/OneDrive/Desktop/NEXUS/docker-compose.yml) with Nginx reverse proxy, automated Let's Encrypt SSL via Certbot/Caddy, and internal network isolation for MySQL and ML.

---

## 4. Step-by-Step Deployment Procedure (Blueprint A: Multi-PaaS Free Tier)

### Step 4.1: Provision Persistent Cloud MySQL Database (Aiven / TiDB)
1. Sign up at [Aiven.io](https://aiven.io/) (No credit card required for free tier).
2. Create a new service: **MySQL 8.0** on the **Free Tier**.
3. Once running, copy the **Service URI** or connection credentials:
   - **Host:** `mysql-xxxx.aivencloud.com`
   - **Port:** `12345`
   - **Database:** `defaultdb` (or create `nexus_db`)
   - **User:** `avnadmin`
   - **Password:** `<Aiven_Generated_Password>`
   - **SSL Mode:** `REQUIRED` (Aiven provides a CA certificate or uses standard TLS).

### Step 4.2: Deploy Backend to Render (Docker Web Service)
1. Sign up at [Render.com](https://render.com/) and connect your GitHub repository.
2. Click **New +** $\to$ **Web Service**.
3. Select your repository and configure:
   - **Name:** `nexus-backend`
   - **Root Directory:** `backend`
   - **Runtime:** `Docker` (or Java 17)
   - **Instance Type:** `Free`
4. Add the following **Environment Variables** in the Render Dashboard:

| Key | Example Value | Description |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://host:port/nexus_db?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC` | Full Cloud JDBC URL |
| `DB_USERNAME` | `avnadmin` | Cloud database username |
| `DB_PASSWORD` | `<Aiven_Secret_Password>` | Cloud database password |
| `NEXUS_JWT_SECRET` | `<Generate_64_Char_Hex_Secret>` | 256-bit cryptographically random secret |
| `NEXUS_JWT_EXPIRATION_MS` | `86400000` | 24-hour token expiration |
| `NEXUS_CORS_ALLOWED_ORIGINS` | `https://nexus-cyber-defense.vercel.app` | Production Frontend HTTPS origin |
| `NEXUS_ML_ENABLED` | `false` *(or `true` if ML service deployed)* | Toggle ML risk scoring |
| `SWAGGER_ENABLED` | `true` *(or `false` for hardened prod)* | OpenAPI / Swagger UI toggle |
| `OPENAPI_DOCS_ENABLED` | `true` | OpenAPI schema JSON toggle |

5. Click **Create Web Service**. Wait for the build to complete and note your backend URL:
   - `https://nexus-backend.onrender.com`
6. Verify backend health probe:
   ```bash
   curl -I https://nexus-backend.onrender.com/api/health
   ```
   *Expected Response: `HTTP/2 200` with `{"status": "UP"}`.*

### Step 4.3: Deploy ML Service (Optional)
1. In Render, create a second **Web Service**:
   - **Name:** `nexus-ml-service`
   - **Root Directory:** `ml-service`
   - **Runtime:** `Docker`
   - **Instance Type:** `Free`
2. Once deployed at `https://nexus-ml.onrender.com`, update the backend environment:
   - `NEXUS_ML_ENABLED=true`
   - `NEXUS_ML_SERVICE_URL=https://nexus-ml.onrender.com`

### Step 4.4: Deploy React Frontend to Vercel / Render Static Site
1. Navigate to [Vercel.com](https://vercel.com/) (or Render Static Sites).
2. Click **Add New...** $\to$ **Project** and select your GitHub repository.
3. Configure project settings:
   - **Framework Preset:** `Vite`
   - **Root Directory:** `frontend`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
4. In the **Environment Variables** section, add:

| Key | Value | Purpose |
| :--- | :--- | :--- |
| `VITE_API_BASE_URL` | `https://nexus-backend.onrender.com/api` | Directs Axios client to production backend |

5. Click **Deploy**.
6. Once deployed, copy your production frontend URL (e.g. `https://nexus-cyber-defense.vercel.app`).
7. **Crucial Final Step:** Update `NEXUS_CORS_ALLOWED_ORIGINS` in your backend Render service to match your exact Vercel frontend URL!

---

## 5. Alternative Blueprint: Single Linux VPS via Docker Compose

For developers deploying to an Ubuntu/Debian Cloud VPS (DigitalOcean, Hetzner, Oracle Cloud):

```bash
# 1. Install Docker & Docker Compose on VPS
sudo apt update && sudo apt install -y docker.io docker-compose git

# 2. Clone repository
git clone https://github.com/nexus/nexus-cyber-defense.git /opt/nexus
cd /opt/nexus

# 3. Create production .env file
cp .env.example .env
nano .env  # Add strong passwords and your server domain/IP

# 4. Build and start all services in background
docker compose up -d --build

# 5. Verify status
docker compose ps
```

---

## 6. Post-Deployment Verification Runbook

Execute this verification checklist on the live deployed URL to certify production readiness:

- [ ] **1. HTTPS Certificate:** Verify browser shows a valid SSL lock icon with no mixed-content warnings.
- [ ] **2. Health Probe:** `GET /api/health` returns HTTP 200 `UP`.
- [ ] **3. User Registration:** Create a new test user account via UI; verify BCrypt hashing and instant JWT issuance.
- [ ] **4. User Login & Session:** Sign in with registered credentials; verify profile hydration and localStorage token persistence.
- [ ] **5. URL Risk Analyzer:** Analyze `http://test-phishing-login.xyz/verify.php`; verify risk score, signals, and recommendation render correctly.
- [ ] **6. Phishing Analyzer:** Submit a sample urgent text message; verify linguistic indicators and zero raw text storage.
- [ ] **7. QR Code Analyzer:** Upload a sample QR image; verify in-memory decoding and threat analysis.
- [ ] **8. Password Analyzer:** Test sample password strength; verify entropy score and zero server persistence.
- [ ] **9. Dashboard & History:** Verify unified metrics, charts, and recent scan logs populate for the logged-in user.
- [ ] **10. Multi-Tenant Isolation:** Log in with a second user account and verify history is strictly partitioned.
- [ ] **11. Data Persistence:** Restart backend service or trigger container reload; verify historical scans and users remain intact in the MySQL database.
- [ ] **12. SPA Refresh:** Refresh `/dashboard`, `/history`, and `/url-analyzer` directly in the browser; verify no 404 errors occur (Vercel rewrites / Nginx `try_files` working).

---

## 7. Security & Secret Management Rules

1. **Zero Secret Leakage:** Never commit `.env` files or hardcode API keys in Git.
2. **Frontend Safety:** The `VITE_API_BASE_URL` is the only environment variable embedded in client code. No database passwords, JWT signing keys, or private threat intel keys are ever exposed in client JavaScript bundles.
3. **Database Network Isolation:** In Docker Compose deployments, MySQL is attached solely to the internal network (`nexus-internal`) with no host port published.
4. **JWT Rotation:** If a JWT secret is suspected of compromise, update `NEXUS_JWT_SECRET` in cloud provider environment settings and restart the service; this immediately invalidates all previously issued tokens.

---

## 8. Backup & Disaster Recovery

### MySQL Backup Command (Manual & Automated Cron)
```bash
# Export full database dump
mysqldump -h <DB_HOST> -P <DB_PORT> -u <DB_USER> -p<DB_PASS> nexus_db > nexus_backup_$(date +%Y%m%d_%H%M%S).sql

# Restore database dump
mysql -h <DB_HOST> -P <DB_PORT> -u <DB_USER> -p<DB_PASS> nexus_db < nexus_backup.sql
```
*(Managed cloud providers like Aiven and TiDB perform automated daily point-in-time snapshots natively).*
