# SCHEMO — Project Specification

AI-based government scheme recommendation platform for Indian citizens.
Java Full Stack: Spring Boot, Spring MVC, Spring Security, Spring Data JPA/Hibernate,
MySQL 8, Thymeleaf, Bootstrap 5, Google Gemini API.

## 1. Objectives
- Centralized discovery of Indian government welfare schemes.
- Rule-based (Java) eligibility engine as the single authority for eligibility decisions.
- Gemini AI explains schemes, documents, and procedures in simple language (advisory only).
- Portfolio-quality production-style application.

## 2. Functional Modules
| # | Module | Description |
|---|--------|-------------|
| 1 | Landing page | Hero, how-it-works, features, benefits, FAQ, footer |
| 2 | Authentication | Register, login, logout, BCrypt, session, protected routes, roles (USER, ADMIN) |
| 3 | Profile & onboarding | Multi-step form: name, age, gender, state, district, income, occupation, education, employment, category, disability |
| 4 | Dashboard | Stats, recent recommendations, quick checker, profile completion, sidebar |
| 5 | Scheme management | Admin CRUD; scheme fields incl. eligibility params, documents, procedure, source, verified date |
| 6 | Eligibility engine | Java service comparing profile vs. configurable rules; statuses ELIGIBLE / NOT_ELIGIBLE / NEEDS_MORE_INFORMATION with reasons |
| 7 | Recommendations | Matched schemes with reasons, category filters, save/unsave |
| 8 | Scheme details | Full scheme page with sections |
| 9 | Gemini assistant | Backend-only GeminiService; env-var API key; fallbacks |
| 10 | Saved schemes | Per-user private saved list |
| 11 | Export | CSV + JSON of recommendations via backend |

## 3. Eligibility Parameters
Age, annual family income, gender, state, occupation, education; plus social
category and disability when the scheme requires them. Missing data yields
NEEDS_MORE_INFORMATION, never automatic ineligibility.

## 4. Entities & Relationships
- User (1) — (1) UserProfile
- User (1) — (N) Recommendation
- User (1) — (N) SavedScheme
- Scheme (1) — (N) EligibilityRule
- Scheme (1) — (N) Recommendation
- Recommendation (1) — (N) UserResponse (chat/eligibility responses)

## 5. REST API
- POST /api/users/register | GET/PUT /api/users/profile
- POST /api/auth/login | POST /api/auth/logout
- GET /api/schemes, /api/schemes/{id}, /api/schemes/category/{category}
- POST /api/eligibility/check | GET /api/recommendations
- POST/GET /api/saved-schemes, DELETE /api/saved-schemes/{id}
- POST /api/ai/chat
- GET /api/export/csv | /api/export/json

## 6. Constraints
- No Node.js/React/Python/Supabase/Firebase.
- Gemini never decides eligibility.
- No invented scheme data; unverified rows flagged for admin review.
- Secrets via environment variables only.

## 7. Phases
1 Project setup → 2 Database → 3 Frontend base → 4 Auth → 5 Profile →
6 Scheme mgmt → 7 Eligibility engine → 8 Recommendations → 9 Gemini →
10 Export → 11 Testing → 12 Documentation.
**Current delivery: Phases 1–2.**
