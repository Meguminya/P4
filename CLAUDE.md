# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**健行无忧 (Kinetic Archive)** — A fitness guidance and public welfare platform connecting coaches with students (college/middle school) and seniors. Built with Spring Boot 3 + Vue 3, frontend-backend separated architecture.

## Build & Run Commands

### Backend (Gradle, Java 21)
```bash
cd backend
./gradlew bootRun              # Start dev server (H2, port 8080)
./gradlew bootRun --args='--spring.profiles.active=mysql'  # MySQL mode
./gradlew test                 # Run all tests
./gradlew bootJar              # Build production jar
```

### Frontend (Vue CLI 5, npm)
```bash
cd frontend
npm install                    # Install dependencies
npm run serve                  # Dev server (port 8081, proxies /api to :8080)
npm run build                  # Production build
npm run lint                   # ESLint check
```

### Test Commands
```bash
cd backend
./gradlew test                 # All tests
./gradlew test --tests "cn.edu.swu.je.controller.*"   # Controller tests
./gradlew test --tests "cn.edu.swu.je.service.*"       # Service tests
./gradlew test --tests "cn.edu.swu.je.mapper.*"        # Mapper tests
```

### Access Points
| Service | URL |
|---------|-----|
| Frontend | http://localhost:8081 |
| Backend API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2 Console | http://localhost:8080/h2-console |

## Project Structure

```
demo/
├── backend/                          # Spring Boot 3 backend
│   └── src/main/java/cn/edu/swu/je/
│       ├── api/                      # Business modules (feature-based)
│       │   ├── auth/                 # Auth: login, register, JWT
│       │   ├── users/                # User management
│       │   ├── roles/                # RBAC role management
│       │   ├── permissions/          # RBAC permission management
│       │   ├── tasks/                # Task CRUD, marketplace
│       │   ├── coaches/              # Coach profile, certification
│       │   └── order/                # Order management (accept/complete)
│       ├── common/                   # ApiResponse<T>, GlobalExceptionHandler
│       ├── config/                   # SecurityConfig, JwtConfig, Swagger, H2
│       ├── enums/                    # TaskStatus, OrderStatus, UserCategory, etc.
│       ├── mapper/                   # MyBatis mapper interfaces (XML in resources/mapper/)
│       ├── model/                    # JPA entities (User, Role, Permission, Task, etc.)
│       └── security/                 # JWT filter, token provider, custom UserDetails
│
├── frontend/                         # Vue 3 (Composition API, no Pinia yet)
│   └── src/
│       ├── api/index.js              # Axios client with JWT interceptor
│       ├── router/index.js           # Vue Router with auth guard
│       ├── store/auth.js             # Simple auth state (localStorage-based)
│       ├── views/                    # Page components
│       │   ├── TaskMarketplace.vue    # Main task listing page
│       │   ├── TaskCreate.vue         # Publish a task
│       │   ├── TaskDetail.vue         # Task detail view
│       │   ├── LoginView.vue          # Login form
│       │   ├── RegisterView.vue       # Registration form
│       │   ├── CoachRegister.vue      # Coach certification application
│       │   └── CoachOrders.vue        # Coach order list
│       └── App.vue                   # Root component
│
├── homework/                         # Weekly homework submissions
├── ProjectDescription/               # Project planning & requirements docs
└── reports/                          # Experiment reports
```

## Architecture

### Backend Layered Architecture
```
Controller → Service → Mapper (MyBatis) / Repository (JPA) → Database
```

- **Controller**: REST endpoints, `@Valid` parameter validation, returns `ApiResponse<T>`
- **Service**: Business logic, `@Transactional`, orchestrates domain operations
- **Persistence**: JPA for entity relationship management (RBAC), MyBatis for complex queries
- **Security**: JWT stateless auth via `JwtAuthenticationFilter`, BCrypt passwords, `@PreAuthorize` method-level RBAC

### Dual ORM Pattern
- **JPA** — Manages entity relationships (User ↔ Role ↔ Permission many-to-many). `ddl-auto: none`, schema managed via `schema.sql` + `data.sql`.
- **MyBatis** — Complex queries for task marketplace filtering, coach ranking, order statistics. XML mappers in `resources/mapper/`.

### Concurrency Control (Order Acceptance)
Three-layer protection against duplicate order acceptance:
1. Database UNIQUE constraint on `orders.task_id`
2. JPA `@Version` optimistic locking on `Task` entity
3. `@Transactional` for atomic status check + order creation

### Unique Features
- **Public welfare integration**: Coaches earn "公益积分" (public welfare points) for free senior sessions → level up → reduced platform commission rate
- **Coach level system**: 青铜(0pts) → 白银(100) → 黄金(300) → 钻石(500), each tier reduces commission and increases daily order limit

## Database

- Dev: H2 in-memory (MySQL compatibility mode), auto-initialized from `schema.sql` + `data.sql`
- Prod: MySQL 8.0 (activate with `mysql` Spring profile)
- Pre-seeded accounts: admin/admin123, user/user123, guest/guest123

## API Conventions

- Base URL: `/api`
- Unified response wrapper: `ApiResponse<T>` with fields `{success, code, message, data}`
- Frontend passes user ID via `X-User-Id` header (JWT userId extraction from token in progress)
- Public endpoints: `/api/auth/**`; all others require JWT `Authorization: Bearer <token>`

## Testing

- Tests use `@SpringBootTest` with `webEnvironment = RANDOM_PORT`
- Controller tests use `TestRestTemplate` or `MockMvc` with `@WithMockUser`
- Service tests inject mocks via `@MockBean`
- Mapper tests use `@MybatisTest` or `@DataJpaTest`
