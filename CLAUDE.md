# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

健行无忧 — 运动指导与公益健身平台 (Spring Boot + Vue 3)
- Backend: Spring Boot 3.4.3, Gradle, Java 17, Virtual Threads enabled
- Frontend: Vue 3 (Composition API), Vue CLI 5, JavaScript (ES6+)
- Database: H2 in-memory (dev) / MySQL (prod profile via `spring.profiles.active=mysql`)
- Auth: JWT + Spring Security, BCrypt passwords
- ORM: Hybrid — Spring Data JPA (entity relations) + MyBatis (complex queries)

## Current State

The project is in **early development** — RBAC auth module is complete, entity layer is being expanded for business modules.

### What's Done (Working)
- RBAC: User/Role/Permission full CRUD with JWT auth
- 15 passing tests (controller, service, mapper, security layers)
- H2 in-memory dev database with schema.sql + data.sql auto-init
- Swagger at `/swagger-ui.html`

### What's In Progress (Entities Extended, No Tables Yet)
- `User` entity: added `phone`, `avatar`, `category` (UserCategory enum)
- `CoachLevel` entity: coach level definitions
- `CoachProfile` entity: one-to-one link to User, many-to-one link to CoachLevel
- Enums: `UserCategory`, `CoachStatus`, `OrderStatus`, `TaskStatus`, `TaskType`
- **Note:** schema.sql still only has RBAC tables — new business tables (coach_levels, coach_profiles, tasks, orders, etc.) haven't been created yet

### What's Not Started
- Business APIs (tasks, orders, coaches, reviews, points, admin)
- Frontend routing (no vue-router, no axios installed yet)
- Business UI pages

## Build & Run Commands

### Backend (from `backend/` directory)
```bash
./gradlew build                # Full build
./gradlew bootRun              # Dev server (port 8080, H2 in-memory)
./gradlew test                 # Run all tests
# Single test class:
./gradlew test --tests "cn.edu.swu.je.controller.UserControllerTest"
# Run tests matching pattern:
./gradlew test --tests "cn.edu.swu.je.controller.*"
# MySQL profile:
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

### Frontend (from `frontend/` directory)
```bash
npm install                    # Install dependencies
npm run serve                  # Dev server (port 8081, proxies /api to :8080)
npm run build                  # Production build
npm run lint                   # ESLint
```

## Project Structure

### Backend (`backend/src/main/java/cn/edu/swu/je/`)
```
├── api/                       # Business modules
│   ├── auth/                  # Login, register (public endpoints)
│   ├── users/                 # User CRUD
│   ├── roles/                 # Role management
│   └── permissions/           # Permission management
│       ├── controller/        # REST controllers
│       ├── service/           # Business logic (interface + Impl)
│       └── dto/               # Request/response DTOs (under dto/request/, dto/response/)
├── common/                    # ApiResponse<T>, GlobalExceptionHandler
├── config/                    # SecurityConfig, JwtConfig, SpringDocConfig
├── enums/                     # 7 enums: PermissionAction, ResourceType, UserCategory,
│                              #   CoachStatus, OrderStatus, TaskStatus, TaskType
├── mapper/                    # MyBatis mapper interfaces (4: User, Role, Permission, UserRole)
├── model/                     # JPA entities: User, Role, Permission, CoachLevel, CoachProfile
└── security/                  # JWT: JwtTokenProvider, JwtAuthenticationFilter, entry point, etc.
```

### Backend Resources
```
src/main/resources/
├── schema.sql                 # RBAC tables only (users, roles, permissions, user_role, role_permission)
├── data.sql                   # Default users: admin/user/guest (pw: 123456)
├── application.yml            # H2 default, MySQL profile, JWT config, MyBatis config
└── mapper/                    # 4 MyBatis XML mappers (User, Role, Permission, UserRole)
```

### Frontend (early stage)
```vue
App.vue → TodoApp.vue (functional), TaskMarketplace.vue (prototype UI scaffold)
```
No router, no state management, no axios — components use mock data.

### Tests (backend)
```
src/test/java/cn/edu/swu/je/
├── controller/    # 5 test classes (Auth, User, Role ×2, Permission) — Web MVC tests
├── service/       # 3 test classes (User, Role, Permission)
├── mapper/        # 4 test classes (User, Role, Permission, UserRole)
├── security/      # 2 test classes (JWT provider, filter, UserDetailsService)
├── auth/          # 1 test class (AuthController)
└── Jwt/           # 2 utility tests (BCrypt)
```

## Key API Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | Public | Register user (defaults ROLE_USER) |
| POST | `/api/auth/login` | Public | Login, returns JWT token |
| GET | `/api/users/me` | JWT | Current user info |
| GET/POST/PUT/DELETE | `/api/users/**` | JWT | User CRUD |
| GET/POST/PUT/DELETE | `/api/roles/**` | JWT | Role CRUD |
| GET/POST/PUT/DELETE | `/api/permissions/**` | JWT | Permission CRUD |
| GET/PUT | `/api/admin/**` | ADMIN | Admin operations |

All responses use `ApiResponse<T>`: `{ success, code, message, data }`.

## Security
- `/api/auth/**` — public (login, register)
- `/api/admin/**` — requires ROLE_ADMIN
- All other `/api/**` — authenticated (JWT Bearer token)
- Method-level: `@PreAuthorize` via `@EnableMethodSecurity`
- Dev openings: `/h2-console/**`, `/swagger-ui/**`, `/v3/api-docs/**`
