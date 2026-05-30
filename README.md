# 健行无忧 — 运动指导与公益健身平台

> **"让每一次运动，都有专业陪伴；让每一次公益，都值得被看见。"**

## 一、项目概述

### 1.1 项目简介

**健行无忧** 是一个致力于全民健身的综合服务平台。面向 **大学生/中小学生** 提供有偿的专业运动指导，同时鼓励教练为 **老年人** 提供志愿健身指导，构建一个健康、互助的运动社区。

本项目为 **大二下学期综合实践项目（Java Web 全栈开发）**。

### 1.2 项目背景与应用场景

当前健身市场存在明显的供需错配：
- **学生群体**：体育考试（体测/中考体考）压力大，但校外私教价格高达 300-500 元/节
- **老年人群体**：有健身养生需求但消费能力有限，健身市场缺乏适老化服务
- **体育专业学生**：课余时间充裕，有专业技能和兼职需求，但缺乏获客渠道
- **社会教练**：课时空置率高，需要稳定生源平台

### 1.3 核心价值与创新点

| 创新点 | 说明 |
|--------|------|
| **公益积分驱动** | 教练为老年人提供免费指导可获得公益积分，积分驱动等级提升 |
| **教练等级体系** | 青铜 → 白银 → 黄金 → 钻石，等级越高平台抽成越低（20% → 10%） |
| **平价学生教练** | 体育专业大学生提供平价指导（市场价 40%-60%） |
| **体考冲刺专区** | 中考/高考体育专项训练对接，精准匹配供需要求 |
| **三方共赢** | 学生得指导、老人获陪伴、教练有收入+公益积分 |

### 1.4 适用人群

| 用户群体 | 身份特征 | 核心需求 | 消费模式 |
|---------|---------|---------|---------|
| **大学生** | 有体测、日常健身、找运动搭子需求 | 考前突击训练、球类陪练 | 付费 |
| **中学生及家长** | 面临中考体考/高考体考压力 | 体育专项强化训练 | 付费（家长支付） |
| **老年人** | 退休老人，有健身养生需求 | 太极拳、八段锦、散步指导 | **公益免费** |
| **体育专业学生** | 体育院校/师范在校生，课余时间充裕 | 利用技能兼职+积累经验 | 提供服务 |
| **持证教练** | 持国家认证教练资格的社会教练 | 拓展生源、提高课时利用率 | 提供服务 |

---

## 二、更新日志

### v1.0.0 (2025-06) — MVP 版本

| 模块 | 功能 | 状态 |
|------|------|:----:|
| 用户认证 | 注册/登录，JWT 无状态认证，BCrypt 密码加密 | ✅ |
| RBAC 权限 | 用户-角色-权限三级管理，`@PreAuthorize` 方法级鉴权 | ✅ |
| 任务管理 | 发布任务/任务广场浏览/分类筛选/敏感词自动审核 | ✅ |
| 教练入驻 | 提交资质申请，支持 PENDING/APPROVED/REJECTED 状态流转 | ✅ |
| 订单管理 | 教练接单（乐观锁防并发）/ 完成订单 | ✅ |
| 教练等级 | 青铜/白银/黄金/钻石四级体系，不同抽成比例 | ✅ |
| API 文档 | SpringDoc OpenAPI + Swagger UI | ✅ |
| 测试数据 | 系统启动自动导入用户、角色、权限、教练等级、测试任务 | ✅ |

### 待开发功能（v1.1.0+）

| 模块 | 功能 |
|------|------|
| 评价系统 | 订单完成后双向评价，评分影响教练排名 |
| 公益积分 | 完成公益任务自动累计积分，等级自动晋升 |
| 收益管理 | 平台抽成计算、教练收入明细、提现功能 |
| 积分商城 | 公益积分兑换运动装备/健康产品 |
| 教练看板 | 接单统计、学员评价汇总、收入报表 |
| 管理后台 | 任务审核、用户管理、系统配置、数据统计 |
| Redis 缓存 | 热门任务缓存、教练排行榜、Token 黑名单 |
| MySQL 支持 | 生产环境 MySQL 8.0 配置 |

---

## 三、功能演示

### 3.1 系统功能模块总览

```
健行无忧平台
│
├── 用户前台模块
│   ├── 注册与登录（JWT 认证）
│   ├── 个人中心（信息管理、我的任务）
│   ├── 任务管理（发布付费/公益任务）
│   ├── 任务广场（分类浏览、筛选搜索）
│   └── 评价系统（订单完成后评分）             ← 开发中
│
├── 教练前台模块
│   ├── 教练入驻（提交资质、审核流程）
│   ├── 任务接单（浏览广场、接取任务）
│   ├── 收益管理（收入明细、平台抽成）         ← 开发中
│   ├── 公益积分与等级（积分累计、等级晋升）    ← 开发中
│   └── 教练数据看板（接单统计、评价汇总）     ← 开发中
│
└── 管理后台模块                              ← 开发中
    ├── 任务审核
    ├── 用户管理
    ├── 教练资质审核
    └── 系统配置与数据统计
```

### 3.2 功能特性列表

| 特性 | 说明 | 状态 |
|------|------|:----:|
| JWT 认证 | 无状态 Token，24h 过期，BCrypt 加密 | ✅ |
| RBAC 权限 | 用户→角色→权限，`resource:action` 格式 | ✅ |
| 敏感词过滤 | 任务发布时自动检测敏感词，触发审核流程 | ✅ |
| 乐观锁接单 | `@Version` 乐观锁 + Task 状态原子更新 | ✅ |
| UNIQUE 约束 | `orders.task_id` UNIQUE，防重复接单 | ✅ |
| Swagger 文档 | 在线 API 调试，按 Tag 分组展示 | ✅ |
| 前端路由守卫 | 未登录自动跳转登录页 | ✅ |
| 教练等级 | 4 级体系，等级越高抽成越低 | ✅ |

---

## 四、技术架构

### 4.1 系统架构图

```
┌─────────────────────────────────────────────────────────┐
│                    客户端 (Browser)                        │
│  ┌───────────────────────────────────────────────────┐  │
│  │            Vue 3 前端应用 (:8081)                   │  │
│  │  ┌─────────┐ ┌──────────┐ ┌───────────────────┐  │  │
│  │  │ 组件层   │ │ 视图层    │ │ 路由/状态管理      │  │  │
│  │  └────┬────┘ └────┬─────┘ └────────┬──────────┘  │  │
│  │       └───────────┴────────────────┘              │  │
│  │                        │ axios HTTP               │  │
│  └────────────────────────┼──────────────────────────┘  │
│                  proxy 代理 /api → :8080                  │
└───────────────────────────┼──────────────────────────────┘
                            │
┌───────────────────────────┼──────────────────────────────┐
│             后端 Spring Boot 应用 (:8080)                  │
│  ┌───────────────────────────────────────────────────┐  │
│  │              Controller 层 (REST API)               │  │
│  │  Auth │ User │ Role │ Permission │ Task │ Coach │ Order │
│  │                Service 层 (业务逻辑)                 │  │
│  │  ┌───────────────────────────────────────────┐    │  │
│  │  │  数据访问: JPA Repository + MyBatis Mapper  │    │  │
│  │  └──────────────────────┬────────────────────┘    │  │
│  │              ┌──────────┴──────────┐               │  │
│  │              │   H2 / MySQL / Redis  │               │  │
│  │              └─────────────────────┘               │  │
│  └───────────────────────────────────────────────────┘  │
│  ┌───────────────────────────────────────────────────┐  │
│  │  基础设施: Spring Security │ JWT │ Swagger │ 异常处理│  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### 4.2 技术栈

| 层级 | 技术 | 版本 | 说明 |
|------|------|------|------|
| **后端框架** | Spring Boot | 4.0.3 | 自动配置、起步依赖 |
| **构建工具** | Gradle | — | 依赖管理、增量编译 |
| **语言** | Java | 21 | LTS 版本 |
| **ORM** | JPA + MyBatis | 4.0.0 | 双引擎：JPA 管关系，MyBatis 管查询 |
| **数据库** | H2 / MySQL | — | 开发 H2，生产 MySQL 8.0 |
| **缓存** | Redis | 7.x | 计划集成 |
| **安全框架** | Spring Security + JWT | jjwt 0.12.5 | 无状态认证 + RBAC |
| **API 文档** | SpringDoc OpenAPI | 3.0.0 | Swagger UI |
| **工具库** | Lombok + Hutool | 5.8.32 | 消除模板代码 |
| **前端框架** | Vue 3 | Composition API | 响应式数据绑定 |
| **前端路由** | Vue Router | 4.x | SPA 路由 + 导航守卫 |
| **HTTP 客户端** | Axios | — | 拦截器 + JWT 注入 |
| **测试** | JUnit 5 + Spring Security Test | — | 单元测试 + 集成测试 |

### 4.3 项目目录结构

```
demo/
├── backend/                              # Spring Boot 后端
│   └── src/main/java/cn/edu/swu/je/
│       ├── api/                          # 业务模块（按功能分包）
│       │   ├── auth/                     # 认证：注册、登录、JWT
│       │   ├── users/                    # 用户管理
│       │   ├── roles/                    # RBAC 角色管理
│       │   ├── permissions/             # RBAC 权限管理
│       │   ├── tasks/                    # 任务 CRUD、广场
│       │   ├── coaches/                  # 教练入驻、认证
│       │   └── order/                    # 订单管理（接单/完成）
│       ├── common/                       # ApiResponse、异常处理、敏感词
│       ├── config/                       # Security、JWT、Swagger、H2
│       ├── enums/                        # TaskStatus、OrderStatus 等枚举
│       ├── mapper/                       # MyBatis Mapper 接口
│       ├── model/                        # JPA 实体类
│       └── security/                     # JWT Filter、TokenProvider、UserDetails
│
├── frontend/                             # Vue 3 前端
│   └── src/
│       ├── api/index.js                  # Axios 封装 + JWT 拦截器
│       ├── router/index.js              # Vue Router + 导航守卫
│       ├── store/auth.js                # 认证状态管理
│       └── views/                        # 页面组件
│           ├── LoginView.vue            # 登录
│           ├── RegisterView.vue         # 注册
│           ├── TaskMarketplace.vue       # 任务广场（主页）
│           ├── TaskCreate.vue            # 发布任务
│           ├── TaskDetail.vue            # 任务详情
│           ├── CoachRegister.vue         # 教练入驻
│           └── CoachOrders.vue           # 我的接单
│
├── ProjectDescription/                   # 项目文档
│   ├── background.md                     # 期末考试要求
│   ├── MVP-实施计划.md                    # MVP 实施计划
│   └── 详细分工/                         # 详细分工与实现指南
│
└── README.md                             # 项目主文档（本文件）
```

---

## 五、快速开始

### 5.1 环境要求

| 环境 | 版本要求 |
|------|---------|
| JDK | 21+ |
| Node.js | 18+ |
| npm | 9+ |
| Gradle | 8.x（使用项目自带 wrapper） |
| MySQL | 8.0+（生产环境） |

### 5.2 项目克隆

```bash
git clone <你的Gitee仓库地址>
cd demo
```

### 5.3 后端配置与启动

**1. 使用 H2 内存数据库（开发默认，无需额外配置）**

```bash
cd backend
./gradlew bootRun
```

**2. 使用 MySQL 数据库**

首先创建数据库：

```sql
CREATE DATABASE rbac DEFAULT CHARACTER SET utf8mb4;
```

然后编辑 `backend/src/main/resources/application.yml`，确保 MySQL profile 中的用户名密码正确：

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

启动（MySQL 模式）：

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

### 5.4 前端配置与启动

```bash
cd frontend
npm install
npm run serve
```

### 5.5 访问地址

| 服务 | URL | 说明 |
|------|-----|------|
| 前端页面 | http://localhost:8081 | Vue 3 SPA 应用 |
| 后端 API | http://localhost:8080/api | RESTful API |
| Swagger UI | http://localhost:8080/swagger-ui.html | API 在线调试 |
| H2 Console | http://localhost:8080/h2-console | H2 数据库管理（仅 H2 模式） |

### 5.6 默认测试账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| `admin` | `admin123` | ROLE_ADMIN | 管理员，拥有所有权限 |
| `user` | `user123` | ROLE_USER | 普通用户 |
| `guest` | `guest123` | ROLE_GUEST | 访客，只读权限 |
| `disabled` | `user123` | ROLE_USER | 已禁用账号（用于测试） |

### 5.7 测试数据说明

系统启动时 `data.sql` 自动导入以下测试数据：

**教练等级（4 条）**：

| 等级 | 积分阈值 | 平台抽成 | 权益 |
|------|---------|---------|------|
| 青铜 | 0 | 20% | 基础等级 |
| 白银 | 100 | 15% | 抽成降至 15% |
| 黄金 | 300 | 12% | 优先曝光 |
| 钻石 | 500 | 10% | 首页推荐位 |

**测试任务（5 条）**：包含付费任务（跑步指导、羽毛球对练、核心训练）和公益任务（陪伴散步、广场舞教学）。

**RBAC 数据**：13 条权限（user:create/read/update/delete 等）、3 条角色、4 条用户、完整的角色-权限和用户-角色关联。

---

## 六、开发指南

### 6.1 本地开发环境

```bash
# 终端1：启动后端（热重载）
cd backend && ./gradlew bootRun

# 终端2：启动前端（热重载）
cd frontend && npm run serve
```

后端默认使用 H2 文件数据库（`./data/rbacdb`），数据持久化在本地文件中。

### 6.2 API 文档

访问 Swagger UI：http://localhost:8080/swagger-ui.html

**已注册的 API 分组**：

| Tag | 说明 | 端点前缀 |
|-----|------|---------|
| 认证管理 | 注册、登录 | `/api/auth/` |
| 用户管理 | 用户增删改查 | `/api/users` |
| 角色管理 | 角色查询、权限查看 | `/api/roles` |
| 权限管理 | 权限查询 | `/api/permissions` |
| 任务管理 | 任务 CRUD、广场浏览 | `/api/tasks` |
| 教练管理 | 教练入驻、档案查询 | `/api/coaches` |
| 订单管理 | 接单、完成、查询 | `/api/order` |

**API 统一响应格式**：

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": { }
}
```

### 6.3 数据库设计

**ER 图（核心表关系）**：

```
┌──────────┐     ┌──────────────┐     ┌──────────┐
│   users   │────→│  user_role   │←────│  roles   │
└────┬─────┘     └──────────────┘     └────┬─────┘
     │                                     │
     │                              ┌──────┴──────┐
     │                              │role_permission│
     │                              └──────┬──────┘
     │                                     │
     │                              ┌──────┴──────┐
     │                              │ permissions │
     │                              └─────────────┘
     │
     ├──→ tasks (publisher_id)
     │       │
     │       └──→ orders (task_id UNIQUE)
     │               │
     ├──→ coach_profiles (user_id UNIQUE)
     │       │
     │       ├──→ orders (coach_id)
     │       └──→ coach_levels (level_id)
     │
     └──→ (更多业务表...)
```

**核心业务表结构**：

| 表名 | 说明 | 关键字段 |
|------|------|---------|
| `users` | 用户表 | username, password(BCrypt), email, enabled |
| `roles` | 角色表 | name, description |
| `permissions` | 权限表 | name, resource, action |
| `tasks` | 任务表 | publisher_id, title, type, budget, status, version |
| `orders` | 订单表 | task_id(UNIQUE), coach_id, status, amount |
| `coach_profiles` | 教练档案 | user_id(UNIQUE), level_id, bio, expertise, status, total_points |
| `coach_levels` | 教练等级 | name, points_threshold, commission_rate, benefits |

**并发控制**：`orders.task_id` 有 UNIQUE 约束 + `Task.version` 乐观锁 + `@Transactional` 原子操作，三重保障防止重复接单。

### 6.4 前端组件说明

| 组件 | 文件 | 说明 |
|------|------|------|
| 登录页 | `LoginView.vue` | 用户名密码登录，成功后存储 Token |
| 注册页 | `RegisterView.vue` | 注册新用户，表单校验 |
| 任务广场 | `TaskMarketplace.vue` | 主页，分类筛选任务列表 |
| 发布任务 | `TaskCreate.vue` | 填写任务信息并提交 |
| 任务详情 | `TaskDetail.vue` | 查看任务详情，教练可接单 |
| 教练入驻 | `CoachRegister.vue` | 提交教练资质申请 |
| 我的接单 | `CoachOrders.vue` | 教练查看已接订单 |

**前端路由**：

| 路径 | 组件 | 权限 |
|------|------|------|
| `/` | TaskMarketplace | 需登录 |
| `/login` | LoginView | 公开 |
| `/register` | RegisterView | 公开 |
| `/tasks/new` | TaskCreate | 需登录 |
| `/tasks/:id` | TaskDetail | 需登录 |
| `/coach/apply` | CoachRegister | 需登录 |
| `/coach/orders` | CoachOrders | 需登录 |

### 6.5 单元测试说明

**测试覆盖范围**：

| 测试类型 | 说明 | 运行命令 |
|---------|------|---------|
| Mapper 测试 | MyBatis Mapper 数据访问层 | `./gradlew test --tests "cn.edu.swu.je.mapper.*"` |
| Service 测试 | 业务逻辑层（事务回滚） | `./gradlew test --tests "cn.edu.swu.je.service.*"` |
| Controller 测试 | REST API 集成测试 | `./gradlew test --tests "cn.edu.swu.je.controller.*"` |

**运行测试**：

```bash
cd backend
./gradlew test                    # 运行所有测试
./gradlew test --tests "cn.edu.swu.je.mapper.TaskMapperTest"  # 单个测试类
```

---

## 七、部署说明

### 7.1 后端部署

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

### 7.2 前端部署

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

    # 前端静态资源
    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
    }

    # 后端 API 代理
    location /api/ {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 7.3 注意事项

1. 生产环境务必修改 `application.yml` 中的 JWT 密钥（`jwt.secret`）
2. MySQL 数据库需提前创建，字符集使用 `utf8mb4`
3. 生产环境关闭 H2 Console 和 DevTools
4. 建议使用环境变量管理敏感配置（数据库密码、JWT 密钥）

---

## 八、贡献指南

### 8.1 代码规范

- 后端遵循 [阿里巴巴 Java 开发规范](https://alibaba.github.io/p3c/)
- 前端使用 ESLint 进行代码检查
- API 遵循 RESTful 设计规范
- 使用 TDD（测试驱动开发）方式：先写测试 → 验证失败 → 写实现 → 验证通过 → 提交

### 8.2 Git 工作流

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

### 8.3 Pull Request 流程

1. Fork 本仓库
2. 创建功能分支：`git checkout -b feature/amazing-feature`
3. 编写代码并通过测试：`./gradlew test`
4. 提交代码：`git commit -m 'feat: add amazing feature'`
5. 推送分支：`git push origin feature/amazing-feature`
6. 创建 Pull Request

---

## 九、许可证

本项目采用 [MIT License](https://opensource.org/licenses/MIT) 开源协议。

---

## 十、联系方式

| 联系方式 | 信息 |
|---------|------|
| 项目仓库 | Gitee 仓库地址 |
| 问题反馈 | 在 Gitee Issues 中提交 |
| 作者 | 健行无忧开发团队 |

---

> **预祝各位同学期末顺利，提交优秀的课程作品！** 🎉