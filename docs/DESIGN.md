# SCHEMO — Architecture & Design Document

## 1. Architecture
Spring Boot monolith, layered:

```
Browser (Thymeleaf + Bootstrap 5 + JS)
        │  HTML / fetch() JSON
┌───────▼───────────────────────────────────────┐
│ Presentation  controller/ (MVC + REST)       │
│               dto/ (request/response models) │
├──────────────────────────────────────────────┤
│ Business      service/ + service.impl/       │
│               eligibility/ (rule engine)     │
│               ai/ (GeminiService)            │
├──────────────────────────────────────────────┤
│ Persistence   repository/ (Spring Data JPA)  │
│               entity/ (Hibernate)            │
│               MySQL 8                       │
└──────────────────────────────────────────────┘
Cross-cutting: security/ (Spring Security), exception/ (@ControllerAdvice),
config/, util/.
```

## 2. Package Structure (com.schemo)
- `config` — WebConfig, SecurityConfig beans
- `controller` — Page controllers (MVC) + REST controllers
- `service` / `service.impl` — interfaces + implementations
- `repository` — JpaRepository interfaces
- `entity` — User, UserProfile, Scheme, EligibilityRule, Recommendation, SavedScheme, UserResponse
- `dto` — RegisterRequest, ProfileRequest, SchemeDto, EligibilityResult, ChatRequest…
- `exception` — GlobalExceptionHandler, ResourceNotFoundException
- `security` — CustomUserDetailsService
- `eligibility` — EligibilityEngine, RuleEvaluator, result models
- `ai` — GeminiService, GeminiClient
- `util` — CsvExporter, JsonExporter, constants

## 3. Eligibility Engine Design
- `EligibilityRule` is data (entity rows per scheme), keyed by parameter
  (AGE_MIN, AGE_MAX, INCOME_MAX, GENDER, STATE, OCCUPATION, EDUCATION,
  SOCIAL_CATEGORY, DISABILITY, EMPLOYMENT).
- `RuleEvaluator` strategy per parameter type; `EligibilityEngine` aggregates:
  - all rules pass → ELIGIBLE
  - any rule fails on *provided* data → NOT_ELIGIBLE (with failing reasons)
  - any rule skipped because profile data missing → NEEDS_MORE_INFORMATION
- Gemini is never part of this decision path.

## 4. Database Schema (summary)
- `users` (id PK, email UNIQUE, password_hash, role, timestamps)
- `user_profiles` (id PK, user_id FK UNIQUE, personal/demographic fields)
- `schemes` (id PK, code UNIQUE, names, dept, category, type, benefits,
  documents, procedure, url, source, verified_date, active, verified flags)
- `eligibility_rules` (id PK, scheme_id FK, param, operator, value, description)
- `recommendations` (id PK, user_id FK, scheme_id FK, status, reasons JSON,
  created_at)
- `saved_schemes` (id PK, user_id FK, scheme_id FK, UNIQUE(user_id, scheme_id))
- `user_responses` (id PK, user_id FK, question, answer, created_at)

## 5. Security Design
- BCryptPasswordEncoder, session-based auth for web + API.
- CSRF enabled for form routes; REST CSRF token via meta tag for fetch.
- Roles: USER, ADMIN. /admin/** restricted to ADMIN.
- Secrets: SPRING_DATASOURCE_USERNAME/PASSWORD, GEMINI_API_KEY via env.

## 6. Gemini Integration
- `GeminiService` calls `https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent`
  via Spring RestClient with key from `GEMINI_API_KEY`.
- Retries/timeouts, meaningful fallback message on failure.
- Prompt scoped to scheme data from DB; AI explains only.

## 7. Theming/UI
Navy (#0B2447) / white / green (#16A34B), Bootstrap 5, custom CSS variables
for light/dark, rounded cards, sidebar dashboard layout, responsive.
