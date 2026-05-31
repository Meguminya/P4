<div align="center">

# 🏃 Kinetic Archive — Sports Guidance & Charity Fitness Platform

> **"Every workout deserves professional guidance. Every act of charity deserves to be seen."**

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)
![Java](https://img.shields.io/badge/Java-21-orange)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D)
![Gradle](https://img.shields.io/badge/Gradle-8.x-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-000000)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![License](https://img.shields.io/badge/License-MIT-yellow)

**🏆 Sophomore Year Comprehensive Project (Java Web Full-Stack Development)**

[🇨🇳 中文](README.md) | [🇬🇧 English](README.en.md)

</div>

---

## 📋 Table of Contents

- [1. Project Overview](#1-project-overview)
- [2. ✨ Highlights & Bonus Items](#2--highlights--bonus-items)
- [3. 📋 Changelog](#3--changelog)
- [4. 📸 Feature Demo](#4--feature-demo)
- [5. 🏗️ Technical Architecture](#5%EF%B8%8F-technical-architecture)
- [6. 🚀 Quick Start](#6--quick-start)
- [7. 📖 Development Guide](#7--development-guide)
- [8. 🐳 Deployment](#8--deployment)
- [9. 🤝 Contributing](#9--contributing)
- [10. 📄 License](#10--license)
- [11. 📧 Contact](#11--contact)

---

## 1. Project Overview

### 1.1 Introduction

**Kinetic Archive** is a comprehensive fitness service platform. It provides paid professional sports guidance for **college/high school students**, while encouraging coaches to offer **free volunteer fitness guidance for the elderly**, building a healthy and supportive sports community.

### 1.2 Background & Use Cases

Current fitness market supply-demand mismatch:

| Group | Pain Point |
|------|------|
| 🧑‍🎓 **Students** | High PE exam pressure, private coaching costs ¥300-500/session |
| 👴 **Elderly** | Fitness needs but limited spending power, lack of age-friendly services |
| 🏋️ **Sports Majors** | Free time and skills, but no client acquisition channel |
| 👨‍🏫 **Professional Coaches** | High idle time, need stable client sources |

### 1.3 Core Value & Innovation

| Innovation | Description |
|--------|------|
| 🎯 **Charity Points System** | Coaches earn charity points for free elderly guidance, driving level progression |
| 🏅 **Coach Tier System** | Bronze → Silver → Gold → Diamond, higher tier = lower platform commission (20% → 10%) |
| 💰 **Affordable Student Coaches** | Sports majors offer affordable coaching (40%-60% of market rate) |
| 🎓 **PE Exam Sprint** | Targeted training for middle/high school PE exams, precise supply-demand matching |
| 🤝 **Triple Win** | Students get guidance, elderly get companionship, coaches get income + charity points |

### 1.4 Target Users

| User Group | Profile | Core Needs | Model |
|---------|---------|---------|:--------:|
| 🧑‍🎓 College Students | PE tests, daily fitness, workout buddies | Pre-exam training, ball sports | 💳 Paid |
| 👨‍👩‍👧 Middle/High Schoolers | PE exam pressure | Sports intensive training | 💳 Paid |
| 👴 Elderly | Retired, health & wellness needs | Tai Chi, Baduanjin, walking guidance | 🆓 **Free (Charity)** |
| 🏋️ Sports Majors | Sports college students | Skill monetization + experience | 🛠️ Service Provider |
| 👨‍🏫 Certified Coaches | Nationally certified | Expand client base, improve utilization | 🛠️ Service Provider |

---

## 2. ✨ Highlights & Bonus Items

> 🎯 This project meets the following **bonus criteria**!

### ✅ Bonus Items Overview

| Bonus Item | Points | Status | Details |
|-------|:---:|:----:|------|
| 🌐 **Bilingual README** | **+1** | ✅ Done | Chinese + English versions |
| 🎬 **Demo Video** | **+1** | ✅ Recorded | [👉 Watch Demo](https://v.douyin.com/XkjrSodP7aw/) |
| 🚀 **Online Deployment** | **+1** | ✅ Deployed | [👉 Live Demo](http://semkmfycc.asia/) |
| ⭐ **Gitee Trending** | **+1~2** | 🔄 Ongoing | Star ⭐ support welcome! |
| 🆕 **Extra Innovation** | **+1~2** | ✅ Implemented | See below |

### 🆕 Extra Innovation Details

| Innovation | Description |
|---------|------|
| 🛍️ **Points Mall** | Coaches redeem charity points for sports gear (10 items: water bottles, yoga mats, dumbbells etc.), forming a "do charity → earn points → redeem rewards" positive feedback loop |
| 📊 **Ability Radar Chart** | Five-dimensional ability visualization (endurance, flexibility, strength, coordination, charity) on profile page, pure Canvas drawing, no third-party chart library |
| 🧮 **Smart Tier Promotion** | Auto-calculate total points after order completion, auto-match tier by threshold (100/300/500 for Silver/Gold/Diamond) |
| 💸 **Smart Revenue Calculation** | Non-charity orders auto-deduct platform commission by coach tier (20%/15%/12%/10%), net income auto-credited |

---

## 3. 📋 Changelog

### v1.2.0 (2026-05) — Feature Complete

| Module | Feature | Status |
|------|------|:----:|
| ⭐ **Review System** | Post-order bidirectional rating with text comments | ✅ |
| 💰 **Points Center** | Charity points display, point history, auto tier promotion | ✅ |
| 🛍️ **Points Mall** | 10 sports items redemption, inventory management, exchange history | ✅ |
| 📊 **Ability Radar Chart** | Canvas-drawn 5D ability chart (endurance/flexibility/strength/coordination/charity) | ✅ |
| 💸 **Revenue Management** | Coach income details, auto commission calculation | ✅ |
| ⚙️ **Admin Dashboard** | User management, task review, system statistics | ✅ |
| 🐳 **Docker Deployment** | One-command `docker compose up -d` deploy to Alibaba Cloud ECS | ✅ |

### v1.0.0 (2025-06) — MVP

| Module | Feature | Status |
|------|------|:----:|
| 🔐 Authentication | Register/login, JWT stateless auth, BCrypt encryption | ✅ |
| 🛡️ RBAC | User-Role-Permission three-tier, `@PreAuthorize` method-level auth | ✅ |
| 📋 Task Management | Publish tasks/browse marketplace/category filter/sensitive word audit | ✅ |
| 🏋️ Coach Onboarding | Submit qualifications, PENDING/APPROVED/REJECTED status flow | ✅ |
| 📦 Order Management | Coach accepts order (optimistic locking) / complete order | ✅ |
| 🏅 Coach Tiers | Bronze/Silver/Gold/Diamond 4-tier system with varying commission | ✅ |
| 📖 API Docs | SpringDoc OpenAPI + Swagger UI | ✅ |
| 🗃️ Test Data | `DataInitializer` auto-imports test data on startup | ✅ |
| 🧪 Unit Tests | 221 tests covering Mapper/Service/Controller/Security | ✅ |

### Planned Features (v1.3.0+)

| Module | Feature |
|------|------|
| 🚀 Redis Cache | Hot task cache, coach leaderboard, token blacklist |
| 🗄️ MySQL Production | Production MySQL 8.0 configuration |
| 📱 Mobile Adaptation | WeChat Mini Program / Taro cross-platform |

---

## 4. 📸 Feature Demo

### 4.1 Screenshots

| | |
|:---:|:---:|
| 🏠 **Task Marketplace**<br>Category filter, task cards | 📝 **Publish Task**<br>Select type, fill details |
| ![Task Marketplace](https://gitee.com/meguminya/img-bed/raw/master/%E4%BB%BB%E5%8A%A1%E5%B9%BF%E5%9C%BA.png) | ![Publish Task](https://gitee.com/meguminya/img-bed/raw/master/%E5%8F%91%E5%B8%83%E4%BB%BB%E5%8A%A1.png) |
| 📋 **My Orders**<br>Order status tracking, complete orders | ⭐ **Reviews**<br>Order rating, text reviews |
| ![My Orders](https://gitee.com/meguminya/img-bed/raw/master/%E6%88%91%E7%9A%84%E8%AE%A2%E5%8D%95.png) | ![Reviews](https://gitee.com/meguminya/img-bed/raw/master/%E8%AF%84%E4%BB%B7%E8%AE%B0%E5%BD%95.png) |
| 💰 **Points Center**<br>Charity points, tier info, history | 🛍️ **Points Mall**<br>10 items, points redemption |
| ![Points Center](https://gitee.com/meguminya/img-bed/raw/master/%E7%A7%AF%E5%88%86%E4%B8%AD%E5%BF%83.png) | ![Points Mall](https://gitee.com/meguminya/img-bed/raw/master/%E7%A7%AF%E5%88%86%E5%95%86%E5%9F%8E.png) |
| 👤 **Profile (Coach Center + Radar)**<br>5D radar chart, coach stats | 🔑 **Login/Register**<br>JWT auth, form validation |
| ![Profile](https://gitee.com/meguminya/img-bed/raw/master/%E4%B8%AA%E4%BA%BA%E4%B8%AD%E5%BF%83(%E6%95%99%E7%BB%83%E4%B8%AD%E5%BF%83%2C%E9%9B%B7%E8%BE%BE%E5%9B%BE).png) | ![Login](https://via.placeholder.com/400x250?text=Login+Screenshot) |

### 4.2 Feature List

| Feature | Description | Status |
|------|------|:----:|
| 🔐 JWT Auth | Stateless token, 24h expiry, BCrypt | ✅ |
| 🛡️ RBAC | User→Role→Permission, `resource:action` format | ✅ |
| 🔍 Sensitive Word Filter | Auto-detect on task publish, trigger review | ✅ |
| 🔒 Optimistic Locking | `@Version` + Task status atomic update, anti-concurrency | ✅ |
| 🚫 UNIQUE Constraint | `orders.task_id` UNIQUE, prevent duplicate orders | ✅ |
| 📖 Swagger Docs | Online API debugging, grouped by Tag | ✅ |
| 🧭 Route Guard | Redirect to login if unauthenticated, `/admin` admin-only | ✅ |
| 🏅 Coach Tiers | 4-tier system, higher tier = lower commission | ✅ |
| ⭐ **Review System** | Bidirectional post-order rating with text comments | ✅ |
| 💰 **Points Center** | Charity points display, history, auto tier promotion | ✅ |
| 🛍️ **Points Mall** | 10 sports items, charity points redemption | ✅ |
| 📊 **Radar Chart** | Canvas-drawn 5D ability chart | ✅ |
| 💸 **Revenue Mgmt** | Coach income details, auto commission | ✅ |
| ⚙️ **Admin Dashboard** | User management, task review, statistics | ✅ |
| 🐳 **Docker Deploy** | One-command deploy to Alibaba Cloud ECS | ✅ |

---

## 5. 🏗️ Technical Architecture

### 5.1 System Architecture Diagram

```mermaid
graph TB
    subgraph Client["🌐 Browser Client"]
        Vue["Vue 3 Frontend App"]
        Vue --- Nginx["Nginx Static + Reverse Proxy"]
    end

    subgraph Containers["🐳 Docker Compose Orchestration"]
        direction LR
        FrontendContainer["frontend :80<br/>Nginx Alpine"]
        BackendContainer["backend :8080<br/>Spring Boot JRE 21"]
        FrontendContainer -->|proxy /api| BackendContainer
    end

    subgraph Server["🖥️ Spring Boot Backend"]
        Controller["🎮 Controller Layer<br/>auth / tasks / coaches / order / mall / points / reviews / admin"]
        Service["⚙️ Service Layer<br/>Business Logic + Transactions"]
        DAO["🗄️ Data Access Layer<br/>JPA + MyBatis"]
        Security["🔐 Infrastructure<br/>Spring Security / JWT / Swagger / Sensitive Word Filter"]

        Controller --> Service
        Service --> DAO
    end

    subgraph Storage["💾 Data Storage"]
        H2["H2 File Database<br/>/app/data/rbacdb"]
        MySQL["MySQL 8.0<br/>(Production)"]
    end

    subgraph Deploy["☁️ Alibaba Cloud ECS"]
        Docker["Docker + Docker Compose"]
        NginxProxy["Nginx Reverse Proxy :80"]
    end

    Vue --> Nginx
    Nginx --> BackendContainer
    DAO --> H2
    DAO -.-> MySQL
    Docker --> FrontendContainer
    Docker --> BackendContainer
```

### 5.2 Tech Stack

| Layer | Technology | Version | Notes |
|------|------|:----:|------|
| 🖥️ **Backend Framework** | Spring Boot | 4.0.3 | Auto-config, starter dependencies |
| 🛠️ **Build Tool** | Gradle | 8.x | Dependency management, incremental compilation |
| ☕ **Language** | Java | 21 | LTS |
| 📦 **ORM** | JPA + MyBatis | 4.0.0 | Dual engine: JPA for relations, MyBatis for queries |
| 🗃️ **Database** | H2 / MySQL | — | Dev: H2, Prod: MySQL 8.0 |
| ⚡ **Cache** | Redis | 7.x | Planned |
| 🔐 **Security** | Spring Security + JWT | jjwt 0.12.5 | Stateless auth + RBAC |
| 📖 **API Docs** | SpringDoc OpenAPI | 3.0.0 | Swagger UI |
| 🧰 **Utilities** | Lombok + Hutool | 5.8.32 | Reduce boilerplate |
| 🎨 **Frontend Framework** | Vue 3 | Composition API | Reactive data binding |
| 🧭 **Frontend Router** | Vue Router | 4.x | SPA routing + guards |
| 🌐 **HTTP Client** | Axios | — | Interceptors + JWT injection |
| 🧪 **Testing** | JUnit 5 + Spring Security Test | — | Unit + Integration tests |
| 🐳 **Containerization** | Docker + Docker Compose | — | One-click deploy to Alibaba Cloud ECS |

### 5.3 Project Directory Structure

```
demo/
├── 📁 backend/                              # Spring Boot Backend
│   └── src/main/java/cn/edu/swu/je/
│       ├── 📁 api/                          # Business Modules (by feature)
│       │   ├── auth/                     # 🔐 Auth: register, login, JWT
│       │   ├── users/                    # 👤 User Management
│       │   ├── roles/                    # 🛡️ RBAC Role Management
│       │   ├── permissions/              # 🔑 RBAC Permission Management
│       │   ├── tasks/                    # 📋 Task CRUD, Marketplace
│       │   ├── coaches/                  # 🏋️ Coach Onboarding, Certification
│       │   ├── order/                    # 📦 Order Management (accept/complete)
│       │   ├── reviews/                  # ⭐ Review Management
│       │   ├── points/                   # 💰 Points Management
│       │   ├── mall/                     # 🛍️ Points Mall
│       │   ├── coach/                    # 💸 Coach Revenue
│       │   └── admin/                    # ⚙️ Admin Dashboard
│       ├── common/                       # 📦 ApiResponse, Exception Handler, Sensitive Words, DataInitializer
│       ├── config/                       # ⚙️ Security, JWT, Swagger, CORS
│       ├── enums/                        # 📌 Enum Definitions
│       ├── mapper/                       # 🔍 MyBatis Mapper Interfaces
│       ├── model/                        # 🏗️ JPA Entity Classes
│       └── security/                     # 🔐 JWT Filter, TokenProvider, UserDetailsService
│
├── 📁 frontend/                             # Vue 3 Frontend
│   └── src/
│       ├── api/index.js                 # 🌐 Axios Wrapper + JWT Interceptor
│       ├── router/index.js              # 🧭 Vue Router + Navigation Guards
│       ├── components/                  # 🧩 Shared Components
│       │   ├── AppLayout.vue           # 📐 Page Layout Component
│       │   ├── AppSidebar.vue          # 📂 Sidebar Component
│       │   └── AbilityRadar.vue        # 📊 Ability Radar Chart Component
│       └── views/                        # 📄 Page Components
│           ├── LoginView.vue           # 🔑 Login
│           ├── RegisterView.vue        # 📝 Register
│           ├── TaskMarketplace.vue     # 🏠 Task Marketplace (Home)
│           ├── TaskCreate.vue          # 📋 Publish Task
│           ├── TaskDetail.vue          # 📄 Task Details
│           ├── CoachRegister.vue       # 🏋️ Coach Onboarding
│           ├── CoachOrders.vue         # 📦 My Accepted Orders
│           ├── UserOrders.vue          # 📋 My Orders
│           ├── ReviewPage.vue          # ⭐ Review Records
│           ├── PointsPage.vue          # 💰 Points Center
│           ├── MallPage.vue            # 🛍️ Points Mall
│           ├── CoachRevenue.vue        # 💸 Revenue Management
│           ├── AdminPage.vue           # ⚙️ Admin Dashboard
│           └── ProfilePage.vue         # 👤 Profile (with Radar Chart)
│
├── 📁 ProjectDescription/                   # Project Docs
│   ├── background.md                     # Final Exam Requirements
│   ├── MVP-Implementation-Plan.md         # MVP Implementation Plan
│   └── 📁 Detailed Task Allocation/
│
├── 📄 docker-compose.yml                    # Docker Compose Config
├── 📄 README.md                             # Main README (Chinese)
├── 📄 README.en.md                          # Main README (English)
└── 📄 .gitignore
```

---

## 6. 🚀 Quick Start

### 6.1 Requirements

| Environment | Version |
|------|---------|
| ☕ JDK | 21+ |
| 🟢 Node.js | 18+ |
| 📦 npm | 9+ |
| 🛠️ Gradle | 8.x (use project wrapper) |
| 🗃️ MySQL | 8.0+ (production) |

### 6.2 Clone

```bash
git clone <your-gitee-repo-url>
cd demo
```

### 6.3 Backend Setup & Run

**Option 1: H2 File Database (default for dev, no extra config)**

```bash
cd backend
./gradlew bootRun
```

**Option 2: MySQL Database**

1. Create database:

```sql
CREATE DATABASE rbac DEFAULT CHARACTER SET utf8mb4;
```

2. Edit `backend/src/main/resources/application.yml`:

```yaml
spring:
  config:
    activate:
      on-profile: mysql
  datasource:
    url: jdbc:mysql://localhost:3306/rbac?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: your-password
```

3. Run (MySQL mode):

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

### 6.4 Frontend Setup & Run

```bash
cd frontend
npm install
npm run serve
```

### 6.5 Access URLs

| Service | URL | Description |
|------|-----|------|
| 🌐 Frontend | http://localhost:8081 | Vue 3 SPA |
| 🔗 Backend API | http://localhost:8080/api | RESTful API |
| 📖 Swagger UI | http://localhost:8080/swagger-ui.html | API Online Debug |
| 🗃️ H2 Console | http://localhost:8080/h2-console | H2 DB Management (H2 mode only) |

### 6.6 Default Test Accounts

| Username | Password | Role | Description |
|--------|:----:|:----:|------|
| `admin` | `admin123` | 👑 ROLE_ADMIN | Administrator, all permissions |
| `user` | `user123` | 👤 ROLE_USER | Regular user |
| `guest` | `guest123` | 👻 ROLE_GUEST | Guest, read-only |
| `disabled` | `user123` | 🚫 ROLE_USER | Disabled account (for testing) |

### 6.7 Test Data

`DataInitializer` auto-imports the following test data on startup:

**Coach Tiers (4 entries)**:

| Tier | Points Threshold | Commission | Benefits |
|:----:|:--------:|:--------:|:----:|
| 🥉 **Bronze** | 0 | 20% | Base tier |
| 🥈 **Silver** | 100 | 15% | Commission reduced to 15% |
| 🥇 **Gold** | 300 | 12% | Priority exposure |
| 💎 **Diamond** | 500 | 10% | Homepage featured |

**Coach Profiles (2 entries)**:

| User | Bio | Expertise | Certificate | Initial Points |
|:----:|:----:|:----:|:----:|:--------:|
| `user` | Campus fitness coach | RUNNING, YOGA | NASM-CPT | 120 |
| `guest` | Community charity volunteer | TAIJI, CHARITY | Charity Service Cert | 60 |

**Test Tasks (5 entries)**:

| Task | Type | Budget |
|:----:|:----:|:----:|
| 🏃 Xuhui Riverside Running Guide - Improve Half Marathon Pace | Paid | ¥280.00 |
| 💗 Community "Warm Hearts" - Accompany Elderly Walks | Charity | 🆓 Free |
| 🏸 Jing'an Sports Center - Badminton Practice | Paid | ¥150.00 |
| 🏋️ Weekend Olympic Park Core Training Camp | Paid | ¥200.00 |
| 💃 Community Square Dance Charity Teaching | Charity | 🆓 Free |

**Mall Items (4 items)**:

| Item | Points | Stock |
|:----:|:----:|:----:|
| 🥤 Sports Water Bottle | 60 | 20 |
| 🏋️ Resistance Band | 80 | 15 |
| 🧘 Yoga Mat | 150 | 10 |
| 🧻 Sports Towel | 40 | 30 |

**RBAC Data**: 13 permissions, 3 roles (ROLE_ADMIN/ROLE_USER/ROLE_GUEST), 4 users, complete role-permission and user-role associations.

---

## 7. 📖 Development Guide

### 7.1 Local Dev Environment

```bash
# Terminal 1: Start backend (hot reload)
cd backend && ./gradlew bootRun

# Terminal 2: Start frontend (hot reload)
cd frontend && npm run serve
```

Backend uses H2 file database (`./data/rbacdb`) by default, data persists in local files.

### 7.2 API Documentation

Swagger UI: http://localhost:8080/swagger-ui.html

**Registered API Groups**:

| Tag | Description | Endpoint Prefix |
|:---:|:----:|:--------:|
| 🔐 Auth | Register, Login | `/api/auth/` |
| 👤 Users | User CRUD | `/api/users` |
| 🛡️ Roles | Role query, permission view | `/api/roles` |
| 🔑 Permissions | Permission query | `/api/permissions` |
| 📋 Tasks | Task CRUD, marketplace | `/api/tasks` |
| 🏋️ Coaches | Coach onboarding, profile | `/api/coaches` |
| 📦 Orders | Accept, complete, query | `/api/order` |
| ⭐ Reviews | Create review, order reviews | `/api/reviews` |
| 💰 Points | Points query, point history | `/api/points` |
| 🛍️ Mall | Item list, exchange, records | `/api/mall` |
| 💸 Revenue | Coach revenue summary, details | `/api/coach/revenue` |
| ⚙️ Admin | User mgmt, task review, stats | `/api/admin` |

**API Response Format**:

```json
{
  "success": true,
  "code": 200,
  "message": "Operation successful",
  "data": { }
}
```

### 7.3 Database Design

#### ER Diagram (Core Table Relationships)

```mermaid
erDiagram
    users ||--o{ user_role : has
    roles ||--o{ user_role : contains
    roles ||--o{ role_permission : has
    permissions ||--o{ role_permission : assigned-to
    users ||--o{ tasks : publishes
    tasks ||--|| orders : generates
    users ||--|| coach_profiles : "is-a"
    coach_profiles ||--o{ orders : "takes"
    coach_levels ||--o{ coach_profiles : ranks
    users ||--o{ reviews : writes
    orders ||--o{ reviews : "has"
    users ||--o{ points_records : "earns"
    users ||--o{ exchange_records : "exchanges"
    mall_items ||--o{ exchange_records : "exchanged-as"
    users ||--o{ revenue_records : "receives"

    users {
        bigint id PK
        varchar username UK
        varchar password
        varchar email
        int points
        boolean enabled
    }
    roles {
        bigint id PK
        varchar name UK
        varchar description
    }
    permissions {
        bigint id PK
        varchar name UK
        varchar resource
        varchar action
    }
    tasks {
        bigint id PK
        bigint publisher_id FK
        varchar title
        varchar type
        decimal budget
        varchar status
        int version
    }
    orders {
        bigint id PK
        bigint task_id FK "UNIQUE"
        bigint coach_id FK
        varchar status
        decimal amount
    }
    reviews {
        bigint id PK
        bigint order_id FK
        bigint reviewer_id FK
        int rating
        varchar comment
    }
    points_records {
        bigint id PK
        bigint user_id FK
        int points
        varchar reason
        varchar type
    }
    mall_items {
        bigint id PK
        varchar name
        int points
        int stock
        boolean enabled
    }
    exchange_records {
        bigint id PK
        bigint user_id FK
        bigint item_id FK
        varchar item_name
        int points
        varchar status
    }
    revenue_records {
        bigint id PK
        bigint user_id FK
        bigint order_id FK
        decimal amount
        decimal commission
        decimal net_amount
    }
    coach_profiles {
        bigint id PK
        bigint user_id FK "UNIQUE"
        bigint level_id FK
        varchar expertise
        int total_points
    }
    coach_levels {
        bigint id PK
        varchar name UK
        int points_threshold
        decimal commission_rate
    }
```

#### Core Business Tables

| Table | Description | Key Fields |
|:----:|:----:|:--------:|
| `users` | User table | username, password(BCrypt), email, points, enabled |
| `roles` | Role table | name, description |
| `permissions` | Permission table | name, resource, action |
| `tasks` | Task table | publisher_id, title, type, budget, status, version |
| `orders` | Order table | task_id(UNIQUE), coach_id, status, amount |
| `reviews` | Review table | order_id, reviewer_id, rating, comment |
| `points_records` | Points record table | user_id, points, reason, type |
| `mall_items` | Mall item table | name, points, stock, enabled |
| `exchange_records` | Exchange record table | user_id, item_id, item_name, points, status |
| `revenue_records` | Revenue record table | user_id, order_id, amount, commission, net_amount |
| `coach_profiles` | Coach profile | user_id(UNIQUE), level_id, bio, expertise, status, total_points |
| `coach_levels` | Coach tier | name, points_threshold, commission_rate, benefits |

#### Concurrency Control

Three-layer protection against duplicate orders:
1. 🔒 **UNIQUE Constraint**: `orders.task_id` unique constraint at database level
2. 🔐 **Optimistic Locking**: `Task.version` field with `@Version` annotation, CAS update
3. 📦 **Atomic Operations**: `@Transactional` ensures transaction atomicity

### 7.4 Frontend Components

| Component | File | Description |
|:----:|:----:|:----:|
| 🔑 Login | `LoginView.vue` | Username/password login, stores token |
| 📝 Register | `RegisterView.vue` | New user registration, form validation |
| 🏠 Task Marketplace | `TaskMarketplace.vue` | Homepage, category-filtered task list |
| 📋 Publish Task | `TaskCreate.vue` | Fill and submit task info |
| 📄 Task Details | `TaskDetail.vue` | View task details, coach can accept |
| 📋 My Orders | `UserOrders.vue` | View published orders, complete, review |
| 🏋️ Coach Onboarding | `CoachRegister.vue` | Submit coach qualification |
| 📦 My Accepted Orders | `CoachOrders.vue` | Coach views accepted orders |
| ⭐ Reviews | `ReviewPage.vue` | Order rating, text reviews |
| 💰 Points Center | `PointsPage.vue` | Charity points, tier info, history |
| 🛍️ Points Mall | `MallPage.vue` | Redeem charity points for gear |
| 💸 Revenue | `CoachRevenue.vue` | Coach income summary, details |
| ⚙️ Admin Dashboard | `AdminPage.vue` | User management, task review, stats |
| 👤 Profile | `ProfilePage.vue` | Profile management, radar chart, coach data |
| 📊 Radar Chart | `AbilityRadar.vue` | Canvas-drawn 5D ability chart |

**Frontend Routes**:

| Path | Component | Access |
|:----:|:----:|:----:|
| `/` | TaskMarketplace | 🔐 Auth Required |
| `/login` | LoginView | 🌍 Public |
| `/register` | RegisterView | 🌍 Public |
| `/tasks/new` | TaskCreate | 🔐 Auth Required |
| `/tasks/:id` | TaskDetail | 🔐 Auth Required |
| `/orders` | UserOrders | 🔐 Auth Required |
| `/coach/apply` | CoachRegister | 🔐 Auth Required |
| `/coach/orders` | CoachOrders | 🔐 Auth Required |
| `/reviews` | ReviewPage | 🔐 Auth Required |
| `/profile` | ProfilePage | 🔐 Auth Required |
| `/points` | PointsPage | 🔐 Auth Required |
| `/mall` | MallPage | 🔐 Auth Required |
| `/coach/revenue` | CoachRevenue | 🔐 Auth Required |
| `/admin` | AdminPage | 👑 Admin Only |

### 7.5 Unit Tests

**Test Coverage**:

| Test Type | Description | Sample Test Classes |
|:-------:|:----:|:----------:|
| 🔍 Mapper Tests | MyBatis data access layer | `UserMapperDynamicTest`(13), `UserRoleMapperTest`(9), `RoleMapperTest`(8), `PermissionMapperTest`(7), `OrderMapperTest`(4), `TaskMapperTest`(3), `CoachMapperTest`(2) |
| ⚙️ Service Tests | Business logic (transaction rollback) | `UserServiceTest`(22), `RoleServiceTest`(13), `PermissionServiceTest`(10), `OrderServiceTest`(6), `PointsServiceTest`(6), `TaskServiceTest`(5), `CoachServiceTest`(3) |
| 🎮 Controller Tests | REST API integration | `UserControllerTest`(21), `RoleControllerTest`(13), `AuthControllerTest`(12), `UserControllerAuthTest`(8), `PermissionControllerTest`(6) |
| 🔐 Security Tests | Security components | `JwtTokenProviderTest`(8), `JwtAuthenticationFilterTest`(6), `CustomUserDetailsServiceTest`(5) |
| 🆕 New Feature Tests | Reviews/Points/Mall/Revenue/Admin | `ReviewControllerTest`(5), `MallServiceTest`(3), `CoachControllerTest`(2), `RevenueServiceTest`(1), `AdminServiceTest`(1) |

**Test Coverage** (221 tests, 32 test classes, all passing ✅):

```bash
cd backend
./gradlew test                         # Run all tests
./gradlew test --tests "cn.edu.swu.je.service.OrderServiceTest"   # Single test class
```

---

## 8. 🐳 Deployment

### 8.1 Docker One-Click Deploy (Recommended)

```bash
cd /opt/projects/demo
docker compose up -d --build
```

| Service | Container | Port | Description |
|:----:|:------:|:----:|:----:|
| 🌐 Frontend | `demo-frontend` | 80 | Nginx static + reverse proxy |
| 🖥️ Backend | `demo-backend` | 8080(internal) | Spring Boot JRE 21 |

### 8.2 Manual Backend Deploy

**Package**:

```bash
cd backend
./gradlew bootJar
# Output: build/libs/backend-0.0.1-SNAPSHOT.jar
```

**Run** (production with MySQL):

```bash
java -jar backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql
```

### 8.3 Manual Frontend Deploy

**Build**:

```bash
cd frontend
npm run build
# Output: dist/
```

**Nginx Config Reference**:

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 8.4 Important Notes

1. 🔑 Change JWT secret (`jwt.secret`) in `application.yml` for production
2. 🗃️ Create MySQL database beforehand with `utf8mb4` charset
3. 🔒 Disable H2 Console and DevTools in production
4. 🔐 Use environment variables for sensitive config (DB password, JWT secret)

---

## 9. 🤝 Contributing

### 9.1 Acknowledgments

Thanks to the following tools and platforms for supporting this project:

| Category | Name | Purpose |
|:----:|:----:|:----:|
| 🤖 **AI Assistant** | Claude 4.7 | Code review, architecture design suggestions |
| 🤖 **AI Assistant** | DeepSeek V4-Flash / Pro | Code generation, debugging, bug fixes |
| 🤖 **AI Assistant** | Doubao | Feature design, documentation |
| 📚 **Learning Resources** | CSDN | Technical blogs, troubleshooting |
| 📚 **Learning Resources** | Bilibili | Deployment tutorials, framework learning |
| ☁️ **Cloud Services** | Alibaba Cloud ECS | Server deployment, online hosting |

### 9.2 Code Standards

- 📐 Backend follows [Alibaba Java Coding Guidelines](https://alibaba.github.io/p3c/)
- 🎨 Frontend uses ESLint for code checking
- 🌐 API follows RESTful design conventions
- 🧪 TDD approach: write test → verify failure → implement → verify pass → commit

### 9.3 Git Workflow

```bash
# Main branch protected, develop on feature branches
git checkout -b feature/xxx

# Commit granularity: one commit per feature point
git commit -m "feat: add review system"

# Commit message conventions
# feat: new feature
# fix: bug fix
# refactor: refactoring
# docs: documentation
# test: testing
```

### 9.4 Pull Request Process

1. 🍴 Fork this repository
2. 🌿 Create feature branch: `git checkout -b feature/amazing-feature`
3. ✏️ Write code and pass tests: `./gradlew test`
4. 💾 Commit: `git commit -m 'feat: add amazing feature'`
5. 📤 Push: `git push origin feature/amazing-feature`
6. 🔀 Create Pull Request

---

## 10. 📄 License

This project is licensed under the [MIT License](https://opensource.org/licenses/MIT).  
Copyright © 2025 Kinetic Archive Development Team

---

## 11. 📧 Contact

| Contact | Info |
|:-------:|:----:|
| 📂 Repository | [Gitee Repo](https://gitee.com/meguminya/p4) |
| 🐛 Bug Reports | Submit via [Gitee Issues](https://gitee.com/meguminya/p4/issues) |
| 👥 Authors | Kinetic Archive Development Team |
| 📧 Email | 1812093410@qq.com |

---

<div align="center">

## 🌟 If this project helps you, please Star ⭐ to support!

</div>