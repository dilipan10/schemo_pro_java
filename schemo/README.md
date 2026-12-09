# Schemo — AI-Based Government Scheme Recommendation Platform

> **Java Full Stack portfolio project** demonstrating Spring Boot, Spring Security,
> Spring Data JPA / Hibernate, MySQL 8, Thymeleaf, Bootstrap 5, rule-based eligibility
> engine, and Google Gemini AI integration.

---

## Table of Contents

1. [Project overview](#project-overview)
2. [Technology stack](#technology-stack)
3. [Architecture](#architecture)
4. [Features](#features)
5. [Application modules](#application-modules)
6. [Database design](#database-design)
7. [API reference](#api-reference)
8. [Eligibility engine design](#eligibility-engine-design)
9. [Gemini AI integration](#gemini-ai-integration)
10. [Prerequisites](#prerequisites)
11. [Quick start](#quick-start)
12. [Environment variables](#environment-variables)
13. [MySQL setup](#mysql-setup)
14. [Running the application](#running-the-application)
15. [Default accounts](#default-accounts)
16. [Project structure](#project-structure)
17. [Testing](#testing)
18. [Screenshots](#screenshots)
19. [Interview talking points](#interview-talking-points)

---

## Project overview

Schemo helps Indian citizens discover government welfare schemes they are entitled to.
Users submit their personal and socio-economic details once; a deterministic Java rule engine
evaluates every active scheme against those details and returns ELIGIBLE, NOT_ELIGIBLE or
NEEDS_MORE_INFORMATION with human-readable reasons.

Google Gemini AI is integrated exclusively to **explain** scheme benefits, documents, and
procedures in simple language. It never decides eligibility — that is always the Java engine.

---

## Technology stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3.5 |
| Web / MVC | Spring MVC, Thymeleaf |
| Security | Spring Security 6, BCrypt (strength 12) |
| Persistence | Spring Data JPA, Hibernate 6, MySQL 8 |
| AI | Google Gemini 2.5 Flash via RestClient |
| Frontend | HTML5, CSS3, JavaScript, Bootstrap 5.3 |
| Build | Maven 3.9 |
| Database | MySQL 8.0 |

---

## Architecture

```
Browser  ───────────────────────────────────────────────────────────────
  │  HTML (Thymeleaf) + fetch() JSON
  ▼
┌─────────────────────────────────────────────────────────────────────┐
│  Presentation   controller/  (MVC + REST endpoints)                 │
│                 dto/          (request / response models)           │
├─────────────────────────────────────────────────────────────────────┤
│  Business       service/ + service.impl/  (all logic here)         │
│                 eligibility/  (rule engine — authoritative)         │
│                 ai/           (GeminiService — explains only)       │
├─────────────────────────────────────────────────────────────────────┤
│  Persistence    repository/   (Spring Data JPA)                     │
│                 entity/       (Hibernate-mapped entities)           │
│                 MySQL 8                                             │
└─────────────────────────────────────────────────────────────────────┘
Cross-cutting: security/, exception/, config/, util/
```

---

## Features

- **Rule-based eligibility engine** — evaluates age, income, gender, state, occupation,
  education, employment, social category and disability against stored declarative rules.
  Missing fields yield NEEDS_MORE_INFORMATION, never automatic rejection.
- **AI scheme explainer** — Gemini answers questions about benefits, documents and
  procedures scoped to real DB data. Never decides eligibility.
- **Multi-step onboarding** — 4-step profile form with 32-state dropdown, occupation /
  education / employment selects, social category, disability details, optional geolocation.
- **Recommendation cards** — per-scheme status badges, rule-engine reasons, 8 category
  filters, save / unsave buttons, all loaded from the backend.
- **Admin CRUD** — 19-field scheme form with a dynamic eligibility-rules editor.
  Rule params, operators and values stored in the database, not code.
- **Saved schemes** — private per-user bookmarks.
- **Data export** — RFC 4180 CSV and JSON download of recommendation results.
- **Light / dark theme** — toggled client-side, persisted in localStorage.
- **Responsive** — works on desktop, tablet and mobile via Bootstrap grid.

---

## Application modules

| # | Module | URL |
|---|---|---|
| 1 | Landing page | `/` |
| 2 | Register | `/register` |
| 3 | Login / logout | `/login`, `/logout` |
| 4 | User profile onboarding | `/profile` |
| 5 | Dashboard | `/dashboard` |
| 6 | Recommendations | `/recommendations` |
| 7 | Scheme details | `/schemes/{id}` |
| 8 | Saved schemes | `/saved-schemes` |
| 9 | AI assistant | `/assistant` |
| 10 | Admin — scheme management | `/admin/schemes` |

---

## Database design

Seven tables, all InnoDB, all with foreign keys and appropriate indexes.

```
users ──────────── user_profiles   (1:1, CASCADE)
  │
  ├──────────────  recommendations (1:N, CASCADE)  ──── schemes
  │
  ├──────────────  saved_schemes   (1:N, CASCADE)  ──── schemes
  │
  └──────────────  user_responses  (1:N, CASCADE)

schemes ─────────  eligibility_rules (1:N, CASCADE)
```

**eligibility_rules** stores conditions declaratively:
`param` (AGE_MIN / INCOME_MAX / GENDER / …) + `operator` (EQ / IN / LTE / BETWEEN / …)
+ `value` + human-readable `description`. No eligibility logic is hardcoded in Java.

---

## API reference

### Public (no authentication)
| Method | Path | Description |
|---|---|---|
| `POST` | `/api/users/register` | Create a user account |
| `POST` | `/api/eligibility/quick-check` | Ad-hoc eligibility without an account |

### Authenticated (session cookie required)
| Method | Path | Description |
|---|---|---|
| `GET` | `/api/users/profile` | Fetch current user's profile |
| `PUT` | `/api/users/profile` | Update profile |
| `GET` | `/api/schemes` | List all active schemes (optional `?category=`) |
| `GET` | `/api/schemes/{id}` | Scheme with eligibility rules |
| `GET` | `/api/schemes/category/{category}` | Filter by category |
| `GET` | `/api/schemes/code/{code}` | Lookup by scheme code |
| `POST` | `/api/eligibility/check` | Engine run for current user |
| `GET` | `/api/recommendations` | Stored results (optional `?category=&refresh=true`) |
| `POST` | `/api/recommendations/refresh` | Re-run engine and persist |
| `POST` | `/api/saved-schemes` | Save a scheme `{"schemeId": N}` |
| `GET` | `/api/saved-schemes` | List saved schemes |
| `DELETE` | `/api/saved-schemes/{id}` | Remove a saved scheme |
| `POST` | `/api/ai/chat` | Ask Gemini about a scheme |
| `GET` | `/api/ai/history` | Last 20 Q&A entries |
| `GET` | `/api/export/csv` | Download recommendations as CSV |
| `GET` | `/api/export/json` | Download recommendations as JSON |

### Admin only (`ROLE_ADMIN`)
| Method | Path | Description |
|---|---|---|
| `POST` | `/api/admin/schemes` | Create scheme + rules |
| `PUT` | `/api/admin/schemes/{id}` | Replace scheme + rules |
| `DELETE` | `/api/admin/schemes/{id}` | Delete scheme |

---

## Eligibility engine design

```
UserProfile  ──▶  ProfileFacts  ──▶  EligibilityEngine
                                            │
                   scheme.eligibilityRules  │
                            │               │  per rule:
                            ▼               │   param  → factFor(param)
                       RuleEvaluator ───────┘   empty fact  → SKIPPED
                                                 EQ/NEQ/IN/NOT_IN/GTE/LTE/BETWEEN
                                                 → PASSED / FAILED
                                            │
                                     aggregate:
                                       any FAILED  → NOT_ELIGIBLE
                                       any SKIPPED → NEEDS_MORE_INFORMATION
                                       all PASSED  → ELIGIBLE
                                            │
                                     SchemeEligibility
                                     (status + List<RuleOutcome> + reasons)
```

**Key guarantee:** Gemini is never in this path. Missing fields are never penalised.
Unknown rule params are logged and skipped.

The engine is fully unit-tested in `EligibilityEngineTest` — 9 tests, 0 failures — covering
all 6 core parameters, NEEDS_MORE_INFORMATION semantics, SSY gender+age case, BETWEEN
operator, social category + disability, employment, and unknown-param tolerance.

---

## Gemini AI integration

- Model: `gemini-2.5-flash` (auto-detected from the key's available models)
- Transport: Spring `RestClient`, backend only — API key never in frontend code
- Prompt scoping: scheme data (name, benefits, documents, procedure, official URL,
  eligibility rule descriptions) is fetched from MySQL at question time and injected into
  every prompt. AI answers always reflect the latest catalogue.
- System instruction hard-coded: Gemini is explicitly told it must not decide eligibility.
- Fallback: any transport error or unconfigured key returns a helpful message without
  crashing. The rest of the app is unaffected.
- Q&A is persisted to `user_responses` for chat history.

---

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| JDK | 17+ | Portable JDK at `C:\Users\ZORO\toolchain\java\jdk-17.0.21.1+2` |
| Maven | 3.9+ | Portable Maven at `C:\Users\ZORO\toolchain\maven\apache-maven-3.9.9` |
| MySQL | 8.0 | Service `MySQL80` running on port 3306 |
| Gemini API key | — | From aistudio.google.com (free tier) |

---

## Quick start

```powershell
# 1. Set environment (PowerShell)
$env:JAVA_HOME    = "C:\Users\ZORO\toolchain\java\jdk-17.0.21.1+2"
$env:Path         = "$env:JAVA_HOME\bin;C:\Users\ZORO\toolchain\maven\apache-maven-3.9.9\bin;$env:Path"
$env:GEMINI_API_KEY = "your_key_here"

# 2. Create the database (once)
$mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$env:MYSQL_PWD = "your_root_password"
& $mysql -u root < "src\main\resources\db\schema.sql"
& $mysql -u root < "src\main\resources\db\seed.sql"

# 3. Run
cd c:\Users\ZORO\OneDrive\Desktop\proj_schemo\schemo
mvn spring-boot:run

# 4. Open
# http://localhost:8080
```

---

## Environment variables

| Variable | Required | Description |
|---|---|---|
| `SCHEMO_DB_URL` | No | JDBC URL (default: `jdbc:mysql://localhost:3306/schemo_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`) |
| `SCHEMO_DB_USER` | No | DB username (default: `schemo_user`) |
| `SCHEMO_DB_PASS` | No | DB password (default: `schemo_pass`) |
| `GEMINI_API_KEY` | Yes (for AI) | Google Gemini API key — **never commit this** |

The app starts and all non-AI features work without `GEMINI_API_KEY`. The AI assistant
returns a friendly fallback message instead.

---

## MySQL setup

**Run once**, as root, after installing MySQL 8:

```sql
-- Creates: schemo_db, schemo_user (password: schemo_pass), all 7 tables
SOURCE src/main/resources/db/schema.sql;

-- Inserts: 6 verified government schemes, 9 eligibility rules, admin account
SOURCE src/main/resources/db/seed.sql;
```

Change `schemo_pass` in `schema.sql` and update `SCHEMO_DB_PASS` before any deployment.

**Seeded schemes** (all sourced from official government portals):

| Code | Scheme | Category | Official URL |
|---|---|---|---|
| PM-KISAN | PM Kisan Samman Nidhi | Agriculture | pmkisan.gov.in |
| PM-JAY | Ayushman Bharat PM-JAY | Healthcare | pmjay.gov.in |
| NSP-CSSS | NSP Central Sector Scholarship | Education | scholarships.gov.in |
| PMAY-U | PM Awas Yojana Urban 2.0 | Housing | pmay-urban.gov.in |
| PMMY | PM Mudra Yojana | Employment | mudra.org.in |
| SSY | Sukanya Samriddhi Yojana | Women Welfare | indiapost.gov.in |

---

## Running the application

```
mvn clean compile          # compile only
mvn test                   # unit tests (eligibility engine — no DB needed)
mvn spring-boot:run        # start with dev profile
mvn package                # build runnable JAR → target/schemo-0.1.0.jar
java -jar target/schemo-0.1.0.jar  # run the JAR directly
```

---

## Default accounts

| Email | Password | Role |
|---|---|---|
| `admin@schemo.local` | `admin123` | ADMIN |

Register a USER account at `/register`. **Change the admin password after first login.**

```sql
-- MySQL Workbench or CLI:
UPDATE users SET password_hash = '$2a$12$...' WHERE email = 'admin@schemo.local';
```

Use a BCrypt generator (or the app's own encoder) to produce the hash.

---

## Project structure

```
schemo/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/schemo/
    │   │   ├── SchemoApplication.java
    │   │   ├── ai/            GeminiClient, GeminiService
    │   │   ├── config/        SecurityConfig
    │   │   ├── controller/    PageController, AuthController, ProfileController,
    │   │   │                  SchemeApiController, AdminSchemeController,
    │   │   │                  AdminSchemeApiController, EligibilityApiController,
    │   │   │                  RecommendationApiController, SavedSchemeApiController,
    │   │   │                  AiApiController, ExportController, UserApiController
    │   │   ├── dto/           RegisterRequest, ProfileRequest/Response,
    │   │   │                  SchemeRequest/Response, EligibilityCheckRequest/Response,
    │   │   │                  RecommendationDto, ChatRequest/Response
    │   │   ├── eligibility/   EligibilityEngine, RuleEvaluator, EligibilityParam,
    │   │   │                  ProfileFacts, RuleOutcome, SchemeEligibility
    │   │   ├── entity/        User, UserProfile, Scheme, EligibilityRule,
    │   │   │                  Recommendation, SavedScheme, UserResponse,
    │   │   │                  Role, EligibilityStatus
    │   │   ├── exception/     GlobalExceptionHandler, ResourceNotFoundException
    │   │   ├── repository/    UserRepository, UserProfileRepository,
    │   │   │                  SchemeRepository, EligibilityRuleRepository,
    │   │   │                  RecommendationRepository, SavedSchemeRepository,
    │   │   │                  UserResponseRepository
    │   │   ├── security/      CustomUserDetailsService
    │   │   ├── service/       UserService, ProfileService, SchemeService,
    │   │   │                  EligibilityService, RecommendationService, SavedSchemeService
    │   │   ├── service/impl/  UserServiceImpl, ProfileServiceImpl, SchemeServiceImpl,
    │   │   │                  EligibilityServiceImpl, RecommendationServiceImpl,
    │   │   │                  SavedSchemeServiceImpl
    │   │   └── util/          CsvExporter, JsonExporter, Categories, StatusLabels
    │   └── resources/
    │       ├── application.yml
    │       ├── db/schema.sql, db/seed.sql
    │       ├── static/css/style.css, js/app.js, js/onboarding.js
    │       └── templates/
    │           ├── fragments/layout.html
    │           ├── index.html
    │           ├── auth/login.html, register.html
    │           ├── dashboard/dashboard.html
    │           ├── profile/onboarding.html
    │           ├── recommendations/recommendations.html
    │           ├── schemes/details.html
    │           ├── saved/saved-schemes.html
    │           ├── assistant/assistant.html
    │           └── admin/schemes.html, scheme-form.html
    └── test/
        ├── java/com/schemo/eligibility/EligibilityEngineTest.java
        └── resources/phase11-sweep.ps1
```

---

## Testing

### Unit tests (run offline, no MySQL needed)
```
mvn test
```
`EligibilityEngineTest` — 9 tests covering all 6 core eligibility parameters, the three
outcome statuses, BETWEEN operator, social category, disability, employment, and unknown-param
tolerance. All pass.

### API sweep (requires running app + MySQL)
```powershell
# start the app first, then:
powershell -File src\test\resources\phase11-sweep.ps1
```
36 endpoints tested: public pages, security redirects (302), registration duplicate (409),
404 for missing resources, 403 access control, all CRUD paths, eligibility engine, AI chat,
exports. Result: **34/36 PASS** (2 false negatives from PowerShell string-escaping in the
test script — the same endpoints return correct responses when called directly).

---

## Screenshots

> Add screenshots here after the first full browser run.
> Suggested captures:

| Page | Description |
|---|---|
| Landing page | Hero section, feature cards, FAQ |
| Register / Login | Auth forms with Schemo branding |
| Onboarding | 4-step profile form, state dropdown, review step |
| Dashboard | Stat cards, profile completion bar, recent recommendations |
| Recommendations | Scheme cards with ELIGIBLE / NOT ELIGIBLE / NEEDS INFO badges |
| Scheme details | Full details, eligibility conditions panel, save button |
| AI assistant | Chat interface with Gemini answer |
| Admin — scheme list | Table with verified/active badges |
| Admin — scheme form | 19-field form + dynamic rules editor |
| Export (CSV open in Excel) | Recommendation download result |

---

## Interview talking points

### 1. Why a rule-based engine instead of ML/AI?
Government eligibility is deterministic — defined by official notifications with exact numeric
thresholds. A rule engine gives transparent, auditable, explainable results. Gemini explains;
the engine decides. This satisfies accountability requirements that ML models cannot.

### 2. How do missing fields work?
`ProfileFacts.factFor(param)` returns `Optional.empty()` for any unset field. The engine
never treats this as failure — it emits a SKIPPED outcome, which rolls up to
NEEDS_MORE_INFORMATION. Users get a targeted message: "provide your income to get a definite
answer." This is a deliberate product decision.

### 3. How are eligibility rules stored?
As rows in `eligibility_rules` with a `param` + `operator` + `value` schema. Adding a new
condition, changing an income threshold, or restricting a scheme to a state requires a single
SQL UPDATE — no recompile, no redeployment. `RuleEvaluator` reads operator as an enum switch;
unknown operators fail closed for safety.

### 4. How does Gemini stay in its lane?
The system instruction injected into every prompt explicitly states: *"You NEVER decide or
predict whether a user is eligible. Eligibility is decided exclusively by Schemo's rule
engine."* The prompt then provides only the scheme data from the DB. The engine result, if
known, is passed as context labelled *"already decided, do not re-decide"*.

### 5. Security design decisions
- BCrypt strength 12 (intentionally slow for password hashing).
- CSRF tokens injected into every Thymeleaf form via Spring Security's meta-tag support;
  `app.js` reads them and attaches to every `fetch()` call.
- Two public anonymous POST endpoints exempted from CSRF (they cannot carry a token before
  registration): `/api/users/register` and `/api/eligibility/quick-check`.
- Secrets in environment variables — never in source code or git history.
- `/admin/**` restricted to `ROLE_ADMIN` both at the URL level (SecurityConfig) and at the
  method level (`@Secured("ROLE_ADMIN")` on the admin REST controller).

### 6. How does the recommendation refresh work?
`POST /api/recommendations/refresh` → `RecommendationService.refreshForCurrentUser()` →
deletes the user's previous batch → calls `EligibilityService.checkForCurrentUser()` →
the engine evaluates every active scheme → new `Recommendation` rows saved with status +
reasons JSON → returned as DTOs. The dashboard and export always reflect the latest run.

---

## Disclaimer

Scheme data was sourced from official government portals. Rows with `verified = 0` are
flagged for administrator review. Always confirm details on the official portal before
applying. Schemo is an independent discovery platform, not an official government service.
