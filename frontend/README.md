# NEXUS — Intelligent Personal Cyber Defense Platform (Frontend)

The **NEXUS Frontend** is a modern, responsive React single-page application built to interface with the NEXUS Spring Boot security backend.

---

## 1. Technologies

- **React 18**: Modern component architecture with functional components and hooks.
- **Vite 5**: Next-generation frontend tooling and fast HMR dev server.
- **React Router 6 (`react-router-dom`)**: Client-side routing with nested layout shells and protected route guards.
- **Axios**: HTTP client with request/response interceptors for JWT Bearer token management and unified error handling.
- **Lucide React (`lucide-react`)**: Clean cybersecurity and tech iconography.
- **Vanilla CSS Design System**: Custom dark-mode design system with CSS custom properties, responsive grids, and glassmorphic panels.

---

## 2. Directory Structure

```
frontend/
├── public/
│   └── favicon.svg              # NEXUS cybersecurity brand icon
├── src/
│   ├── assets/                  # Static assets and media
│   ├── components/
│   │   ├── common/
│   │   │   ├── LoadingSpinner.jsx   # Reusable cybersecurity loading spinner
│   │   │   ├── StatusBadge.jsx      # Standardized risk & status pill (LOW, HIGH, etc.)
│   │   │   └── ProtectedRoute.jsx   # JWT route guard redirecting unauthenticated users
│   │   └── layout/
│   │       ├── Header.jsx           # Top navigation with live backend telemetry
│   │       └── Sidebar.jsx          # Collapsible responsive sidebar with module links
│   ├── context/
│   │   └── AuthContext.jsx          # Global authentication state, JWT storage & session
│   ├── hooks/
│   │   └── useAuth.js               # Custom hook for easy access to AuthContext
│   ├── layouts/
│   │   └── AppLayout.jsx            # Shell layout wrapping Sidebar, Header, and Outlet
│   ├── pages/
│   │   ├── Login.jsx                # User authentication portal
│   │   ├── Register.jsx             # Account registration portal
│   │   ├── Dashboard.jsx            # Cyber defense overview & module cards
│   │   ├── UrlAnalyzer.jsx          # URL Risk Engine interface
│   │   ├── PhishingAnalyzer.jsx     # Phishing Message analyzer interface
│   │   ├── QrAnalyzer.jsx           # QR Code Security analyzer interface
│   │   ├── PasswordAnalyzer.jsx     # Password Entropy analyzer interface
│   │   ├── History.jsx              # Audit & Scan history interface
│   │   ├── Profile.jsx              # User credentials & role profile
│   │   └── NotFound.jsx             # 404 error page
│   ├── services/
│   │   ├── api.js                   # Configured Axios instance with JWT interceptors
│   │   ├── authService.js           # Auth API service (login, register, user profile)
│   │   └── dashboardService.js      # Dashboard telemetry API service
│   ├── utils/
│   │   └── constants.js             # API routes, storage keys, and risk tiers
│   ├── App.jsx                      # Route definitions and context provider tree
│   ├── main.jsx                     # Application entry point
│   └── index.css                    # Centralized cybersecurity design system
├── .env.example                     # Environment template
├── .env                             # Local environment configuration
├── index.html                       # HTML entry point with Inter & JetBrains Mono fonts
├── vite.config.js                   # Vite configuration (port 5173)
├── package.json                     # Dependencies and scripts
└── README.md                        # Documentation
```

---

## 3. Environment Variables

Create `.env` inside `NEXUS/frontend`:

```env
VITE_API_BASE_URL=http://localhost:8081/api
```

---

## 4. Installation & Development

### Step 1: Install Dependencies
```bash
cd frontend
npm install
```

### Step 2: Start Development Server
```bash
npm run dev
```

The frontend will run at:
```
http://localhost:5173
```

---

## 5. Security & Privacy Guarantees

1. **Token Isolation:** JWT tokens are stored client-side in `localStorage` under `nexus_jwt_token` and automatically transmitted via `Authorization: Bearer <token>` header interceptors.
2. **Zero Password Storage:** Passwords submitted during login, registration, or password entropy analysis are **never** stored client-side.
3. **Session Auto-Expiry:** If the backend returns a `401 Unauthorized` response, the Axios interceptor automatically clears expired credentials and prompts re-authentication.
4. **CORS Alignment:** Dev server runs on port `5173`, which is pre-authorized in the backend `SecurityConfig.java`.
