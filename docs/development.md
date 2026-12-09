# NEXUS — Developer Setup & Contributor Guide

## 1. Prerequisites & Tooling

To develop and test NEXUS locally without Docker, ensure the following tools are installed:

| Tool | Recommended Version | Verification Command |
| :--- | :--- | :--- |
| **Java JDK** | OpenJDK / Temurin 17+ | `java -version` |
| **Apache Maven** | 3.8+ | `mvn -v` |
| **Node.js** | 18.x or 20.x LTS | `node -v` |
| **npm** | 9.x+ | `npm -v` |
| **Python** | 3.10 or 3.11 | `python --version` |
| **MySQL Server** | 8.0+ | `mysql --version` |

---

## 2. Local Development Environment Setup

### 2.1 Database Configuration (MySQL)
1. Start your local MySQL server on port `3306`.
2. Create the application database:
```sql
CREATE DATABASE nexus_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

---

### 2.2 Python ML Risk Intelligence Microservice
```bash
cd ml-service

# Create and activate virtual environment
python -m venv venv
# Linux/macOS:
source venv/bin/activate
# Windows PowerShell:
.\venv\Scripts\Activate.ps1

# Install dependencies
pip install -r requirements.txt

# Run inference server on localhost:5000
python app.py
```
*Health check:* [http://localhost:5000/health](http://localhost:5000/health)

---

### 2.3 Spring Boot Core Defense Backend
```bash
cd backend

# Build and start Spring Boot application
mvn spring-boot:run
```
*The backend starts on `http://localhost:8081`.*
*Health check:* [http://localhost:8081/api/health](http://localhost:8081/api/health)

---

### 2.4 React Frontend UI
```bash
cd frontend

# Install node dependencies
npm install

# Start Vite development server
npm run dev
```
*The frontend starts on `http://localhost:5173` (or `http://localhost:3000`).*

---

## 3. Running Automated Tests

### 3.1 Backend Java Test Suites
```bash
cd backend

# Run entire test suite
mvn test

# Run specific engine and threat intel test suites
mvn test -Dtest=UrlRiskEngineTest,ThreatIntelligenceServiceTest,VirusTotalProviderTest,MlRiskServiceTest
```

### 3.2 Python ML Microservice Tests
```bash
cd ml-service
pytest test_ml_service.py -v
```

---

## 4. Coding Conventions & Architectural Rules

1. **Constructor Dependency Injection:** Never use field injection (`@Autowired` on fields). Always use constructor-based dependency injection.
2. **Passive Target URL Handling:** Target URLs submitted by users are strictly passive data. Never write code that opens socket connections or HTTP requests to user-supplied URLs.
3. **Zero Secret Hardcoding:** API keys, database passwords, and JWT secrets must be loaded via Spring `@Value("${PROPERTY_NAME:default}")` with safe development fallbacks.
4. **Data Minimization:** Never persist raw passwords, uploaded QR image files, or complete phishing message bodies to the database.
5. **Non-Blocking Resilience:** External services (Threat Intel, ML microservice) are enrichment layers. The local deterministic engine must continue functioning if external services time out or fail.
