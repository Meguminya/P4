<div align="center">

# 🏃 健行无忧 — 运动指导与公益健身平台

> **"让每一次运动，都有专业陪伴；让每一次公益，都值得被看见。"**

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)
![Java](https://img.shields.io/badge/Java-21-orange)
![Vue](https://img.shields.io/badge/Vue-3-4FC08D)
![Gradle](https://img.shields.io/badge/Gradle-8.x-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-000000)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![License](https://img.shields.io/badge/License-MIT-yellow)

**🏆 大二下学期综合实践项目（Java Web 全栈开发）**

[🇨🇳 中文](README.md) | [🇬🇧 English](README.en.md)

</div>

---

## 📋 目录

- [一、项目概述](#一项目概述)
- [二、✨ 亮点功能与加分项](#二-亮点功能与加分项)
- [三、� 更新日志](#三-更新日志)
- [四、📸 功能演示](#四-功能演示)
- [五、🏗️ 技术架构](#五️-技术架构)
- [六、🚀 快速开始](#六-快速开始)
- [七、📖 开发指南](#七-开发指南)
- [八、🐳 部署说明](#八-部署说明)
- [九、🤝 贡献指南](#九-贡献指南)
- [十、📄 许可证](#十-许可证)
- [十一、📧 联系方式](#十一-联系方式)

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
| 🌐 **中英文双语 README** | **+1分** | |
| 🎬 **功能演示视频** | **+1分** | ✅ 已录制 | [👉 点击观看演示视频](https://v.douyin.com/XkjrSodP7aw/) |
| 🚀 **在线部署** | **+1分** | ✅ 已部署 | [👉 在线体验地址]( http://semkmfycc.asia/ ) |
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

## 三、📋 更新日志

### v1.2.0 (2026-05) — 功能完善版

| 模块 | 功能 | 状态 |
|------|------|:----:|
| ⭐ **评价系统** | 订单完成后双向评价打分，支持文字评论 | ✅ |
| 💰 **积分中心** | 公益积分展示、积分变动记录、自动等级晋升 | ✅ |
| 🛍️ **积分商城** | 10 种运动商品积分兑换，库存管理，兑换记录 | ✅ |
| 📊 **能力雷达图** | Canvas 自绘五维能力图（耐力/柔韧/力量/协调/公益值） | ✅ |
| 💸 **收益管理** | 教练收入明细、平台抽成自动计算 | ✅ |
| ⚙️ **管理后台** | 用户管理、任务审核、系统数据统计 | ✅ |
| 🐳 **Docker 部署** | 一键 `docker compose up -d` 部署到阿里云 ECS | ✅ |

### v1.0.0 (2025-06) — MVP 版本

| 模块 | 功能 | 状态 |
|------|------|:----:|
| 🔐 用户认证 | 注册/登录，JWT 无状态认证，BCrypt 密码加密 | ✅ |
| 🛡️ RBAC 权限 | 用户-角色-权限三级管理，`@PreAuthorize` 方法级鉴权 | ✅ |
| 📋 任务管理 | 发布任务/任务广场浏览/分类筛选/敏感词自动审核 | ✅ |
| 🏋️ 教练入驻 | 提交资质申请，支持 PENDING/APPROVED/REJECTED 状态流转 | ✅ |
| 📦 订单管理 | 教练接单（乐观锁防并发）/ 完成订单 | ✅ |
| 🏅 教练等级 | 青铜/白银/黄金/钻石四级体系，不同抽成比例 | ✅ |
| 📖 API 文档 | SpringDoc OpenAPI + Swagger UI | ✅ |
| 🗃️ 测试数据 | 系统启动`DataInitializer`自动导入测试数据 | ✅ |
| 🧪 单元测试 | 221 项测试，覆盖 Mapper/Service/Controller/Security | ✅ |

### 待开发功能（v1.3.0+）

| 模块 | 功能 |
|------|------|
| 🚀 Redis 缓存 | 热门任务缓存、教练排行榜、Token 黑名单 |
| 🗄️ MySQL 生产环境 | 生产环境 MySQL 8.0 配置 |
| 📱 移动端适配 | 微信小程序/Taro 跨平台适配 |

---

## 四、📸 功能演示

### 3.1 界面截图

| | |
|:---:|:---:|
| 🏠 **任务广场**<br>分类筛选、任务卡片展示 | 📝 **发布任务**<br>选择类型、填写详情 |
| ![任务广场](https://gitee.com/meguminya/img-bed/raw/master/%E4%BB%BB%E5%8A%A1%E5%B9%BF%E5%9C%BA.png) | ![发布任务](https://gitee.com/meguminya/img-bed/raw/master/%E5%8F%91%E5%B8%83%E4%BB%BB%E5%8A%A1.png) |
| 📋 **我的订单**<br>订单状态跟踪、完成订单 | ⭐ **评价记录**<br>订单打分、文字评价 |
| ![我的订单](https://gitee.com/meguminya/img-bed/raw/master/%E6%88%91%E7%9A%84%E8%AE%A2%E5%8D%95.png) | ![评价记录](https://gitee.com/meguminya/img-bed/raw/master/%E8%AF%84%E4%BB%B7%E8%AE%B0%E5%BD%95.png) |
| 💰 **积分中心**<br>公益积分、等级信息、变动记录 | 🛍️ **积分商城**<br>10 种商品、积分兑换 |
| ![积分中心](https://gitee.com/meguminya/img-bed/raw/master/%E7%A7%AF%E5%88%86%E4%B8%AD%E5%BF%83.png) | ![积分商城](https://gitee.com/meguminya/img-bed/raw/master/%E7%A7%AF%E5%88%86%E5%95%86%E5%9F%8E.png) |
| 👤 **个人中心（教练中心 + 雷达图）**<br>五维能力雷达图、教练数据统计 | � **登录注册**<br>JWT 认证、表单校验 |
| ![个人中心](https://gitee.com/meguminya/img-bed/raw/master/%E4%B8%AA%E4%BA%BA%E4%B8%AD%E5%BF%83(%E6%95%99%E7%BB%83%E4%B8%AD%E5%BF%83%2C%E9%9B%B7%E8%BE%BE%E5%9B%BE).png) | ![登录注册](https://via.placeholder.com/400x250?text=登录注册截图) |

### 3.2 功能特性列表

| 特性 | 说明 | 状态 |
|------|------|:----:|
| 🔐 JWT 认证 | 无状态 Token，24h 过期，BCrypt 加密 | ✅ |
| 🛡️ RBAC 权限 | 用户→角色→权限，`resource:action` 格式 | ✅ |
| 🔍 敏感词过滤 | 任务发布时自动检测敏感词，触发审核流程 | ✅ |
| 🔒 乐观锁接单 | `@Version` 乐观锁 + Task 状态原子更新，防并发抢单 | ✅ |
| 🚫 UNIQUE 约束 | `orders.task_id` UNIQUE，防重复接单 | ✅ |
| 📖 Swagger 文档 | 在线 API 调试，按 Tag 分组展示 | ✅ |
| 🧭 前端路由守卫 | 未登录自动跳转登录页，`/admin` 仅管理员可访问 | ✅ |
| 🏅 教练等级 | 4 级体系，等级越高抽成越低 | ✅ |
| ⭐ **评价系统** | 订单完成后双向评价，打分 + 文字评论 | ✅ |
| � **积分中心** | 公益积分展示、变动记录、自动等级晋升 | ✅ |
| �️ **积分商城** | 10 种运动商品，公益积分兑换 | ✅ |
| 📊 **能力雷达图** | Canvas 自绘五维能力图 | ✅ |
| 💸 **收益管理** | 教练收入明细、平台抽成自动计算 | ✅ |
| ⚙️ **管理后台** | 用户管理、任务审核、数据统计 | ✅ |
| � **Docker 部署** | 一键 `docker compose up -d` 部署到阿里云 ECS | ✅ |

---

## 五、�️ 技术架构

### 5.1 系统架构图

```mermaid
graph TB
    subgraph 客户端["🌐 客户端 Browser"]
        Vue["Vue 3 前端应用"]
        Vue --- Nginx["Nginx 静态资源 + 反向代理"]
    end

    subgraph 容器层["� Docker Compose 容器编排"]
        direction LR
        FrontendContainer["frontend :80<br/>Nginx Alpine"]
        BackendContainer["backend :8080<br/>Spring Boot JRE 21"]
        FrontendContainer -->|proxy /api| BackendContainer
    end

    subgraph 服务端["🖥️ Spring Boot 后端"]
        Controller["🎮 Controller 层<br/>auth / tasks / coaches / order / mall / points / reviews / admin"]
        Service["⚙️ Service 层<br/>业务逻辑 + 事务管理"]
        DAO["🗄️ 数据访问层<br/>JPA + MyBatis"]
        Security["🔐 基础设施<br/>Spring Security / JWT / Swagger / 敏感词过滤"]

        Controller --> Service
        Service --> DAO
    end

    subgraph 存储层["💾 数据存储"]
        H2["H2 文件数据库<br/>/app/data/rbacdb"]
        MySQL["MySQL 8.0<br/>（生产环境）"]
    end

    subgraph 部署["☁️ 阿里云 ECS"]
        Docker["Docker + Docker Compose"]
        NginxProxy["Nginx 反向代理 :80"]
    end

    Vue --> Nginx
    Nginx --> BackendContainer
    DAO --> H2
    DAO -.-> MySQL
    Docker --> FrontendContainer
    Docker --> BackendContainer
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
| 🐳 **容器化** | Docker + Docker Compose | — | 一键部署到阿里云 ECS |

### 5.3 项目目录结构

```
demo/
├── 📁 backend/                              # Spring Boot 后端
│   └── src/main/java/cn/edu/swu/je/
│       ├── 📁 api/                          # 业务模块（按功能分包）
│       │   ├── auth/                     # 🔐 认证：注册、登录、JWT
│       │   ├── users/                    # 👤 用户管理
│       │   ├── roles/                    # 🛡️ RBAC 角色管理
│       │   ├── permissions/              # 🔑 RBAC 权限管理
│       │   ├── tasks/                    # 📋 任务 CRUD、广场
│       │   ├── coaches/                  # 🏋️ 教练入驻、认证
│       │   ├── order/                    # 📦 订单管理（接单/完成）
│       │   ├── reviews/                  # ⭐ 评价管理
│       │   ├── points/                   # 💰 积分管理
│       │   ├── mall/                     # 🛍️ 积分商城
│       │   ├── coach/                    # 💸 教练收益
│       │   └── admin/                    # ⚙️ 管理后台
│       ├── common/                       # 📦 ApiResponse、异常处理、敏感词、DataInitializer
│       ├── config/                       # ⚙️ Security、JWT、Swagger、CORS
│       ├── enums/                        # 📌 枚举定义
│       ├── mapper/                       # 🔍 MyBatis Mapper 接口
│       ├── model/                        # 🏗️ JPA 实体类
│       └── security/                     # 🔐 JWT Filter、TokenProvider、UserDetailsService
│
├── 📁 frontend/                             # Vue 3 前端
│   └── src/
│       ├── api/index.js                 # 🌐 Axios 封装 + JWT 拦截器
│       ├── router/index.js              # 🧭 Vue Router + 导航守卫
│       ├── components/                  # 🧩 公共组件
│       │   ├── AppLayout.vue           # 📐 页面布局组件
│       │   ├── AppSidebar.vue          # 📂 侧边栏组件
│       │   └── AbilityRadar.vue        # 📊 能力雷达图组件
│       └── views/                        # 📄 页面组件
│           ├── LoginView.vue           # 🔑 登录
│           ├── RegisterView.vue        # 📝 注册
│           ├── TaskMarketplace.vue     # 🏠 任务广场（主页）
│           ├── TaskCreate.vue          # 📋 发布任务
│           ├── TaskDetail.vue          # 📄 任务详情
│           ├── CoachRegister.vue       # 🏋️ 教练入驻
│           ├── CoachOrders.vue         # 📦 我的接单
│           ├── UserOrders.vue          # 📋 我的订单
│           ├── ReviewPage.vue          # ⭐ 评价记录
│           ├── PointsPage.vue          # � 积分中心
│           ├── MallPage.vue            # 🛍️ 积分商城
│           ├── CoachRevenue.vue        # 💸 收益管理
│           ├── AdminPage.vue           # ⚙️ 管理后台
│           └── ProfilePage.vue         # � 个人中心（含雷达图）
│
├── � ProjectDescription/                   # 项目文档
│   ├── background.md                     # 期末考试要求
│   ├── MVP-实施计划.md                    # MVP 实施计划
│   └── 📁 详细分工/
│
├── 📄 docker-compose.yml                    # Docker 编排文件
├── 📄 README.md                             # 项目主文档（本文件）
└── 📄 .gitignore
```

---

## 六、🚀 快速开始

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

系统启动时 `DataInitializer` 自动导入以下测试数据：

**教练等级（4 条）**：

| 等级 | 积分阈值 | 平台抽成 | 权益 |
|:----:|:--------:|:--------:|:----:|
| 🥉 **青铜** | 0 | 20% | 基础等级 |
| 🥈 **白银** | 100 | 15% | 抽成降至 15% |
| 🥇 **黄金** | 300 | 12% | 优先曝光 |
| 💎 **钻石** | 500 | 10% | 首页推荐位 |

**教练档案（2 条）**：

| 用户 | 简介 | 擅长 | 证书 | 初始积分 |
|:----:|:----:|:----:|:----:|:--------:|
| `user` | 校园健身指导教练 | RUNNING, YOGA | NASM-CPT | 120 |
| `guest` | 社区公益陪练志愿者 | TAIJI, CHARITY | 公益服务认证 | 60 |

**测试任务（5 条）**：

| 任务 | 类型 | 预算 |
|:----:|:----:|:----:|
| 🏃 徐汇滨江带跑指导 - 提升半马配速 | 付费指导 | ¥280.00 |
| 💗 社区"暖心行" - 陪伴孤寡老人散步 | 公益服务 | 🆓 免费 |
| 🏸 静安体育中心 - 羽毛球实战对练 | 付费指导 | ¥150.00 |
| 🏋️ 周末奥森公园核心训练营 | 付费指导 | ¥200.00 |
| 💃 社区广场舞公益教学 | 公益服务 | 🆓 免费 |

**积分商城商品（4 种）**：

| 商品 | 积分 | 库存 |
|:----:|:----:|:----:|
| 🥤 运动水杯 | 60 | 20 |
| 🏋️ 弹力带 | 80 | 15 |
| 🧘 瑜伽垫 | 150 | 10 |
| 🧻 运动毛巾 | 40 | 30 |

**RBAC 数据**：13 条权限、3 条角色（ROLE_ADMIN/ROLE_USER/ROLE_GUEST）、4 条用户、完整的角色-权限和用户-角色关联。

---

## 七、📖 开发指南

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
| ⭐ 评价管理 | 评价创建、订单评价查询 | `/api/reviews` |
| 💰 积分管理 | 积分查询、积分变动记录 | `/api/points` |
| 🛍️ 积分商城 | 商品列表、积分兑换、兑换记录 | `/api/mall` |
| 💸 收益管理 | 教练收入汇总、收入明细 | `/api/coach/revenue` |
| ⚙️ 管理后台 | 用户管理、任务审核、数据统计 | `/api/admin` |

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

#### 核心业务表结构

| 表名 | 说明 | 关键字段 |
|:----:|:----:|:--------:|
| `users` | 用户表 | username, password(BCrypt), email, points, enabled |
| `roles` | 角色表 | name, description |
| `permissions` | 权限表 | name, resource, action |
| `tasks` | 任务表 | publisher_id, title, type, budget, status, version |
| `orders` | 订单表 | task_id(UNIQUE), coach_id, status, amount |
| `reviews` | 评价表 | order_id, reviewer_id, rating, comment |
| `points_records` | 积分记录表 | user_id, points, reason, type |
| `mall_items` | 商城商品表 | name, points, stock, enabled |
| `exchange_records` | 兑换记录表 | user_id, item_id, item_name, points, status |
| `revenue_records` | 收益记录表 | user_id, order_id, amount, commission, net_amount |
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
| 📋 我的订单 | `UserOrders.vue` | 查看已发布订单，完成订单，评价 |
| 🏋️ 教练入驻 | `CoachRegister.vue` | 提交教练资质申请 |
| 📦 我的接单 | `CoachOrders.vue` | 教练查看已接订单 |
| ⭐ 评价记录 | `ReviewPage.vue` | 订单打分、文字评价 |
| � 积分中心 | `PointsPage.vue` | 公益积分、等级信息、变动记录 |
| 🛍️ 积分商城 | `MallPage.vue` | 公益积分兑换运动装备 |
| 💸 收益管理 | `CoachRevenue.vue` | 教练收入汇总、明细 |
| ⚙️ 管理后台 | `AdminPage.vue` | 用户管理、任务审核、数据统计 |
| 👤 个人中心 | `ProfilePage.vue` | 个人信息管理、能力雷达图、教练数据 |
| 📊 能力雷达图 | `AbilityRadar.vue` | Canvas 自绘五维能力图组件 |

**前端路由**：

| 路径 | 组件 | 权限 |
|:----:|:----:|:----:|
| `/` | TaskMarketplace | 🔐 需登录 |
| `/login` | LoginView | 🌍 公开 |
| `/register` | RegisterView | 🌍 公开 |
| `/tasks/new` | TaskCreate | 🔐 需登录 |
| `/tasks/:id` | TaskDetail | 🔐 需登录 |
| `/orders` | UserOrders | 🔐 需登录 |
| `/coach/apply` | CoachRegister | 🔐 需登录 |
| `/coach/orders` | CoachOrders | 🔐 需登录 |
| `/reviews` | ReviewPage | 🔐 需登录 |
| `/profile` | ProfilePage | 🔐 需登录 |
| `/points` | PointsPage | 🔐 需登录 |
| `/mall` | MallPage | 🔐 需登录 |
| `/coach/revenue` | CoachRevenue | 🔐 需登录 |
| `/admin` | AdminPage | 👑 仅管理员 |

### 7.5 单元测试说明

**测试覆盖范围**：

| 测试类型 | 说明 | 示例测试类 |
|:-------:|:----:|:----------:|
| 🔍 Mapper 测试 | MyBatis 数据访问层 | `UserMapperDynamicTest`(13)、`UserRoleMapperTest`(9)、`RoleMapperTest`(8)、`PermissionMapperTest`(7)、`OrderMapperTest`(4)、`TaskMapperTest`(3)、`CoachMapperTest`(2) |
| ⚙️ Service 测试 | 业务逻辑层（事务回滚） | `UserServiceTest`(22)、`RoleServiceTest`(13)、`PermissionServiceTest`(10)、`OrderServiceTest`(6)、`PointsServiceTest`(6)、`TaskServiceTest`(5)、`CoachServiceTest`(3) |
| 🎮 Controller 测试 | REST API 集成测试 | `UserControllerTest`(21)、`RoleControllerTest`(13)、`AuthControllerTest`(12)、`UserControllerAuthTest`(8)、`PermissionControllerTest`(6) |
| 🔐 Security 测试 | 安全组件测试 | `JwtTokenProviderTest`(8)、`JwtAuthenticationFilterTest`(6)、`CustomUserDetailsServiceTest`(5) |
| 🆕 新功能测试 | 评价/积分/商城/收益/管理 | `ReviewControllerTest`(5)、`MallServiceTest`(3)、`CoachControllerTest`(2)、`RevenueServiceTest`(1)、`AdminServiceTest`(1) |

**当前测试覆盖**（221 项测试，32 个测试类，全部通过 ✅）：

```bash
cd backend
./gradlew test                         # 运行所有测试
./gradlew test --tests "cn.edu.swu.je.service.OrderServiceTest"   # 单个测试类
```

---

## 八、🐳 部署说明

### 8.1 Docker 一键部署（推荐）

```bash
cd /opt/projects/demo
docker compose up -d --build
```

| 服务 | 容器名 | 端口 | 说明 |
|:----:|:------:|:----:|:----:|
| 🌐 前端 | `demo-frontend` | 80 | Nginx 静态资源 + 反向代理 |
| 🖥️ 后端 | `demo-backend` | 8080(内部) | Spring Boot JRE 21 |

### 8.2 手动部署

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

### 8.3 前端部署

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

### 8.4 注意事项

1. 🔑 生产环境务必修改 `application.yml` 中的 JWT 密钥（`jwt.secret`）
2. 🗃️ MySQL 数据库需提前创建，字符集使用 `utf8mb4`
3. 🔒 生产环境关闭 H2 Console 和 DevTools
4. 🔐 建议使用环境变量管理敏感配置（数据库密码、JWT 密钥）

---

## 九、🤝 贡献指南

### 9.1 参与贡献

感谢以下工具和平台对本项目的支持：

| 类别 | 名称 | 用途 |
|:----:|:----:|:----:|
| 🤖 **AI 辅助** | Claude 4.7 | 代码审查、架构设计建议 |
| 🤖 **AI 辅助** | DeepSeek V4-Flash / Pro | 代码生成、问题排查、Bug 修复 |
| 🤖 **AI 辅助** | 豆包 | 功能设计、文档撰写 |
| 📚 **学习资源** | CSDN | 技术博客、疑难解答 |
| 📚 **学习资源** | Bilibili | 部署教程、框架学习视频 |
| ☁️ **云服务** | 阿里云 ECS | 服务器部署、线上运行 |

### 9.2 代码规范

- 📐 后端遵循 [阿里巴巴 Java 开发规范](https://alibaba.github.io/p3c/)
- 🎨 前端使用 ESLint 进行代码检查
- 🌐 API 遵循 RESTful 设计规范
- 🧪 使用 TDD（测试驱动开发）方式：先写测试 → 验证失败 → 写实现 → 验证通过 → 提交

### 9.3 Git 工作流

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

### 9.4 Pull Request 流程

1. 🍴 Fork 本仓库
2. 🌿 创建功能分支：`git checkout -b feature/amazing-feature`
3. ✏️ 编写代码并通过测试：`./gradlew test`
4. 💾 提交代码：`git commit -m 'feat: add amazing feature'`
5. 📤 推送分支：`git push origin feature/amazing-feature`
6. 🔀 创建 Pull Request

---

## 十、📄 许可证

本项目采用 [MIT License](https://opensource.org/licenses/MIT) 开源协议。  
Copyright © 2025 健行无忧开发团队

---

## 十一、📧 联系方式

| 联系方式 | 信息 |
|:-------:|:----:|
| 📂 项目仓库 | [Gitee 仓库地址](https://gitee.com/meguminya/p4) |
| 🐛 问题反馈 | 在 [Gitee Issues](https://gitee.com/meguminya/p4/issues) 中提交 |
| 👥 作者 | 健行无忧开发团队 |
| 📧 邮箱 | 1812093410@qq.com |

---

<div align="center">

## 🌟 如果这个项目对你有帮助，欢迎 Star ⭐ 支持！

</div>

