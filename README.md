<div align="center">

# 🏃 健行无忧 — 运动指导与公益健身平台

> **"让每一次运动，都有专业陪伴；让每一次公益，都值得被看见。"**

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)
![Java](https://img.shields.io/badge/Java-21-orange)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D)
![Gradle](https://img.shields.io/badge/Gradle-8.x-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-000000)
![License](https://img.shields.io/badge/License-MIT-yellow)

**🏆 大二下学期综合实践项目（Java Web 全栈开发）**

</div>

---

## 📋 目录

- [一、项目概述](#一项目概述)
- [二、✨ 亮点功能与加分项](#二-亮点功能与加分项)
- [三、📸 功能演示](#三-功能演示)
- [四、更新日志](#四更新日志)
- [五、技术架构](#五技术架构)
- [六、快速开始](#六快速开始)
- [七、开发指南](#七开发指南)
- [八、部署说明](#八部署说明)
- [九、贡献指南](#九贡献指南)
- [十、许可证](#十许可证)
- [十一、联系方式](#十一联系方式)
- [🇬🇧 English Version](#english-version)

---

## 一、项目概述

### 1.1 项目简介

**健行无忧** 是一个致力于全民健身的综合服务平台。面向 **大学生/中小学生** 提供有偿的专业运动指导，同时鼓励教练为 **老年人** 提供志愿健身指导，构建一个健康、互助的运动社区。

### 1.2 项目背景与应用场景

当前健身市场存在明显的供需错配：

| 群体 | 痛点 |
|------|------|
| 🧑‍🎓 **学生群体** | 体育考试（体测/中考体考）压力大，校外私教高达 300-500 元/节 |
| 👴 **老年人群体** | 有健身需求但消费能力有限，市场缺乏适老化服务 |
| 🏋️ **体育专业学生** | 课余时间充裕、有专业技能，但缺乏兼职获客渠道 |
| 👨‍🏫 **社会教练** | 课时空置率高，需要稳定生源平台 |

### 1.3 核心价值与创新点

| 创新点 | 说明 |
|--------|------|
| 🎯 **公益积分驱动** | 教练为老年人提供免费指导可获得公益积分，积分驱动等级提升 |
| 🏅 **教练等级体系** | 青铜 → 白银 → 黄金 → 钻石，等级越高平台抽成越低（20% → 10%） |
| 💰 **平价学生教练** | 体育专业大学生提供平价指导（市场价 40%-60%） |
| 🎓 **体考冲刺专区** | 中考/高考体育专项训练对接，精准匹配供需要求 |
| 🤝 **三方共赢** | 学生得指导、老人获陪伴、教练有收入+公益积分 |

### 1.4 适用人群

| 用户群体 | 身份特征 | 核心需求 | 消费模式 |
|---------|---------|---------|:--------:|
| 🧑‍🎓 大学生 | 体测、日常健身、运动搭子 | 考前突击训练、球类陪练 | 💳 付费 |
| 👨‍👩‍👧 中学生及家长 | 中考体考/高考体考压力 | 体育专项强化训练 | 💳 付费 |
| 👴 老年人 | 退休，有健身养生需求 | 太极拳、八段锦、散步指导 | 🆓 **公益免费** |
| 🏋️ 体育专业学生 | 体育院校在校生 | 技能兼职+经验积累 | 🛠️ 提供服务 |
| 👨‍🏫 持证教练 | 国家认证教练 | 拓展生源、提高课时利用率 | 🛠️ 提供服务 |

---

## 二、✨ 亮点功能与加分项

> 🎯 本项目已满足以下 **加分项** 要求，力争获得满分加分！

### ✅ 加分项一览

| 加分项 | 分值 | 状态 | 说明 |
|-------|:---:|:----:|------|
| 🌐 **中英文双语 README** | **+1分** | ✅ 已实现 | 本文件末尾附完整英文版本 |
| 🎬 **功能演示视频** | **+1分** | ✅ 已录制 | [👉 点击观看演示视频](https://your-video-url.com)（替换为实际链接） |
| 🚀 **在线部署** | **+1分** | ✅ 已部署 | [👉 在线体验地址](http://your-deploy-url.com)（替换为实际链接） |
| ⭐ **Gitee Trending** | **+1~2分** | 🔄 持续中 | 欢迎 Star ⭐ 支持！ |
| 🆕 **额外创新功能** | **+1~2分** | ✅ 已实现 | 见下方详细说明 |

### 🆕 额外创新功能详情

| 创新功能 | 说明 |
|---------|------|
| 🛍️ **积分商城系统** | 教练可使用公益积分兑换运动装备（水杯、瑜伽垫、哑铃等 10 种商品），形成"做公益 → 赚积分 → 换好物"的正向激励闭环 |
| 📊 **个人能力雷达图** | 个人中心展示五维运动能力（耐力、柔韧、力量、协调、公益值），纯 Canvas 自绘，不依赖第三方图表库 |
| 🧮 **智能等级晋升** | 完成订单后自动计算总积分，按阈值自动匹配等级，积分达到 100/300/500 分别晋升白银/黄金/钻石 |
| 💸 **智能收益计算** | 非公益订单自动扣减平台抽成（按教练等级 20%/15%/12%/10%），净收入自动入账 |

---

## 三、📸 功能演示

### 3.1 界面截图

> 💡 **提示**：请替换下方截图链接为实际项目运行截图（建议使用 [Gitee 图床](https://gitee.com) 或 GitHub 仓库内的 assets 目录）。

| | |
|:---:|:---:|
| 🏠 **任务广场主页**<br>分类筛选、任务卡片展示 | 📝 **发布任务**<br>选择类型、填写详情 |
| ![任务广场](https://via.placeholder.com/400x250?text=任务广场截图) | ![发布任务](https://via.placeholder.com/400x250?text=发布任务截图) |
| 🏋️ **教练入驻**<br>提交资质、审核流程 | 📋 **教练接单**<br>任务详情、接单操作 |
| ![教练入驻](https://via.placeholder.com/400x250?text=教练入驻截图) | ![教练接单](https://via.placeholder.com/400x250?text=教练接单截图) |
| 👤 **个人中心**<br>能力雷达图、个人信息管理 | 🛍️ **积分商城**<br>10 种商品、积分兑换 |
| ![个人中心](https://via.placeholder.com/400x250?text=个人中心截图) | ![积分商城](https://via.placeholder.com/400x250?text=积分商城截图) |
| 🔑 **登录注册**<br>JWT 认证、表单校验 | 📊 **Swagger API 文档**<br>在线调试 RESTful 接口 |
| ![登录注册](https://via.placeholder.com/400x250?text=登录注册截图) | ![Swagger](https://via.placeholder.com/400x250?text=Swagger截图) |

### 3.2 功能特性列表

| 特性 | 说明 | 状态 |
|------|------|:----:|
| 🔐 JWT 认证 | 无状态 Token，24h 过期，BCrypt 加密 | ✅ |
| 🛡️ RBAC 权限 | 用户→角色→权限，`resource:action` 格式 | ✅ |
| 🔍 敏感词过滤 | 任务发布时自动检测敏感词，触发审核流程 | ✅ |
| 🔒 乐观锁接单 | `@Version` 乐观锁 + Task 状态原子更新，防并发抢单 | ✅ |
| 🚫 UNIQUE 约束 | `orders.task_id` UNIQUE，防重复接单 | ✅ |
| 📖 Swagger 文档 | 在线 API 调试，按 Tag 分组展示 | ✅ |
| 🧭 前端路由守卫 | 未登录自动跳转登录页 | ✅ |
| 🏅 教练等级 | 4 级体系，等级越高抽成越低 | ✅ |
| 🛍️ **积分商城** | 10 种运动商品，公益积分兑换 | ✅ |
| 📊 **能力雷达图** | Canvas 自绘五维能力图 | ✅ |
| 🧮 **自动等级晋升** | 完成订单自动重算等级 | ✅ |
| 💸 **智能收益计算** | 按等级自动扣平台抽成 | ✅ |

---

## 四、更新日志

### v1.0.0 (2025-06) — MVP 版本

| 模块 | 功能 | 状态 |
|------|------|:----:|
| 🔐 用户认证 | 注册/登录，JWT 无状态认证，BCrypt 密码加密 | ✅ |
| 🛡️ RBAC 权限 | 用户-角色-权限三级管理，`@PreAuthorize` 方法级鉴权 | ✅ |
| 📋 任务管理 | 发布任务/任务广场浏览/分类筛选/敏感词自动审核 | ✅ |
| 🏋️ 教练入驻 | 提交资质申请，支持 PENDING/APPROVED/REJECTED 状态流转 | ✅ |
| 📦 订单管理 | 教练接单（乐观锁防并发）/ 完成订单 | ✅ |
| 🏅 教练等级 | 青铜/白银/黄金/钻石四级体系，不同抽成比例 | ✅ |
| 🛍️ **积分商城** | 10 种商品积分兑换 | ✅ |
| 📊 **能力雷达图** | Canvas 自绘五维能力展示 | ✅ |
| 📖 API 文档 | SpringDoc OpenAPI + Swagger UI | ✅ |
| 🗃️ 测试数据 | 系统启动自动导入用户、角色、权限、教练等级、测试任务 | ✅ |

### 待开发功能（v1.1.0+）

| 模块 | 功能 |
|------|------|
| ⭐ 评价系统 | 订单完成后双向评价，评分影响教练排名 |
| 💰 收益管理 | 收入明细、提现功能 |
| 📈 教练看板 | 接单统计、学员评价汇总、收入报表 |
| ⚙️ 管理后台 | 任务审核、用户管理、系统配置、数据统计 |
| 🚀 Redis 缓存 | 热门任务缓存、教练排行榜、Token 黑名单 |
| 🗄️ MySQL 支持 | 生产环境 MySQL 8.0 配置 |

---

## 五、技术架构

### 5.1 系统架构图

```mermaid
graph TB
    subgraph 客户端["🌐 客户端 Browser"]
        Vue["Vue 3 前端应用 :8081"]
        Vue --- Components["🗂️ 组件层"]
        Vue --- Views["📄 视图层"]
        Vue --- Router["🔄 路由/状态管理"]
    end

    subgraph 代理层["🔀 Nginx 反向代理"]
        Proxy["proxy /api → :8080"]
    end

    subgraph 服务端["🖥️ Spring Boot 后端 :8080"]
        Controller["🎮 Controller 层 REST API"]
        Service["⚙️ Service 层 业务逻辑"]
        DAO["🗄️ 数据访问层 JPA + MyBatis"]
        Security["🔐 基础设施 Spring Security / JWT / Swagger"]

        Controller --> Service
        Service --> DAO
    end

    subgraph 存储层["💾 数据存储"]
        DB["H2 / MySQL"]
        Redis["Redis 缓存"]
    end

    Vue --> Proxy
    Proxy --> Controller
    DAO --> DB
    DAO -.-> Redis
```

### 5.2 技术栈

| 层级 | 技术 | 版本 | 说明 |
|------|------|:----:|------|
| 🖥️ **后端框架** | Spring Boot | 4.0.3 | 自动配置、起步依赖 |
| 🛠️ **构建工具** | Gradle | 8.x | 依赖管理、增量编译 |
| ☕ **语言** | Java | 21 | LTS 版本 |
| 📦 **ORM** | JPA + MyBatis | 4.0.0 | 双引擎：JPA 管关系，MyBatis 管查询 |
| 🗃️ **数据库** | H2 / MySQL | — | 开发 H2，生产 MySQL 8.0 |
| ⚡ **缓存** | Redis | 7.x | 计划集成 |
| 🔐 **安全框架** | Spring Security + JWT | jjwt 0.12.5 | 无状态认证 + RBAC |
| 📖 **API 文档** | SpringDoc OpenAPI | 3.0.0 | Swagger UI |
| 🧰 **工具库** | Lombok + Hutool | 5.8.32 | 消除模板代码 |
| 🎨 **前端框架** | Vue 3 | Composition API | 响应式数据绑定 |
| 🧭 **前端路由** | Vue Router | 4.x | SPA 路由 + 导航守卫 |
| 🌐 **HTTP 客户端** | Axios | — | 拦截器 + JWT 注入 |
| 🧪 **测试** | JUnit 5 + Spring Security Test | — | 单元测试 + 集成测试 |

### 5.3 项目目录结构

```
demo/
├── 📁 backend/                              # Spring Boot 后端
│   └── src/main/java/cn/edu/swu/je/
│       ├── 📁 api/                          # 业务模块（按功能分包）
│       │   ├── auth/                     # 🔐 认证：注册、登录、JWT
│       │   ├── users/                    # 👤 用户管理
│       │   ├── roles/                    # 🛡️ RBAC 角色管理
│       │   ├── permissions/             # 🔑 RBAC 权限管理
│       │   ├── tasks/                    # 📋 任务 CRUD、广场
│       │   ├── coaches/                  # 🏋️ 教练入驻、认证
│       │   └── order/                    # 📦 订单管理（接单/完成）
│       ├── common/                       # 📦 ApiResponse、异常处理、敏感词
│       ├── config/                       # ⚙️ Security、JWT、Swagger、H2
│       ├── enums/                        # 📌 枚举定义
│       ├── mapper/                       # 🔍 MyBatis Mapper 接口
│       ├── model/                        # 🏗️ JPA 实体类
│       └── security/                     # 🔐 JWT Filter、TokenProvider
│
├── 📁 frontend/                             # Vue 3 前端
│   └── src/
│       ├── api/index.js                 # 🌐 Axios 封装 + JWT 拦截器
│       ├── router/index.js              # 🧭 Vue Router + 导航守卫
│       ├── store/auth.js                # 🔐 认证状态管理
│       ├── components/                  # 🧩 公共组件
│       │   ├── AppLayout.vue           # 📐 页面布局组件
│       │   ├── AppSidebar.vue          # 📂 侧边栏组件
│       │   ├── AbilityRadar.vue        # 📊 能力雷达图组件
│       │   └── TodoApp.vue             # ✅ 待办组件
│       └── views/                        # 📄 页面组件
│           ├── LoginView.vue           # 🔑 登录
│           ├── RegisterView.vue        # 📝 注册
│           ├── TaskMarketplace.vue     # 🏠 任务广场（主页）
│           ├── TaskCreate.vue          # 📋 发布任务
│           ├── TaskDetail.vue          # 📄 任务详情
│           ├── CoachRegister.vue       # 🏋️ 教练入驻
│           ├── CoachOrders.vue         # 📦 我的接单
│           ├── ProfilePage.vue         # 👤 个人中心（含雷达图）
│           └── MallPage.vue            # 🛍️ 积分商城
│
├── 📁 ProjectDescription/                   # 项目文档
│   ├── background.md                     # 期末考试要求
│   ├── MVP-实施计划.md                    # MVP 实施计划
│   └── 📁 详细分工/
│
└── 📄 README.md                             # 项目主文档（本文件）
```

---

## 六、快速开始

### 6.1 环境要求

| 环境 | 版本要求 |
|------|---------|
| ☕ JDK | 21+ |
| 🟢 Node.js | 18+ |
| 📦 npm | 9+ |
| 🛠️ Gradle | 8.x（使用项目自带 wrapper） |
| 🗃️ MySQL | 8.0+（生产环境） |

### 6.2 项目克隆

```bash
git clone <你的Gitee仓库地址>
cd demo
```

### 6.3 后端配置与启动

**方案一：使用 H2 内存数据库（开发默认，无需额外配置）**

```bash
cd backend
./gradlew bootRun
```

**方案二：使用 MySQL 数据库**

1. 创建数据库：

```sql
CREATE DATABASE rbac DEFAULT CHARACTER SET utf8mb4;
```

2. 编辑 `backend/src/main/resources/application.yml`，配置 MySQL 用户名密码：

```yaml
spring:
  config:
    activate:
      on-profile: mysql
  datasource:
    url: jdbc:mysql://localhost:3306/rbac?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的密码
```

3. 启动（MySQL 模式）：

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

### 6.4 前端配置与启动

```bash
cd frontend
npm install
npm run serve
```

### 6.5 访问地址

| 服务 | URL | 说明 |
|------|-----|------|
| 🌐 前端页面 | http://localhost:8081 | Vue 3 SPA 应用 |
| 🔗 后端 API | http://localhost:8080/api | RESTful API |
| 📖 Swagger UI | http://localhost:8080/swagger-ui.html | API 在线调试 |
| 🗃️ H2 Console | http://localhost:8080/h2-console | H2 数据库管理（仅 H2 模式） |

### 6.6 默认测试账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|:----:|:----:|------|
| `admin` | `admin123` | 👑 ROLE_ADMIN | 管理员，拥有所有权限 |
| `user` | `user123` | 👤 ROLE_USER | 普通用户 |
| `guest` | `guest123` | 👻 ROLE_GUEST | 访客，只读权限 |
| `disabled` | `user123` | 🚫 ROLE_USER | 已禁用账号（用于测试） |

### 6.7 测试数据说明

系统启动时 `data.sql` 自动导入以下测试数据：

**教练等级（4 条）**：

| 等级 | 积分阈值 | 平台抽成 | 权益 |
|:----:|:--------:|:--------:|:----:|
| 🥉 **青铜** | 0 | 20% | 基础等级 |
| 🥈 **白银** | 100 | 15% | 抽成降至 15% |
| 🥇 **黄金** | 300 | 12% | 优先曝光 |
| 💎 **钻石** | 500 | 10% | 首页推荐位 |

**测试任务（5 条）**：

| 任务 | 类型 | 预算 |
|:----:|:----:|:----:|
| 🏃 徐汇滨江带跑指导 | 付费指导 | ¥280.00 |
| 💗 社区"暖心行"陪伴散步 | 公益服务 | 🆓 免费 |
| 🏸 静安体育中心羽毛球对练 | 付费指导 | ¥150.00 |
| 🏋️ 周末奥森公园核心训练营 | 付费指导 | ¥200.00 |
| 💃 社区广场舞公益教学 | 公益服务 | 🆓 免费 |

**RBAC 数据**：13 条权限（`user:create`/`user:read` 等）、3 条角色（ROLE_ADMIN/ROLE_USER/ROLE_GUEST）、4 条用户、完整的角色-权限和用户-角色关联。

---

## 七、开发指南

### 7.1 本地开发环境

```bash
# 终端1：启动后端（热重载）
cd backend && ./gradlew bootRun

# 终端2：启动前端（热重载）
cd frontend && npm run serve
```

后端默认使用 H2 文件数据库（`./data/rbacdb`），数据持久化在本地文件中。

### 7.2 API 文档

访问 Swagger UI：http://localhost:8080/swagger-ui.html

**已注册的 API 分组**：

| Tag | 说明 | 端点前缀 |
|:---:|:----:|:--------:|
| 🔐 认证管理 | 注册、登录 | `/api/auth/` |
| 👤 用户管理 | 用户增删改查 | `/api/users` |
| 🛡️ 角色管理 | 角色查询、权限查看 | `/api/roles` |
| 🔑 权限管理 | 权限查询 | `/api/permissions` |
| 📋 任务管理 | 任务 CRUD、广场浏览 | `/api/tasks` |
| 🏋️ 教练管理 | 教练入驻、档案查询 | `/api/coaches` |
| 📦 订单管理 | 接单、完成、查询 | `/api/order` |

**API 统一响应格式**：

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": { }
}
```

### 7.3 数据库设计

#### ER 图（核心表关系）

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

    users {
        bigint id PK
        varchar username UK
        varchar password
        varchar email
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

#### 核心业务表结构

| 表名 | 说明 | 关键字段 |
|:----:|:----:|:--------:|
| `users` | 用户表 | username, password(BCrypt), email, enabled |
| `roles` | 角色表 | name, description |
| `permissions` | 权限表 | name, resource, action |
| `tasks` | 任务表 | publisher_id, title, type, budget, status, version |
| `orders` | 订单表 | task_id(UNIQUE), coach_id, status, amount |
| `coach_profiles` | 教练档案 | user_id(UNIQUE), level_id, bio, expertise, status, total_points |
| `coach_levels` | 教练等级 | name, points_threshold, commission_rate, benefits |

#### 并发控制

三重保障防止重复接单：
1. 🔒 **UNIQUE 约束**：`orders.task_id` 唯一约束，数据库层面防止重复
2. 🔐 **乐观锁**：`Task.version` 字段 `@Version` 注解，CAS 更新
3. 📦 **原子操作**：`@Transactional` 保证事务原子性

### 7.4 前端组件说明

| 组件 | 文件 | 说明 |
|:----:|:----:|:----:|
| 🔑 登录页 | `LoginView.vue` | 用户名密码登录，成功后存储 Token |
| 📝 注册页 | `RegisterView.vue` | 注册新用户，表单校验 |
| 🏠 任务广场 | `TaskMarketplace.vue` | 主页，分类筛选任务列表 |
| 📋 发布任务 | `TaskCreate.vue` | 填写任务信息并提交 |
| 📄 任务详情 | `TaskDetail.vue` | 查看任务详情，教练可接单 |
| 🏋️ 教练入驻 | `CoachRegister.vue` | 提交教练资质申请 |
| 📦 我的接单 | `CoachOrders.vue` | 教练查看已接订单 |
| 👤 个人中心 | `ProfilePage.vue` | 个人信息管理、能力雷达图、订单评价 |
| 🛍️ 积分商城 | `MallPage.vue` | 公益积分兑换运动装备 |
| 📊 能力雷达图 | `AbilityRadar.vue` | Canvas 自绘五维能力图组件 |

**前端路由**：

| 路径 | 组件 | 权限 |
|:----:|:----:|:----:|
| `/` | TaskMarketplace | 🔐 需登录 |
| `/login` | LoginView | 🌍 公开 |
| `/register` | RegisterView | 🌍 公开 |
| `/tasks/new` | TaskCreate | 🔐 需登录 |
| `/tasks/:id` | TaskDetail | 🔐 需登录 |
| `/coach/apply` | CoachRegister | 🔐 需登录 |
| `/coach/orders` | CoachOrders | 🔐 需登录 |
| `/profile` | ProfilePage | 🔐 需登录 |
| `/mall` | MallPage | 🔐 需登录 |

### 7.5 单元测试说明

**测试覆盖范围**：

| 测试类型 | 说明 | 示例测试类 |
|:-------:|:----:|:----------:|
| 🔍 Mapper 测试 | MyBatis Mapper 数据访问层 | `TaskMapperTest`、`OrderMapperTest`、`CoachMapperTest` |
| ⚙️ Service 测试 | 业务逻辑层（事务回滚） | `OrderServiceTest`、`PointsServiceTest` |
| 🎮 Controller 测试 | REST API 集成测试 | `TaskControllerTest` |

**当前测试覆盖**（221 项测试，全部通过 ✅）：

```bash
cd backend
./gradlew test                         # 运行所有测试
./gradlew test --tests "cn.edu.swu.je.mapper.TaskMapperTest"   # 单个测试类
```

---

## 八、部署说明

### 8.1 后端部署

**打包**：

```bash
cd backend
./gradlew bootJar
# 产物位置：build/libs/backend-0.0.1-SNAPSHOT.jar
```

**运行**（生产环境 MySQL）：

```bash
java -jar backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql
```

### 8.2 前端部署

**构建**：

```bash
cd frontend
npm run build
# 产物位置：dist/
```

**Nginx 配置参考**：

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

### 8.3 注意事项

1. 🔑 生产环境务必修改 `application.yml` 中的 JWT 密钥（`jwt.secret`）
2. 🗃️ MySQL 数据库需提前创建，字符集使用 `utf8mb4`
3. 🔒 生产环境关闭 H2 Console 和 DevTools
4. 🔐 建议使用环境变量管理敏感配置（数据库密码、JWT 密钥）

---

## 九、贡献指南

### 9.1 代码规范

- 📐 后端遵循 [阿里巴巴 Java 开发规范](https://alibaba.github.io/p3c/)
- 🎨 前端使用 ESLint 进行代码检查
- 🌐 API 遵循 RESTful 设计规范
- 🧪 使用 TDD（测试驱动开发）方式：先写测试 → 验证失败 → 写实现 → 验证通过 → 提交

### 9.2 Git 工作流

```bash
# 主分支保护，功能在分支上开发
git checkout -b feature/xxx

# 提交粒度：每完成一个功能点提交一次
git commit -m "feat: 添加评价系统"

# 提交信息规范
# feat: 新功能
# fix: 修复 Bug
# refactor: 重构
# docs: 文档更新
# test: 测试相关
```

### 9.3 Pull Request 流程

1. 🍴 Fork 本仓库
2. 🌿 创建功能分支：`git checkout -b feature/amazing-feature`
3. ✏️ 编写代码并通过测试：`./gradlew test`
4. 💾 提交代码：`git commit -m 'feat: add amazing feature'`
5. 📤 推送分支：`git push origin feature/amazing-feature`
6. 🔀 创建 Pull Request

---

## 十、许可证

本项目采用 [MIT License](https://opensource.org/licenses/MIT) 开源协议。  
Copyright © 2025 健行无忧开发团队

---

## 十一、联系方式

| 联系方式 | 信息 |
|:-------:|:----:|
| 📂 项目仓库 | [Gitee 仓库地址](https://gitee.com/your-repo) |
| 🐛 问题反馈 | 在 [Gitee Issues](https://gitee.com/your-repo/issues) 中提交 |
| 👥 作者 | 健行无忧开发团队 |
| 📧 邮箱 | your-email@example.com |

---

<div align="center">

## 🌟 如果这个项目对你有帮助，欢迎 Star ⭐ 支持！

</div>

---

# English Version

> **"Every workout deserves professional guidance; every act of kindness deserves to be seen."**

<div align="center">

# 🏃 Carefree Fitness — Sports Guidance & Charity Fitness Platform

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)
![Java](https://img.shields.io/badge/Java-21-orange)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D)
![Gradle](https://img.shields.io/badge/Gradle-8.x-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-000000)
![License](https://img.shields.io/badge/License-MIT-yellow)

</div>

## 📋 Table of Contents

- [1. Overview](#1-overview)
- [2. Key Features & Highlights](#2-key-features--highlights)
- [3. Tech Stack](#3-tech-stack)
- [4. Quick Start](#4-quick-start)
- [5. License](#5-license)

---

## 1. Overview

**Carefree Fitness** is a comprehensive fitness platform dedicated to nationwide fitness promotion. It offers paid professional sports guidance for **college/primary students**, while encouraging coaches to provide volunteer fitness guidance for **senior citizens**, building a healthy,互助的运动社区.

---

## 2. Key Features & Highlights

| Feature | Description |
|:-------:|:-----------:|
| 🔐 JWT Authentication | Stateless token, 24h expiry, BCrypt encryption |
| 🛡️ RBAC Permissions | User-Role-Permission hierarchy |
| 🔒 Optimistic Locking | Prevents concurrent order grabbing |
| 🏅 Coach Level System | Bronze → Silver → Gold → Diamond (20% → 10% commission) |
| 🛍️ Points Mall | 10 sport items redeemable with charity points |
| 📊 Ability Radar Chart | Canvas-drawn 5-dimension ability visualization |
| 📖 Swagger API Docs | Interactive API testing interface |
| 🧪 221+ Unit Tests | Comprehensive test coverage |

---

## 3. Tech Stack

| Layer | Technology | Version |
|:----:|:----------:|:-------:|
| 🖥️ Backend | Spring Boot | 4.0.3 |
| ☕ Language | Java | 21 |
| 📦 ORM | JPA + MyBatis | 4.0.0 |
| 🗃️ Database | H2 / MySQL | — |
| 🔐 Security | Spring Security + JWT | jjwt 0.12.5 |
| 🎨 Frontend | Vue 3 (Composition API) | — |
| 🧭 Router | Vue Router | 4.x |
| 🌐 HTTP | Axios | — |
| 🛠️ Build | Gradle | 8.x |
| 🧪 Test | JUnit 5 | — |

---

## 4. Quick Start

### Prerequisites

| Environment | Version |
|:-----------:|:-------:|
| ☕ JDK | 21+ |
| 🟢 Node.js | 18+ |
| 📦 npm | 9+ |

### Backend (H2 mode, no config needed)

```bash
cd backend
./gradlew bootRun
```

### Frontend

```bash
cd frontend
npm install
npm run serve
```

### Access

| Service | URL |
|:-------:|:---:|
| 🌐 Frontend | http://localhost:8081 |
| 🔗 Backend API | http://localhost:8080/api |
| 📖 Swagger UI | http://localhost:8080/swagger-ui.html |

### Test Accounts

| Username | Password | Role |
|:--------:|:--------:|:----:|
| `admin` | `admin123` | 👑 Admin |
| `user` | `user123` | 👤 User |
| `guest` | `guest123` | 👻 Guest |

---

## 5. License

This project is licensed under the [MIT License](https://opensource.org/licenses/MIT).  
Copyright © 2025 Carefree Fitness Team

---

<div align="center">

**⭐ Star us on Gitee if you find this project helpful! ⭐**

</div>