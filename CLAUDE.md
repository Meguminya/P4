# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

健行无忧 — 运动指导与公益健身平台 (Spring Boot + Vue 3)
- Backend: Spring Boot 3.4.3, Gradle, Java 17
- Frontend: Vue 3, Vue CLI 5
- Database: H2 (dev) / MySQL (prod profile)
- Auth: JWT + Spring Security, BCrypt passwords

## Build & Run Commands

### Backend (G:\11idea\demo\backend)
```bash
./gradlew build           # Full build
./gradlew bootRun         # Start dev server (port 8080)
./gradlew test            # Run all tests
# Single test class:
./gradlew test --tests "cn.edu.swu.rbac.controller.UserControllerTest"
# With MySQL profile:
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

### Frontend (G:\11idea\demo\frontend)
```bash
npm install               # Install dependencies
npm run serve             # Dev server (port 8081, proxies /api to :8080)
npm run build             # Production build
npm run lint              # ESLint
```

## Architecture

### Backend Package Structure
```
cn.edu.swu.rbac
├── api/                  # Business modules (split by domain)
│   ├── auth/             # Auth: login, register (public endpoints)
│   ├── users/            # User CRUD
│   ├── roles/            # Role management
│   └── permissions/      # Permission management
│       ├── controller/   # REST controllers
│       ├── service/      # Business logic
│       └── dto/          # Request/response DTOs
├── common/               # ApiResponse<T>, GlobalExceptionHandler
├── config/               # SecurityConfig, JwtConfig, SpringDocConfig
├── enums/                # PermissionAction, ResourceType
├── mapper/               # MyBatis mappers (XML in resources/mapper/)
├── model/                # JPA entities: User, Role, Permission
└── security/             # JWT: JwtTokenProvider, JwtAuthenticationFilter, etc.
```

### API Security
- `/api/auth/**` — public (login, register)
- `/api/admin/**` — requires ROLE_ADMIN
- All other `/api/**` — authenticated (JWT Bearer token)
- Method-level security via `@EnableMethodSecurity`

### Data Model (H2 in-memory dev, MySQL prod)
```
User ──m:m──> Role ──m:m──> Permission
```
Schema auto-init from `schema.sql` + `data.sql`. Default users: admin/user/guest (all password: 123456).

### Available Endpoints Summary
- POST `/api/auth/register` — register new user (defaults to ROLE_USER)
- POST `/api/auth/login` — login, returns JWT token
- GET/POST/PUT/DELETE `/api/users`, `/api/roles`, `/api/permissions` — CRUD
- Swagger UI: `/swagger-ui.html`

### API Response Format
All controllers return `ApiResponse<T>` with: `{ success, code, message, data }`.

## Frontend Notes
- `vue.config.js` proxies `/api` to `http://localhost:8080`
- Currently basic scaffolding (no vue-router, no axios installed yet)
- Main component: `TaskMarketplace.vue` (prototype UI)
