# 健行无忧 — 运动指导与公益健身平台

## 项目简介

**健行无忧** 是一个致力于全民健身的综合服务平台。它主要面向中小学生提供有偿的专业运动指导，同时鼓励教练为老年人提供志愿健身指导，旨在构建一个健康、互助的运动社区。

本项目为 **大二下学期综合实践项目**。

---

## 一、系统开发框架分析

### 1. 总体架构：前后端分离 (Frontend-Backend Separation)

系统采用现代 Web 应用主流的 **前后端分离架构**：
- **前端**独立部署，负责 UI 呈现与用户交互
- **后端**以 RESTful API 形式提供数据与服务
- 前后端通过 HTTP/JSON 进行通信，耦合度低，便于独立开发与部署

```
┌─────────────────────────────────────────────────────────┐
│                    客户端 (Browser)                        │
│  ┌───────────────────────────────────────────────────┐  │
│  │            Vue 3 前端应用 (:8081)                   │  │
│  │  ┌─────────┐ ┌──────────┐ ┌───────────────────┐  │  │
│  │  │ 组件层   │ │ 视图层    │ │ 路由/状态管理      │  │  │
│  │  └────┬────┘ └────┬─────┘ └────────┬──────────┘  │  │
│  │       └───────────┴────────────────┘              │  │
│  │                        │ axios HTTP 请求            │  │
│  └────────────────────────┼──────────────────────────┘  │
│                           │                              │
│                  proxy 代理 /api → :8080                  │
└───────────────────────────┼──────────────────────────────┘
                            │
┌───────────────────────────┼──────────────────────────────┐
│             后端 Spring Boot 应用 (:8080)                  │
│  ┌───────────────────────────────────────────────────┐  │
│  │              Controller 层 (REST)                   │  │
│  │  ┌──────────┐ ┌──────┐ ┌────────────┐ ┌──────┐  │  │
│  │  │ Auth     │ │ User │ │ Role       │ │Perm  │  │  │
│  │  │Controller│ │Controller│Controller│ │Controller│  │
│  │  └────┬─────┘ └──┬───┘ └─────┬──────┘ └──┬───┘  │  │
│  │       └──────────┴───────────┴───────────┘       │  │
│  │                Service 层 (业务逻辑)               │  │
│  │  ┌───────────────────────────────────────────┐   │  │
│  │  │  AuthService  │  UserService  │  RoleService│  │  │
│  │  │  PermissionService                          │  │  │
│  │  └──────────────────────┬────────────────────┘   │  │
│  │                         │                         │  │
│  │  ┌──────────────────────┴────────────────────┐   │  │
│  │  │  数据访问层: JPA Repository + MyBatis Mapper│   │  │
│  │  └──────────────────────┬────────────────────┘   │  │
│  │                         │                         │  │
│  │              ┌──────────┴──────────┐              │  │
│  │              │   H2 / MySQL 数据库   │              │  │
│  │              └─────────────────────┘              │  │
│  └───────────────────────────────────────────────────┘  │
│                                                         │
│  ┌───────────────────────────────────────────────────┐  │
│  │  基础设施层                                         │  │
│  │  Spring Security │ JWT  │ Swagger │ 全局异常处理   │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### 2. 后端框架分析

| 维度 | 选型 | 说明 |
|------|------|------|
| **核心框架** | Spring Boot 3.4.3 | 自动配置、起步依赖、内嵌服务器，快速构建生产级应用 |
| **构建工具** | Gradle | 现代化构建工具，依赖管理简洁，支持增量编译 |
| **语言** | Java 17 | LTS 版本，支持 Records、Sealed Classes 等现代语言特性 |
| **ORM/数据访问** | Spring Data JPA + MyBatis 双引擎 | JPA 管理实体关系（多对多映射），MyBatis 负责复杂查询 |
| **数据库** | H2（开发环境）/ MySQL（生产环境） | 开发时使用内存数据库快速启动，生产切换 MySQL |
| **安全框架** | Spring Security + JWT | 无状态认证，BCrypt 密码加密，RBAC 权限模型 |
| **API 文档** | SpringDoc OpenAPI 2.8.0 | 自动生成 Swagger 文档，在线调试 |
| **工具库** | Lombok + Hutool | Lombok 消除模板代码，Hutool 提供通用工具方法 |
| **测试** | JUnit 5 + Spring Security Test | 单元测试 + 安全上下文模拟 |

**后端分层架构**：

```
Controller 层    →  接收 HTTP 请求，参数校验，调用 Service
    ↓
Service 层      →  业务逻辑编排，事务管理
    ↓
Mapper/Repo 层  →  数据持久化（MyBatis XML Mapper + JPA Repository）
    ↓
Model 层       →  实体类（User / Role / Permission）
```

**安全设计**：
- 基于 JWT 的无状态认证，Token 存储在客户端，服务端无需 Session
- 三层权限控制：URL 拦截 → 方法级 `@PreAuthorize` → 菜单/按钮级权限校验
- `PasswordEncoder` 使用 BCrypt 算法，不可逆加密
- 自定义 `JwtAuthenticationFilter` 继承 `OncePerRequestFilter`，每次请求校验 Token

### 3. 前端框架分析

| 维度 | 选型 | 说明 |
|------|------|------|
| **核心框架** | Vue 3 (Composition API) | 响应式数据绑定，组合式 API 更灵活 |
| **构建工具** | Vue CLI 5 | 项目脚手架，开发服务器，构建打包 |
| **开发语言** | JavaScript (ES6+) | 配合 Babel 编译 |
| **包管理** | npm | 依赖管理 |
| **HTTP 代理** | webpack-dev-server proxy | 开发时将 `/api` 请求代理到后端 :8080 |
| **UI 组件** | 自定义组件 + Material Symbols | 图标库，无第三方 UI 框架依赖 |

**前端页面结构**（规划中）：

```
App.vue
├── TaskMarketplace.vue    ← 任务广场（主页）
├── 待开发: 用户中心
├── 待开发: 教练面板
├── 待开发: 管理后台
└── 待开发: 登录/注册
```

**开发体验**：
- 开发服务器端口 `8081`，自动打开浏览器
- 热重载 (HMR)，修改代码即时生效
- ESLint 代码规范检查

### 4. 数据模型分析

采用 **RBAC (Role-Based Access Control)** 权限模型：

```
User ──m:m──> Role ──m:m──> Permission
```

- **User（用户）**：用户名、密码（BCrypt 加密）、邮箱、启用状态
- **Role（角色）**：ADMIN / USER / GUEST，每种角色拥有不同权限集合
- **Permission（权限）**：基于 `resource:action` 格式，如 `user:create`

---

## 二、系统分析

### 1. 用户需求分析

#### 1.1 需求方用户群体分析

本平台的需求方（即发布运动指导需求的用户）可分为三个典型群体，各自的需求特征与商业模式如下：

| 用户群体 | 身份特征 | 核心需求 | 消费模式 | 市场痛点 |
|---------|---------|---------|---------|---------|
| **大学生（核心用户）** | 高校在校生，有体育考试（如体测、体育必修课）、日常健身或寻找运动搭子的需求 | 体育考前突击训练、日常健身指导、球类陪练、健身房伙伴 | **付费模式**，按课时或周期结算 | 校园体育课流于形式，缺乏针对性指导；校外健身房私教价格过高（300-500元/节） |
| **中学生（重要用户）** | 初中生/高中生及家长，面临中考体考或高考体考压力 | 中考体育项目训练（长跑、引体向上、立定跳远等）、高考体育专项强化 | **付费模式**，家长付费意愿强 | 学校体育教学无法兼顾个体差异，体考竞争激烈，"一分压倒千人" |
| **老年人（公益对象）** | 退休老人，有健身养生需求但消费能力有限 | 太极拳、八段锦、广场舞、散步指导等低强度运动 | **公益免费模式**，由教练志愿指导 | 老年人健身市场被忽视，缺乏专业指导，易被虚假保健品/健身课程欺骗 |

#### 1.2 供给方用户群体分析（教练端）

| 用户群体 | 身份特征 | 核心诉求 | 平台价值 |
|---------|---------|---------|---------|
| **体育专业大学生** | 体育院校/师范院校体育专业在校生，课余时间充裕，经济需求强 | 利用专业技能赚取兼职收入，积累教学经验 | 提供生源对接，降低找兼职门槛 |
| **持证专业教练** | 持有国家认证教练资格的社会教练 | 拓展生源渠道，提高课时利用率，增加收入 | 提供稳定获客渠道，平台背书提升信任度 |

**平台盈利模式**：平台从每一笔付费订单中抽取一定比例的 **平台服务费**。服务费率与教练等级挂钩：
- 等级越高，平台抽成比例越低（激励教练提升服务质量与公益参与度）
- 初级教练：抽成 20%
- 高级教练：抽成可低至 10%

#### 1.3 公益积分体系

教练为老年人提供免费志愿指导后，可获得 **公益积分**，积分体系设计如下：

| 功能 | 说明 |
|------|------|
| **获得途径** | 完成公益任务 → 获得公益积分 |
| **教练等级提升** | 累计积分达到阈值 → 教练等级提升（青铜 → 白银 → 黄金 → 钻石） |
| **等级权益① — 权威展示** | 高等级教练在任务广场获得优先曝光和专属标识，增强用户信任感 |
| **等级权益② — 降低抽成** | 等级越高，平台抽成比例越低，教练实收更多 |
| **等级权益③ — 更多接单权** | 高等级教练每日可接单数量上限更高 |
| **积分兑换礼品** | 公益积分可在积分商城兑换运动装备、健康产品等实物礼品 |

> **设计理念**：公益积分将教练的"无偿付出"转化为"可量化的社会资本"，既激励教练参与公益，又通过等级体系实现用户筛选——高等级教练意味着更高的专业度和公益热情，自然成为平台上的头部供给力量。

#### 1.4 特色功能与市场痛点分析

| 市场痛点 | 我们的解决方案 | 特色功能 |
|---------|--------------|---------|
| **大学生找不到合适的运动搭子和教练** | 精准匹配相同学校/区域的教练与学员 | 校园专区 + 按学校筛选教练 |
| **体考季训练需求集中爆发，供给不足** | 体考季专项活动，批量对接体育专业大学生兼职 | 体考冲刺专题 + 短期集训营发布 |
| **老年人健身市场空白，缺少适老化服务** | 纯公益模块，免费对接志愿教练 | 公益专区 + 公益积分体系 |
| **健身私教价格高昂，普通学生难以承受** | 体育专业大学生提供平价指导（约市场价格40%-60%） | 学生教员认证 + 平价专区 |
| **教练获客难，课时空置率高** | 平台统一流量分发，降低教练获客成本 | 智能派单 + 教练等级排名 |
| **公益行为缺乏正向激励，难以持续** | 积分商城 + 等级权益，让公益"有利可图" | 积分商城 + 等级成长体系 |

#### 1.5 用户场景分析

**场景一：大学生体测冲刺**
> 大三学生小李体测在即，1000米跑成绩不达标。在平台发布"1000米两周冲刺训练"任务，体育学院大四学生小王（有田径专项经验）接单，利用课余时间带小李进行间歇跑训练。两周后小李体测通过，小王获得 300 元收入，平台抽取 15% 服务费。

**场景二：中考体育特训**
> 张妈妈的儿子今年初三，中考体育选考引体向上和篮球运球。张妈妈在平台找到认证教练，购买 10 课时训练包，每周六下午训练。教练专业耐心，孩子成绩稳步提升。

**场景三：老年人公益太极课**
> 退休的李爷爷想学太极拳，在平台公益专区发布需求。持有教练证的志愿者刘教练接取任务，每周三上午在公园免费教学。完成后刘教练获得 50 公益积分，等级从青铜升至白银。

**场景四：教练等级成长**
> 健身教练小陈在平台完成 20 单付费任务（收入 8000 元，平台抽成 15%）和 5 单公益任务（获得 300 公益积分），等级从青铜升至白银，抽成比例降至 12%，同时在广场获得"白银教练"专属标识。

### 2. 功能需求分析

#### 2.1 功能模块划分

```
健行无忧平台
│
├── 用户前台模块（面向需求方：大学生/中学生/老年人）
│   ├── 注册与登录
│   │   ├── 用户注册（手机号/邮箱 + 选择用户类别）
│   │   ├── 账号密码登录
│   │   └── JWT 身份认证
│   │
│   ├── 个人中心
│   │   ├── 基础信息管理（头像、昵称、联系方式、用户类别）
│   │   ├── 我的订单（已发布/进行中/已完成）
│   │   └── 收藏的教练
│   │
│   ├── 任务管理
│   │   ├── 发布付费任务（填写需求、设定预算、选择运动分类）
│   │   ├── 发布公益任务（面向老年人，选择公益类型）
│   │   └── 任务状态跟踪（待审核 → 进行中 → 已完成）
│   │
│   ├── 任务广场
│   │   ├── 浏览所有任务（分类筛选：运动类型/价格区间/地区）
│   │   ├── 任务详情查看
│   │   ├── 教练资料查看与联系
│   │   └── 特色专区（体考冲刺 / 平价学生教练 / 公益专区）
│   │
│   └── 评价系统
│       ├── 订单完成后对教练评分
│       ├── 文字评价与标签评价
│       └── 评价影响教练等级排名
│
├── 教练前台模块（面向供给方：体育生/专业教练）
│   ├── 教练入驻与认证
│   │   ├── 提交资质材料（学历证书/教练证/运动员等级证）
│   │   ├── 设置服务项目与收费标准
│   │   ├── 资质审核流程
│   │   └── 个人简介与教学展示
│   │
│   ├── 任务管理
│   │   ├── 任务广场浏览与筛选
│   │   ├── 接取付费任务
│   │   ├── 接取公益任务
│   │   └── 我的任务列表（待确认/进行中/已完成）
│   │
│   ├── 收益管理
│   │   ├── 收入明细（订单金额 → 平台抽成 → 实收金额）
│   │   ├── 收益统计（日/周/月报表）
│   │   └── 提现管理
│   │
│   ├── 公益积分与等级
│   │   ├── 公益积分流水
│   │   ├── 当前等级与升级进度
│   │   ├── 等级权益展示
│   │   └── 积分商城兑换礼品
│   │
│   └── 教练数据看板
│       ├── 接单数量统计
│       ├── 学员评价汇总
│       ├── 好评率/复购率
│       └── 排名与曝光数据
│
└── 管理后台模块（面向平台运营）
    ├── 任务审核
    │   ├── 待审核任务列表
    │   ├── 任务分类审核与发布
    │   └── 违规任务下架处理
    │
    ├── 用户管理
    │   ├── 用户信息管理
    │   ├── 教练资质审核
    │   ├── 用户类别统计（大学生/中学生/老年人/教练）
    │   └── 账号封禁/解封
    │
    ├── 系统管理
    │   ├── 角色与权限管理 (RBAC)
    │   ├── 系统日志查看
    │   └── 数据统计概览（订单量/营收/用户增长）
    │
    └── 运营管理
        ├── 教练等级配置（等级阈值/抽成比例/权益设置）
        ├── 积分商城管理（商品上架/下架/库存管理）
        └── 公益专区管理
```

#### 2.2 核心功能用例说明

**用例 1：用户注册**
- 前置条件：无
- 主流程：填写用户名、密码、邮箱 → 选择用户类别（大学生/中学生/老年人/教练）→ 系统校验 → 创建用户（默认 ROLE_USER）→ 返回成功
- 后置条件：用户可登录系统

**用例 2：用户登录**
- 前置条件：用户已注册
- 主流程：提交用户名/密码 → 系统校验 → 生成 JWT Token → 返回 Token
- 后置条件：客户端持有 Token，后续请求携带 Token 访问受保护资源

**用例 3：发布付费任务**
- 前置条件：用户已登录，且用户类别为大学生或中学生
- 主流程：填写任务信息（标题、运动分类、预算、期望时间地点）→ 提交 → 进入待审核状态
- 后置条件：审核员可见待审核任务，审核通过后在任务广场展示

**用例 4：发布公益任务**
- 前置条件：老年人用户已登录，或家属代为发布
- 主流程：填写任务信息（运动类型、时间、地点、特殊需求）→ 确认免费 → 提交 → 进入公益专区
- 后置条件：任务在公益专区展示，教练可查看并接取

**用例 5：教练接单**
- 前置条件：教练已通过资质审核
- 主流程：浏览任务广场 → 查看任务详情 → 点击接单 → 任务发布者确认 → 状态变更为进行中
- 后置条件：任务进入执行阶段，订单记录生成

**用例 6：任务完成与评价**
- 前置条件：教练已完成线下指导
- 主流程：双方确认完成 → 平台计算服务费并自动结算 → 发布者对教练进行评分和文字评价
- 后置条件：教练获得收入（扣除平台抽成），用户任务标记为已完成

**用例 7：教练等级晋升**
- 前置条件：教练拥有至少一条公益任务完成记录
- 主流程：累计公益积分达到等级阈值 → 系统自动升级 → 教练获得对应等级权益
- 后置条件：教练抽成比例下调，获得等级标识和更多接单权限

### 3. 非功能需求分析

#### 3.1 安全性 (Security)

| 需求 | 实现方案 |
|------|---------|
| **身份认证** | JWT Token 认证，Token 过期机制（24 小时） |
| **密码安全** | BCrypt 加密存储，不可逆哈希 |
| **权限控制** | Spring Security 三层拦截（URL + 方法注解 + 数据权限） |
| **API 防护** | CSRF 禁用（Token 机制天然防 CSRF）、无 Session 会话 |
| **数据校验** | `@Valid` / `@NotBlank` / `@Email` 等 Bean Validation 注解 |
| **安全头** | XSS 防护、frameOptions 同源策略 |

#### 3.2 可维护性 (Maintainability)

| 需求 | 实现方案 |
|------|---------|
| **代码规范** | 统一包结构 `api/{module}/{layer}`，Lombok 减少模板代码 |
| **API 统一** | 统一响应格式 `ApiResponse<T>`，全局异常处理 |
| **文档规范** | Swagger 自动生成 API 文档，在线调试 |
| **日志规范** | SLF4J + Logback，分级日志输出 |
| **测试覆盖** | JUnit 5 单元测试，Spring Security Test 安全测试 |

#### 3.3 性能与可扩展性 (Performance & Scalability)

| 需求 | 实现方案 |
|------|---------|
| **无状态设计** | JWT 无状态认证，服务器不存储 Session，易于水平扩展 |
| **连接池** | HikariCP 连接池（Spring Boot 默认） |
| **懒加载** | JPA FetchType.LAZY 避免 N+1 查询 |
| **前端代理** | webpack-dev-server proxy 减少跨域开销 |
| **按需加载** | 前端路由懒加载（后续引入 vue-router 可配置） |

#### 3.4 可用性与易用性 (Usability)

| 需求 | 实现方案 |
|------|---------|
| **响应式设计** | Tailwind CSS 类名实现的响应式布局（移动端/桌面端）|
| **UI 一致性** | Material Design 设计语言，Material Symbols 图标 |
| **即时反馈** | 操作加载状态、成功/错误提示（后续完善）|
| **错误引导** | 全局异常处理返回友好错误信息 |

#### 3.5 数据库与数据一致性

| 需求 | 实现方案 |
|------|---------|
| **数据库切换** | Spring Profile 机制：`default` → H2 内存库 / `mysql` → MySQL |
| **表结构管理** | 手动维护 `schema.sql` + `data.sql`，`ddl-auto: none` |
| **数据初始化** | `data.sql` 预置 admin/user/guest 三个测试账户 |
| **级联操作** | JPA CascadeType.ALL 维护 User ↔ Role ↔ Permission 关联 |

---

## 三、系统设计

### 1. 系统总体框架设计

#### 1.1 系统分层架构

系统采用 **四层架构**，从底至上分为：数据持久层 → 业务服务层 → 接口控制层 → 前端展示层。

```
┌──────────────────────────────────────────────────────────────────┐
│                      前端展示层 (Presentation Layer)                │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  Vue 3 SPA                                                 │  │
│  │  ┌──────────┐ ┌─────────────┐ ┌──────────┐ ┌─────────┐  │  │
│  │  │ 认证页面  │ │ 任务广场页面 │ │ 教练中心  │ │ 管理后台 │  │  │
│  │  └──────────┘ └─────────────┘ └──────────┘ └─────────┘  │  │
│  │  ┌───────────────────────────────────────────────────┐  │  │
│  │  │  Vue Router (页面路由)  │  Pinia (状态管理)         │  │  │
│  │  └───────────────────────────────────────────────────┘  │  │
│  │  ┌───────────────────────────────────────────────────┐  │  │
│  │  │  Axios (HTTP 客户端) → 拦截器 → JWT Token 注入     │  │  │
│  │  └───────────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────────────┘  │
└──────────────────────────┬───────────────────────────────────────┘
                           │ RESTful API (JSON)
                           │
┌──────────────────────────┴───────────────────────────────────────┐
│                      接口控制层 (Controller Layer)                  │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  Spring Boot REST Controllers                              │  │
│  │  ┌─────┐ ┌──────┐ ┌───────┐ ┌────┐ ┌─────┐ ┌──────┐   │  │
│  │  │Auth │ │User  │ │Task   │ │Order│ │Coach│ │Admin │   │  │
│  │  │Ctrl │ │Ctrl  │ │Ctrl   │ │Ctrl │ │Ctrl │ │Ctrl  │   │  │
│  │  └─────┘ └──────┘ └───────┘ └────┘ └─────┘ └──────┘   │  │
│  │  ┌───────────────────────────────────────────────────┐  │  │
│  │  │  全局: 统一响应 | 全局异常处理 | JWT 过滤器 | 参数校验 │  │  │
│  │  └───────────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────────────┘  │
└──────────────────────────┬───────────────────────────────────────┘
                           │
┌──────────────────────────┴───────────────────────────────────────┐
│                      业务服务层 (Service Layer)                     │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  Spring Service Beans                                      │  │
│  │  ┌──────────┐ ┌───────────┐ ┌──────────┐ ┌─────────────┐ │  │
│  │  │AuthService│ │UserService│ │TaskService│ │OrderService │ │  │
│  │  └──────────┘ └───────────┘ └──────────┘ └─────────────┘ │  │
│  │  ┌──────────┐ ┌──────────────┐ ┌──────────────────────┐  │  │
│  │  │Coach     │ │PointsService │ │ReviewService          │  │  │
│  │  │Service   │ │              │ │                       │  │  │
│  │  └──────────┘ └──────────────┘ └──────────────────────┘  │  │
│  │  ┌───────────────────────────────────────────────────┐  │  │
│  │  │  横切关注点: @Transactional 事务管理 | @Cacheable 缓存 │  │  │
│  │  └───────────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────────────┘  │
└──────────────────────────┬───────────────────────────────────────┘
                           │
┌──────────────────────────┴───────────────────────────────────────┐
│                      数据持久层 (Persistence Layer)                 │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  JPA Repository + MyBatis Mapper                          │  │
│  │  ┌────────────────────────────────────────────────────┐   │  │
│  │  │  基础数据: UserRepo | RoleRepo | PermissionRepo   │   │  │
│  │  ├────────────────────────────────────────────────────┤   │  │
│  │  │  业务数据: TaskMapper | OrderMapper | CoachMapper │   │  │
│  │  │            ReviewMapper | PointsMapper            │   │  │
│  │  └────────────────────────────────────────────────────┘   │  │
│  └───────────────────────────────────────────────────────────┘  │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  数据库: H2 (开发) / MySQL (生产)                          │  │
│  └───────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────┘
```

#### 1.2 系统模块划分

从功能域角度，系统分为 **7 大核心模块**：

```
┌────────────────────────────────────────────────────────────────────┐
│                        健行无忧平台                                   │
├────────────┬───────────┬───────────┬──────────┬─────────┬─────────┤
│  认证模块   │ 用户模块   │ 任务模块   │ 订单模块  │ 教练模块 │ 积分模块 │
│           │           │           │          │         │         │
│ 登录/注册  │ 个人信息   │ 任务CRUD  │ 订单流程  │ 资质审核 │ 积分获得 │
│ JWT 签发   │ 分类管理   │ 任务广场   │ 状态流转  │ 等级管理 │ 积分消耗 │
│ Token 校验 │ 收藏教练   │ 分类筛选   │ 费用结算  │ 抽成计算 │ 礼品兑换 │
│           │           │ 公益专区   │ 评价系统  │ 数据看板 │ 等级联动 │
└───────────┴───────────┴───────────┴──────────┴─────────┴─────────┘
┌────────────────────────────────────────────────────────────────────┐
│                       管理后台模块 (Admin)                           │
│              任务审核 | 用户管理 | 教练审核 | 等级配置 | 积分商城      │
└────────────────────────────────────────────────────────────────────┘
```

#### 1.3 后端包结构规划

```
cn.edu.swu.je
├── api/
│   ├── auth/              # 认证模块（已有）
│   ├── users/             # 用户管理（已有，扩展）
│   ├── roles/             # 角色管理（已有）
│   ├── permissions/       # 权限管理（已有）
│   ├── tasks/             # 任务模块（新增）
│   │   ├── controller/    # TaskController
│   │   ├── service/       # TaskService
│   │   └── dto/           # TaskRequest / TaskResponse
│   ├── orders/            # 订单模块（新增）
│   ├── coaches/           # 教练模块（新增）
│   ├── points/            # 积分模块（新增）
│   └── admin/             # 管理后台（新增）
├── common/                # 公共组件（已有）
├── config/                # 配置类（已有）
├── enums/                 # 枚举（已有，扩展）
├── mapper/                # MyBatis Mapper（已有，扩展）
├── model/                 # JPA 实体（已有，扩展）
└── security/              # 安全组件（已有）
```

### 2. 功能设计

#### 2.1 前端功能设计（页面路由规划）

```
路由路径                    页面组件              功能说明
─────────────────────────────────────────────────────────────
/                          TaskMarketplace.vue   任务广场（首页）
/login                     LoginView.vue         登录页面
/register                  RegisterView.vue      注册页面

/center                    UserCenter.vue        用户个人中心
/center/orders             UserOrders.vue        我的订单列表
/center/favorites          UserFavorites.vue      收藏的教练

/tasks/new                 TaskCreate.vue        发布任务
/tasks/:id                 TaskDetail.vue        任务详情

/coach/register            CoachRegister.vue     教练入驻申请
/coach/dashboard           CoachDashboard.vue     教练数据看板
/coach/tasks               CoachTasks.vue        教练任务列表
/coach/income              CoachIncome.vue       收益管理
/coach/points              CoachPoints.vue       公益积分与等级
/coach/shop                PointsShop.vue        积分商城

/admin/tasks               AdminTasks.vue        任务审核管理
/admin/users               AdminUsers.vue        用户管理
/admin/coaches             AdminCoaches.vue      教练资质审核
/admin/levels              AdminLevels.vue       等级配置
/admin/shop                AdminShop.vue         积分商城管理
```

#### 2.2 后端功能设计（API 接口规划）

| 模块 | 请求方式 | 接口路径 | 功能说明 | 权限 |
|------|---------|---------|---------|------|
| **认证** | POST | `/api/auth/register` | 用户注册 | 公开 |
| | POST | `/api/auth/login` | 用户登录 | 公开 |
| **用户** | GET | `/api/users/me` | 获取当前用户信息 | 认证 |
| | PUT | `/api/users/me` | 更新个人信息 | 认证 |
| | GET | `/api/users/{id}` | 查看用户公开信息 | 认证 |
| **任务** | POST | `/api/tasks` | 发布任务 | 认证 |
| | GET | `/api/tasks` | 任务广场列表（分页+筛选） | 认证 |
| | GET | `/api/tasks/{id}` | 任务详情 | 认证 |
| | PUT | `/api/tasks/{id}` | 更新任务 | 认证（本人） |
| | DELETE | `/api/tasks/{id}` | 删除任务 | 认证（本人） |
| | GET | `/api/tasks/featured` | 特色专区（体考/公益/平价） | 认证 |
| **订单** | POST | `/api/orders` | 教练接单 | 认证（教练） |
| | GET | `/api/orders` | 我的订单列表 | 认证 |
| | GET | `/api/orders/{id}` | 订单详情 | 认证 |
| | PUT | `/api/orders/{id}/status` | 更新订单状态 | 认证 |
| **教练** | POST | `/api/coaches/apply` | 提交入驻申请 | 认证 |
| | GET | `/api/coaches/profile` | 获取教练档案 | 认证（教练） |
| | PUT | `/api/coaches/profile` | 更新教练档案 | 认证（教练） |
| | GET | `/api/coaches/{id}` | 查看教练公开信息 | 认证 |
| | GET | `/api/coaches/ranking` | 教练等级排名 | 认证 |
| **评价** | POST | `/api/reviews` | 提交评价 | 认证 |
| | GET | `/api/reviews/task/{taskId}` | 查看任务评价 | 认证 |
| **积分** | GET | `/api/points/my` | 我的积分流水 | 认证 |
| | GET | `/api/points/level` | 当前等级与升级进度 | 认证 |
| | GET | `/api/points/shop` | 积分商品列表 | 认证 |
| | POST | `/api/points/exchange` | 积分兑换商品 | 认证 |
| **管理后台** | GET | `/api/admin/tasks/pending` | 待审核任务列表 | ADMIN |
| | PUT | `/api/admin/tasks/{id}/approve` | 审核通过任务 | ADMIN |
| | PUT | `/api/admin/tasks/{id}/reject` | 审核驳回任务 | ADMIN |
| | GET | `/api/admin/users` | 用户管理列表 | ADMIN |
| | PUT | `/api/admin/users/{id}/status` | 封禁/解封用户 | ADMIN |
| | GET | `/api/admin/coaches/pending` | 待审核教练列表 | ADMIN |
| | PUT | `/api/admin/coaches/{id}/approve` | 审核通过教练 | ADMIN |
| | PUT | `/api/admin/levels` | 等级配置管理 | ADMIN |
| | POST/PUT/DELETE | `/api/admin/shop/goods` | 积分商品CRUD | ADMIN |

### 3. 数据库设计

#### 3.1 概念结构设计（E-R 模型）

##### 3.1.1 系统全局 E-R 图

```
┌───────────┐      发布       ┌───────────┐
│           │────────────────→│           │
│   用户     │                │    任务    │
│  (User)   │←───────────────│  (Task)   │
│           │    拥有(订单)    │           │
└─────┬─────┘                └─────┬─────┘
      │                            │
      │ 拥有                       │ 属于
      ▼                            ▼
┌───────────┐                ┌───────────┐
│ 积分记录   │                │    订单    │
│(PointsRec)│                │  (Order)  │
└───────────┘                └─────┬─────┘
                                   │
                          ┌────────┴────────┐
                          │                 │
                     ┌────┴────┐     ┌──────┴──┐
                     │   评价   │     │ 教练档案  │
                     │ (Review)│     │(CoachPro)│
                     └─────────┘     └────┬─────┘
                                          │
                                          │ 属于
                                          ▼
                                    ┌───────────┐
                                    │ 教练等级   │
                                    │(CoachLevel)│
                                    └───────────┘

┌───────────┐     兑换记录     ┌───────────┐
│ 积分商品   │←───────────────│ 积分记录   │
│(PointsGoods)│               │(PointsRec)│
└───────────┘                └───────────┘
```

##### 3.1.2 各实体属性定义

**用户 (User)**
```
User (用户)
├── id: BIGINT (PK)                    // 用户ID
├── username: VARCHAR(50)              // 用户名（唯一）
├── password: VARCHAR(255)             // 登录密码（BCrypt加密）
├── email: VARCHAR(100)                // 邮箱
├── phone: VARCHAR(20)                 // 手机号
├── avatar: VARCHAR(255)               // 头像URL
├── user_category: VARCHAR(20)         // 用户类别 (COLLEGE_STUDENT / MIDDLE_SCHOOL / ELDERLY / COACH)
├── enabled: BOOLEAN                   // 账号是否启用
├── created_at: TIMESTAMP              // 创建时间
└── updated_at: TIMESTAMP              // 更新时间
```

**教练档案 (CoachProfile)**
```
CoachProfile (教练档案)
├── id: BIGINT (PK)                    // 档案ID
├── user_id: BIGINT (FK→User)          // 关联用户ID (1:1)
├── real_name: VARCHAR(50)             // 真实姓名
├── id_card: VARCHAR(18)               // 身份证号
├── certification: TEXT                // 资质证书（JSON存储多证书信息）
├── specialties: VARCHAR(255)          // 擅长运动项目
├── years_exp: INT                     // 从业年限
├── biography: TEXT                    // 个人简介
├── status: VARCHAR(20)                // 审核状态 (PENDING / APPROVED / REJECTED)
├── points: INT                        // 公益积分累计
├── level_id: BIGINT (FK→CoachLevel)   // 当前等级
├── total_orders: INT                  // 总接单数
├── completion_rate: DECIMAL(5,2)      // 完成率(%)
├── created_at: TIMESTAMP
└── updated_at: TIMESTAMP
```

**教练等级 (CoachLevel)**
```
CoachLevel (教练等级)
├── id: BIGINT (PK)                    // 等级ID
├── name: VARCHAR(50)                  // 等级名称 (青铜 / 白银 / 黄金 / 钻石)
├── min_points: INT                    // 所需最小公益积分
├── commission_rate: DECIMAL(5,2)      // 平台抽成比例(%)
├── max_daily_orders: INT              // 每日最大接单数
├── benefits: TEXT                     // 权益说明
└── created_at: TIMESTAMP
```

**任务 (Task)**
```
Task (任务)
├── id: BIGINT (PK)                    // 任务ID
├── publisher_id: BIGINT (FK→User)     // 发布者ID
├── title: VARCHAR(200)                // 任务标题
├── description: TEXT                  // 任务描述
├── category: VARCHAR(50)              // 运动分类 (BASKETBALL / YOGA / RUNNING / TAIJI 等)
├── type: VARCHAR(20)                  // 任务类型 (PAID / FREE)
├── budget: DECIMAL(10,2)              // 预算金额（付费任务）
├── location: VARCHAR(200)             // 期望地点
├── scheduled_date: DATE               // 期望日期
├── status: VARCHAR(20)                // 状态 (PENDING / APPROVED / OPEN / IN_PROGRESS / COMPLETED / CANCELLED)
├── version: INT                       // 乐观锁版本号
├── created_at: TIMESTAMP
└── updated_at: TIMESTAMP
```

**订单 (Order)**
```
Order (订单)
├── id: BIGINT (PK)                    // 订单ID
├── task_id: BIGINT (FK→Task) UNIQUE   // 关联任务ID (一对一约束)
├── coach_profile_id: BIGINT (FK→CoachProfile) // 接单教练ID
├── status: VARCHAR(20)                // 状态 (PENDING / CONFIRMED / IN_PROGRESS / COMPLETED / CANCELLED)
├── amount: DECIMAL(10,2)              // 订单金额
├── service_fee: DECIMAL(10,2)         // 平台服务费
├── coach_income: DECIMAL(10,2)        // 教练实收
├── completed_at: TIMESTAMP            // 完成时间
├── created_at: TIMESTAMP
└── updated_at: TIMESTAMP
```

**评价 (Review)**
```
Review (评价)
├── id: BIGINT (PK)                    // 评价ID
├── order_id: BIGINT (FK→Order) UNIQUE // 关联订单ID (一对一)
├── reviewer_id: BIGINT (FK→User)      // 评价者ID（任务发布者）
├── rating: INT                        // 评分 (1-5)
├── content: TEXT                      // 评价内容
└── created_at: TIMESTAMP
```

**积分记录 (PointsRecord)**
```
PointsRecord (积分记录)
├── id: BIGINT (PK)                    // 记录ID
├── user_id: BIGINT (FK→User)          // 用户ID（教练）
├── points: INT                        // 变动积分数（正=获得，负=消耗）
├── type: VARCHAR(20)                  // 变动类型 (EARN / SPEND)
├── source: VARCHAR(100)               // 来源描述
├── reference_id: BIGINT               // 关联业务ID（如公益任务ID / 订单ID）
└── created_at: TIMESTAMP
```

**积分商品 (PointsGoods)**
```
PointsGoods (积分商品)
├── id: BIGINT (PK)                    // 商品ID
├── name: VARCHAR(100)                 // 商品名称
├── points_required: INT               // 所需积分
├── stock: INT                         // 库存
├── image: VARCHAR(255)                // 商品图片
├── description: TEXT                  // 商品描述
├── is_active: BOOLEAN                 // 是否上架
└── created_at: TIMESTAMP
```

##### 3.1.3 实体间关系总结

| 实体A | 关系 | 实体B | 说明 |
|-------|------|-------|------|
| User (1) | ← 拥有 → | CoachProfile (1) | 一对一，一个用户最多有一个教练档案 |
| CoachProfile (N) | ← 属于 → | CoachLevel (1) | 多对一，多个教练可处于同一等级 |
| User (1) | ← 发布 → | Task (N) | 一对多，一个用户可发布多个任务 |
| Task (1) | ← 产生 → | Order (1) | 一对一，一个任务最多生成一个订单 |
| CoachProfile (1) | ← 拥有 → | Order (N) | 一对多，一个教练可有多个订单 |
| Order (1) | ← 对应 → | Review (1) | 一对一，一个订单最多有一条评价 |
| User (1) | ← 拥有 → | Review (N) | 一对多，一个用户可写多条评价 |
| User (1) | ← 拥有 → | PointsRecord (N) | 一对多，一个用户有多条积分记录 |
| PointsGoods (1) | ← 兑换 → | PointsRecord (N) | 一对多，一个商品可被多次兑换 |
| User (N) | ← 关联 → | Role (N) | 多对多（已有RBAC模型）|

#### 3.2 逻辑结构设计（关系模式）

将上述 E-R 模型转换为关系模式（主键加下划线，外键用 → 表示）：

**users** (id, username, password, email, phone, avatar, user_category, enabled, created_at, updated_at)

**coach_profiles** (id, **user_id** → users(id), real_name, id_card, certification, specialties, years_exp, biography, status, points, **level_id** → coach_levels(id), total_orders, completion_rate, created_at, updated_at)

**coach_levels** (id, name, min_points, commission_rate, max_daily_orders, benefits, created_at)

**tasks** (id, **publisher_id** → users(id), title, description, category, type, budget, location, scheduled_date, status, **version**, created_at, updated_at)

**orders** (id, **task_id** → tasks(id), **coach_profile_id** → coach_profiles(id), status, amount, service_fee, coach_income, completed_at, created_at, updated_at)

**reviews** (id, **order_id** → orders(id), **reviewer_id** → users(id), rating, content, created_at)

**points_records** (id, **user_id** → users(id), points, type, source, reference_id, created_at)

**points_goods** (id, name, points_required, stock, image, description, is_active, created_at)

> 注：现有的 RBAC 表（roles, permissions, user_role, role_permission）保持不变。其中 `users` 表新增 `phone`, `avatar`, `user_category` 三个字段。`tasks` 表新增 `version` 字段用于乐观锁并发控制。

#### 3.3 物理结构设计

##### 3.3.1 建表 SQL（适用于 H2 / MySQL）

```sql
-- ============================================================
-- 扩展用户表（在原有 users 表基础上新增字段）
-- 原有字段: id, username, password, email, enabled, created_at, updated_at
-- 新增字段: phone, avatar, user_category
-- ============================================================

-- ============================================================
-- 教练等级表（新增）
-- ============================================================
CREATE TABLE coach_levels (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    min_points INT NOT NULL DEFAULT 0,
    commission_rate DECIMAL(5,2) NOT NULL DEFAULT 20.00,
    max_daily_orders INT NOT NULL DEFAULT 5,
    benefits TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- 教练档案表（新增）
-- ============================================================
CREATE TABLE coach_profiles (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    real_name VARCHAR(50),
    id_card VARCHAR(18),
    certification TEXT,
    specialties VARCHAR(255),
    years_exp INT DEFAULT 0,
    biography TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',
    points INT DEFAULT 0,
    level_id BIGINT,
    total_orders INT DEFAULT 0,
    completion_rate DECIMAL(5,2) DEFAULT 100.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (level_id) REFERENCES coach_levels(id) ON DELETE SET NULL
);

-- ============================================================
-- 任务表（新增，含 version 乐观锁字段）
-- ============================================================
CREATE TABLE tasks (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    publisher_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50),
    type VARCHAR(20) NOT NULL DEFAULT 'PAID',
    budget DECIMAL(10,2),
    location VARCHAR(200),
    scheduled_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (publisher_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- 订单表（新增，task_id 唯一约束防止重复接单）
-- ============================================================
CREATE TABLE orders (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    task_id BIGINT NOT NULL UNIQUE,
    coach_profile_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    amount DECIMAL(10,2),
    service_fee DECIMAL(10,2),
    coach_income DECIMAL(10,2),
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    FOREIGN KEY (coach_profile_id) REFERENCES coach_profiles(id) ON DELETE CASCADE
);

-- ============================================================
-- 评价表（新增）
-- ============================================================
CREATE TABLE reviews (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    reviewer_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    content TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- 积分记录表（新增）
-- ============================================================
CREATE TABLE points_records (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INT NOT NULL,
    type VARCHAR(20) NOT NULL,
    source VARCHAR(100),
    reference_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- 积分商品表（新增）
-- ============================================================
CREATE TABLE points_goods (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    points_required INT NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    image VARCHAR(255),
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

##### 3.3.2 索引设计

```sql
-- 用户表：按用户名查询（登录）
CREATE INDEX idx_users_username ON users(username);

-- 教练档案：按用户ID查询、按等级分组统计
CREATE INDEX idx_coach_profiles_user_id ON coach_profiles(user_id);
CREATE INDEX idx_coach_profiles_level_id ON coach_profiles(level_id);
CREATE INDEX idx_coach_profiles_status ON coach_profiles(status);

-- 任务表：按发布者查询、按状态和分类筛选（任务广场核心查询）
CREATE INDEX idx_tasks_publisher_id ON tasks(publisher_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_category ON tasks(category);
CREATE INDEX idx_tasks_type ON tasks(type);
CREATE INDEX idx_tasks_status_category ON tasks(status, category);  -- 复合索引：任务广场筛选

-- 订单表：按教练查询、按任务查询
CREATE INDEX idx_orders_coach_profile_id ON orders(coach_profile_id);
CREATE INDEX idx_orders_task_id ON orders(task_id);
CREATE INDEX idx_orders_status ON orders(status);

-- 评价表：按订单查询
CREATE INDEX idx_reviews_order_id ON reviews(order_id);
CREATE INDEX idx_reviews_reviewer_id ON reviews(reviewer_id);

-- 积分记录：按用户查询
CREATE INDEX idx_points_records_user_id ON points_records(user_id);

-- 积分商品：按上架状态筛选
CREATE INDEX idx_points_goods_active ON points_goods(is_active);
```

##### 3.3.3 初始数据（预置教练等级）

```sql
-- 预置教练等级
INSERT INTO coach_levels (name, min_points, commission_rate, max_daily_orders, benefits) VALUES
('青铜', 0,     20.00, 3, '基础等级，平台抽成20%，每日最多接3单'),
('白银', 100,   15.00, 5, '公益积分达100，平台抽成降至15%，每日最多接5单，白银专属标识'),
('黄金', 300,   12.00, 8, '公益积分达300，平台抽成降至12%，每日最多接8单，优先曝光'),
('钻石', 500,   10.00, 10,'公益积分达500，平台抽成降至10%，每日最多接10单，首页推荐位');
```

---

## 四、技术栈一览

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.4.3 |
| JDK | Java | 17 |
| 构建工具 | Gradle | - |
| ORM | Spring Data JPA + MyBatis | 3.0.3 |
| 数据库（开发） | H2 | - |
| 数据库（生产） | MySQL | 8.0 |
| 安全 | Spring Security + JWT (jjwt) | 0.12.5 |
| API 文档 | SpringDoc OpenAPI | 2.8.0 |
| 前端框架 | Vue 3 | 3.2.13 |
| 前端 CLI | Vue CLI | 5.0 |
| 开发工具 | IDEA + VS Code | - |

---

## 五、开发环境要求

- **JDK**: 17 或更高版本
- **Node.js**: 16.x 或更高版本
- **MySQL**: 8.0（生产环境，开发环境自动使用 H2）
- **IDE**: IntelliJ IDEA（后端）/ VS Code（前端）

---

## 六、快速启动

### 后端

```bash
cd backend

# 开发模式（H2 内存数据库）
./gradlew bootRun

# MySQL 生产模式
./gradlew bootRun --args='--spring.profiles.active=mysql'

# 运行测试
./gradlew test
```

### 前端

```bash
cd frontend

npm install     # 安装依赖
npm run serve   # 启动开发服务器（localhost:8081）
npm run build   # 生产构建
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | http://localhost:8081 |
| 后端 API | http://localhost:8080/api |
| Swagger 文档 | http://localhost:8080/swagger-ui.html |
| H2 控制台 | http://localhost:8080/h2-console |

---

## 七、项目结构

```
demo/
├── backend/                    # Spring Boot 后端
│   └── src/main/java/cn/edu/swu/rbac/
│       ├── api/                # 业务模块
│       │   ├── auth/           # 认证模块（登录、注册）
│       │   ├── users/          # 用户管理
│       │   ├── roles/          # 角色管理
│       │   ├── permissions/    # 权限管理
│       │   ├── tasks/          # 任务模块（待建）
│       │   ├── orders/         # 订单模块（待建）
│       │   ├── coaches/        # 教练模块（待建）
│       │   ├── points/         # 积分模块（待建）
│       │   └── admin/          # 管理后台（待建）
│       ├── common/             # 公共响应、全局异常处理
│       ├── config/             # 安全配置、JWT 配置、Swagger 配置
│       ├── enums/              # 枚举定义
│       ├── mapper/             # MyBatis 映射接口
│       ├── model/              # JPA 实体
│       └── security/           # JWT 认证过滤器、Token 提供者
│
├── frontend/                   # Vue 3 前端
│   └── src/
│       ├── App.vue             # 根组件
│       ├── main.js             # 入口
│       └── components/
│           ├── HelloWorld.vue  # 示例组件
│           └── TaskMarketplace.vue  # 任务广场（原型）
│
├── ProjectDescription/         # 项目文档
└── reports/                    # 实验报告
```

---

## 八、系统实现

### 1. 用户客户端设计与实现

用户客户端面向三类需求方用户（大学生、中学生、老年人），提供注册登录、任务发布、任务广场浏览等核心功能。

#### 1.1 用户注册模块

**功能描述**：新用户选择身份类别（大学生/中学生/老年人）并填写基本信息完成注册，注册成功后自动跳转登录。

**核心流程（序列图）**：

```plantuml
@startuml
actor "用户" as User
participant "RegisterView.vue" as FE
participant "AuthController" as Ctrl
participant "AuthService" as Svc
database "User(DB)" as DB

User -> FE: 1.填写注册信息\n(用户名/密码/邮箱/用户类别)
FE -> Ctrl: 2.POST /api/auth/register
Ctrl -> Ctrl: 3.参数校验 (@Valid)
Ctrl -> Svc: 4.调用注册服务
Svc -> DB: 5.检查用户名唯一性
DB --> Svc: 返回结果
Svc -> Svc: 6.BCrypt加密密码
Svc -> DB: 7.创建用户记录
DB --> Svc: 返回User实体
Svc --> Ctrl: ApiResponse(success=true)
Ctrl --> FE: ApiResponse(success=true)
FE --> User: 显示注册成功\n跳转到登录页
@enduml
```

**核心代码逻辑**：
- 前端：`RegisterView.vue` 收集表单数据，调用 `POST /api/auth/register`
- 后端：`AuthController.register()` → `AuthService.register()` → BCrypt 加密 → UserRepository 保存
- 数据校验：用户名唯一性检查、密码长度 6-255、邮箱格式校验

#### 1.2 用户登录与 JWT 认证模块

**功能描述**：用户通过用户名/密码登录，服务端验证通过后签发 JWT Token，前端后续请求携带 Token 访问受保护资源。

**核心流程（序列图）**：

```plantuml
@startuml
actor "用户" as User
participant "LoginView.vue" as FE
participant "AuthController" as Ctrl
participant "AuthService" as Svc
participant "JwtTokenProvider" as JWT
database "User(DB)" as DB

== 登录流程 ==
User -> FE: 1.输入用户名+密码
FE -> Ctrl: 2.POST /api/auth/login
Ctrl -> Svc: 3.AuthenticationManager\n.authenticate()
Svc -> DB: 4.查询用户+校验BCrypt密码
DB --> Svc: 返回用户信息
Svc --> Ctrl: Authentication对象
Ctrl -> JWT: 5.生成JWT Token
JWT -> JWT: 6.签名Token (HMAC-SHA256)
JWT --> Ctrl: JWT Token字符串
Ctrl --> FE: {token, userInfo}
FE -> User: 保存Token到localStorage\n跳转首页

== 后续请求 ==
User -> FE: 7.发送API请求\n(Authorization: Bearer xxx)
FE -> Ctrl: /api/xxx 携带Token
Ctrl -> JWT: 8.JwtAuthenticationFilter\n解析校验Token
JWT --> Ctrl: Authentication\n注入SecurityContext
Ctrl --> Ctrl: 9.放行到目标Controller
Ctrl --> FE: 返回业务数据
FE --> User: 渲染页面
@enduml
```

**核心代码逻辑**：
- 前端：`LoginView.vue` → 保存 JWT 到 `localStorage` → Axios 拦截器注入 `Authorization: Bearer {token}`
- 后端：`JwtAuthenticationFilter` 每次请求拦截 → `JwtTokenProvider.validateToken()` → 解析 Claims → 设置 `SecurityContextHolder`
- 安全配置：`SecurityConfig` 放行 `/api/auth/**`，其余 API 需要认证

#### 1.3 任务发布模块

**功能描述**：已登录用户填写任务信息（标题、描述、运动分类、预算金额等），提交后进入平台审核流程。

**核心流程（序列图）**：

```plantuml
@startuml
actor "用户" as User
participant "TaskCreate.vue" as FE
participant "TaskController" as Ctrl
participant "TaskService" as Svc
database "Task(DB)" as DB
actor "Admin" as Admin

User -> FE: 1.填写任务信息\n(标题/分类/预算/地点/时间)
FE -> Ctrl: 2.POST /api/tasks\n(JWT Token in Header)
Ctrl -> Ctrl: 3.从Token提取用户ID
Ctrl -> Svc: 4.调用发布服务
Svc -> Svc: 5.构建Task实体\nstatus=PENDING
Svc -> DB: 6.保存到数据库
DB --> Svc: 返回Task
Svc --> Ctrl: ApiResponse
Ctrl --> FE: 返回任务ID
FE -> User: 显示"提交成功，等待审核"

== 管理员审核 ==
Admin -> Admin: 7.登录后台
Admin -> Svc: 8.查看待审核任务列表
Svc -> DB: 查询PENDING任务
DB --> Svc: 返回列表
Svc --> Admin: 待审核任务
Admin -> Svc: 9.审核通过\nPUT /admin/tasks/{id}/approve
Svc -> DB: 10.status=APPROVED
DB --> Svc: 成功

note right of User: 任务广场可见该任务\n状态: 开放接单
FE -> User: 11.任务广场可见
@enduml
```

**状态流转图**：

```
PENDING(待审核) ──> APPROVED(审核通过) ──> OPEN(开放接单) ──> IN_PROGRESS(进行中) ──> COMPLETED(已完成)
       │                    │                                                           │
       └──> CANCELLED(取消) └──> REJECTED(驳回)                                    评价
```

#### 1.4 任务广场浏览模块

**功能描述**：用户查看所有已审核通过的任务，支持按运动分类、任务类型（付费/公益）、价格区间筛选。

**核心流程（序列图）**：

```plantuml
@startuml
actor "用户" as User
participant "TaskMarketplace.vue" as FE
participant "TaskController" as Ctrl
participant "TaskService" as Svc
database "Task(DB)" as DB

== 初始加载 ==
User -> FE: 1.访问首页
FE -> Ctrl: 2.GET /api/tasks\n?status=OPEN&category=&type=&page=1&size=12
Ctrl -> Svc: 3.调用查询服务
Svc -> DB: 4.分页查询+条件筛选
DB --> Svc: 返回Page数据
Svc --> Ctrl: 分页结果
Ctrl --> FE: 返回任务卡片列表
FE -> User: 渲染任务网格

== 分类筛选 ==
User -> FE: 5.点击"篮球"分类筛选
FE -> Ctrl: 6.GET /api/tasks\n?category=BASKETBALL&status=OPEN
Ctrl -> Svc: 条件查询
Svc -> DB: 按分类+状态查询
DB --> Svc: 结果集
Ctrl --> FE: 刷新列表

== 查看详情 ==
User -> FE: 7.点击任务卡片
FE -> Ctrl: 8.GET /api/tasks/{id}
Ctrl -> Svc: 查询完整信息
Svc -> DB: 查询任务+发布者
DB --> Svc: 完整数据
Ctrl --> FE: 任务详情
FE -> User: 显示任务详情\n发布者信息\n教练列表(如有)
@enduml
```

**前端组件结构**：

```
TaskMarketplace.vue
├── TopAppBar (导航栏)
│   ├── Logo + 站点名称
│   ├── 导航链接 (Marketplace / Dashboard / Admin)
│   ├── 搜索框
│   └── 通知+用户图标
├── 特色Banner区 (Featured Task / 社区数据)
│   ├── 推荐大图Banner
│   ├── 社区影响力卡片 (公益积分)
│   └── 快速统计卡片 (活跃任务/在线教练)
├── 分类筛选栏 (All / Basketball / Soccer / Yoga / 公益)
├── 任务卡片网格
│   ├── 任务卡片 × N
│   │   ├── 封面图 + 任务类型标签(PAID/FREE)
│   │   ├── 标题 + 价格
│   │   ├── 描述摘要
│   │   ├── 位置 + 时间
│   │   └── 操作按钮 (Apply Now / 查看详情)
│   └── 分页控件
└── 底部导航栏 + FAB (发布按钮)
```

> **前端截图占位**：此处将插入任务广场页面、发布任务页面、任务详情页面的实际截图。

---

### 2. 教练客户端设计与实现

教练客户端面向供给方用户（体育专业大学生、持证教练），提供入驻认证、任务接取、收益管理、公益积分等核心功能。

#### 2.1 教练入驻与资质审核

**功能描述**：普通用户申请成为教练，提交资质证明材料，管理员审核通过后方可接单。

**核心流程（序列图）**：

```plantuml
@startuml
actor "教练用户" as Coach
participant "CoachRegister.vue" as FE
participant "CoachController" as Ctrl
participant "CoachService" as Svc
database "CoachProfile(DB)" as DB
actor "Admin" as Admin

Coach -> FE: 1.填写入驻信息\n(真实姓名/身份证/资质证书/擅长项目/个人简介/从业年限)
FE -> Ctrl: 2.POST /api/coaches/apply\n(JWT Token)
Ctrl -> Ctrl: 3.校验当前用户\n是否已有教练档案
Ctrl -> Svc: 4.创建教练档案\nstatus=PENDING
Svc -> DB: 5.保存到数据库
DB --> Svc: 返回档案ID
Svc --> Ctrl: ApiResponse
Ctrl --> FE: "提交成功，等待资质审核"
FE -> Coach: 显示等待审核

== 管理员审核 ==
Admin -> Admin: 6.登录后台
Admin -> Svc: 7.查看待审核教练列表
Svc -> DB: 查询PENDING教练档案+关联用户
DB --> Svc: 返回完整信息
Svc --> Admin: 待审核列表
Admin -> Svc: 8.审核通过\nPUT /admin/coaches/{id}/approve
Svc -> Svc: 9.状态改为APPROVED\n默认等级:青铜
Svc --> DB: 更新数据库
FE -> Coach: 10."恭喜通过审核！"\n可开始接单
@enduml
```

#### 2.2 教练接单流程

**功能描述**：教练浏览任务广场，选择合适任务接单，任务发布者确认后进入进行中状态，完成后结算费用。

**核心流程（序列图）**：

```plantuml
@startuml
actor "教练" as Coach
participant "CoachTasksView.vue" as FE
participant "OrderController" as Ctrl
participant "OrderService" as Svc
database "Task/Order(DB)" as DB
actor "用户(发布者)" as Publisher

== 浏览与接单 ==
Coach -> FE: 1.浏览任务广场\n查看开放任务
FE -> Ctrl: 2.GET /api/tasks?status=OPEN
Ctrl -> Svc: 查询开放任务
Svc -> DB: 查询
DB --> Svc: 任务列表
Ctrl --> FE: 任务列表
FE -> Coach: 显示可接任务

Coach -> FE: 3.点击"接单"按钮
FE -> Ctrl: 4.POST /api/orders {taskId}

== 并发控制关键点 ==
Ctrl -> Svc: 5.加锁校验
note right of Svc
  乐观锁版本检查 + 
  数据库唯一约束双重保障
  防止重复接单
end note
Svc -> DB: 检查task.status=OPEN
Svc -> Svc: 校验:教练资质/每日上限
Svc -> DB: 8.更新任务version+1\nstatus=IN_PROGRESS\n创建订单(status=PENDING)
DB --> Svc: 成功

Svc -> Publisher: 9.通知发布者确认
Publisher -> Svc: 10.确认接单\nPUT /orders/{id}/confirm
Svc -> DB: 11.status=CONFIRMED
Svc --> Ctrl: 订单详情
Ctrl --> FE: 显示"接单成功"
FE -> Coach: 进入进行中列表

== 完成结算 ==
Coach -> FE: 12.双方确认完成
FE -> Ctrl: 13.PUT /api/orders/{id}/complete
Ctrl -> Svc: 14.计算费用
note right of Svc
  service_fee = amount × 抽成率
  coach_income = amount - service_fee
end note
Svc -> DB: 15.status=COMPLETED\n保存费用明细\n教练total_orders+1
DB --> Svc: 成功
Ctrl --> FE: 完成信息
FE -> Coach: 教练实收: ￥X\n平台抽成: ￥Y
@enduml
```

**订单状态流转图**：

```
教练接单                        用户确认                      线下完成
PENDING ──────> CONFIRMED ──────> IN_PROGRESS ──────> COMPLETED
    │                                │                      │
    └──> CANCELLED(教练取消)          └──> CANCELLED(用户取消) 评价
```

#### 2.3 并发控制与锁机制

**问题场景**：当多个教练几乎同时对同一 OPEN 状态的任务点击"接单"时，系统必须保证 **只有一个教练能成功接单**，避免一单多接。

**三层防护策略**：

```plantuml
@startuml
title 接单并发控制 — 三层防护

participant "教练A" as A
participant "教练B" as B
participant "OrderService" as Svc
database "数据库" as DB

== 第一层: 数据库唯一约束 ==
note over DB
  orders.task_id 具有 UNIQUE 约束
  数据库层面保证一个任务
  最多对应一条订单记录
end note

== 第二层: JPA 乐观锁 ==
note over Svc: Task 实体含 @Version version 字段
A -> Svc: 1.读取 Task (version=0)
B -> Svc: 2.读取 Task (version=0)
A -> Svc: 3.提交更新 version=0→1
Svc -> DB: UPDATE tasks SET status='IN_PROGRESS',\nversion=1 WHERE id=? AND version=0
DB --> A: 更新成功 (1 row affected)
B -> Svc: 4.提交更新 version=0→1
Svc -> DB: UPDATE tasks SET status='IN_PROGRESS',\nversion=1 WHERE id=? AND version=0
DB --> B: 更新失败 (0 row affected)
note right of B: OptimisticLockException\n教练B接单失败\n收到"已被抢单"提示

== 第三层: @Transactional 事务保证 ==
note over Svc
  acceptOrder() 方法使用
  @Transactional 确保
  状态检查和订单创建
  在同一个原子事务中
end note
@enduml
```

**代码实现示例**：

```java
// Task 实体 — 乐观锁版本控制
@Entity
@Table(name = "tasks")
public class Task {
    // ... 其他字段 ...
    
    @Version  // JPA 乐观锁注解
    @Column(name = "version")
    private Integer version;
}

// OrderService — 接单方法
@Service
@Transactional
public class OrderService {
    
    public Order acceptOrder(Long taskId, Long coachProfileId) {
        // 1. 悲观锁读取任务（锁定行，防止并发修改）
        Task task = taskRepository.findByIdWithLock(taskId)
            .orElseThrow(() -> new BusinessException("任务不存在"));
        
        // 2. 状态校验
        if (task.getStatus() != TaskStatus.OPEN) {
            throw new BusinessException("该任务已被接取");
        }
        
        // 3. 每日接单上限检查
        long todayOrders = orderRepository.countTodayOrders(coachProfileId);
        CoachLevel level = coachProfile.getLevel();
        if (todayOrders >= level.getMaxDailyOrders()) {
            throw new BusinessException("已达每日接单上限");
        }
        
        // 4. 创建订单 + 更新任务状态（乐观锁 version 自增）
        task.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(task);  // 如果 version 冲突，此处抛 OptimisticLockException
        
        Order order = Order.builder()
            .task(task)
            .coachProfileId(coachProfileId)
            .status(OrderStatus.PENDING)
            .amount(task.getBudget())
            .build();
        return orderRepository.save(order);
    }
}
```

**策略总结**：

| 层级 | 机制 | 作用 |
|------|------|------|
| **数据库 schema** | `orders.task_id` UNIQUE 约束 | 从数据模型层面杜绝一任务多订单 |
| **JPA 乐观锁** | `@Version` 注解 + 自动 version 递增 | 更新时检测数据是否被其他线程修改过，冲突时抛 `OptimisticLockException` |
| **Spring 事务** | `@Transactional` 声明式事务 | 状态校验 + 订单创建在一个原子操作中，失败全量回滚 |

> **为什么选择乐观锁而非悲观锁？** 本平台的接单并发量属于中等水平（非秒杀场景），乐观锁避免了数据库连接长时间占用，性能更好。若未来平台流量增长，可升级为 Redis 分布式锁方案。

#### 2.4 公益任务与积分体系

**功能描述**：教练接取并完成老年人发布的公益任务，获得公益积分，积分用于提升等级、兑换礼品。

**核心流程（序列图）**：

```plantuml
@startuml
actor "教练用户" as Coach
participant "CoachTasksView.vue" as FE
participant "PointsController" as Ctrl
participant "PointsService" as Svc
database "CoachLevel(DB)" as LevelDB
database "PointsGoods(DB)" as GoodDB

== 积分获得 ==
Coach -> Coach: 1.完成公益任务\n(接单流程同付费任务)\n订单状态→COMPLETED
Coach -> Ctrl: 2.触发积分发放
Ctrl -> Svc: 3.earnPoints(userId, 50, "公益任务")
Svc -> Svc: 4.创建积分记录 type=EARN\npoints=+50
Svc -> Svc: 5.更新教练总积分
Svc -> LevelDB: 6.检查等级升级\n当前积分≥下一等级min_points?
LevelDB --> Svc: 返回等级信息
Svc -> Svc: 7.达到升级条件\n自动升级教练等级\n抽成比例下调
Svc --> Ctrl: 积分+等级结果
Ctrl --> FE: 获得50积分\n"恭喜升至白银教练!"
FE -> Coach: 显示升级通知

== 积分兑换 ==
Coach -> FE: 8.浏览积分商城
FE -> Ctrl: GET /api/points/shop
Ctrl -> GoodDB: 查询上架商品
GoodDB --> Ctrl: 商品列表
Ctrl --> FE: 可兑换商品
FE -> Coach: 显示商品列表

Coach -> FE: 9.点击兑换商品
FE -> Ctrl: POST /api/points/exchange {goodsId}
Ctrl -> Svc: 10.校验积分是否足够
Svc -> Svc: 11.创建消耗记录 type=SPEND
Svc -> Svc: 12.更新教练总积分
Svc -> GoodDB: 13.扣减商品库存
GoodDB --> Svc: 成功
Svc --> Ctrl: 兑换成功
Ctrl --> FE: "兑换成功！"
@enduml
```

**公益积分体系结构**：

```
                ┌─────────────────────────────┐
                │       公益积分体系            │
                ├─────────────────────────────┤
                │  获得: 完成公益任务 +50积分   │
                │  消耗: 积分商城兑换礼品       │
                └──────────┬──────────────────┘
                           │
          ┌────────────────┼────────────────┐
          ▼                ▼                ▼
    ┌──────────┐    ┌──────────┐    ┌──────────────┐
    │ 教练等级   │    │ 抽成比例   │    │  积分商城    │
    ├──────────┤    ├──────────┤    ├──────────────┤
    │ 青铜  0分 │    │ 青铜 20% │    │ 运动水杯 200分│
    │ 白银 100分│    │ 白银 15% │    │ 瑜伽垫  350分│
    │ 黄金 300分│    │ 黄金 12% │    │ 筋膜枪  500分│
    │ 钻石 500分│    │ 钻石 10% │    │ 运动鞋  800分│
    └──────────┘    └──────────┘    └──────────────┘
```

> **前端截图占位**：此处将插入教练入驻页面、任务接取页面、收益看板、积分商城的实际截图。

---

### 3. 审核客户端设计与实现

审核客户端面向平台运营人员，提供任务审核、教练资质审核等后台管理功能。

#### 3.1 任务审核流程

**功能描述**：管理员查看所有待审核任务，审核任务信息是否合规，通过后任务在广场开放接单，不合规则驳回并填写原因。

**核心流程（序列图）**：

```plantuml
@startuml
actor "管理员" as Admin
participant "AdminTasksView.vue" as FE
participant "AdminController" as Ctrl
participant "TaskService" as Svc
database "Task(DB)" as DB

Admin -> FE: 1.登录管理后台 (ADMIN角色)
FE -> Ctrl: 2.GET /api/admin/tasks/pending
Ctrl -> Ctrl: 3.@PreAuthorize hasRole('ADMIN')
Ctrl -> Svc: 4.查询PENDING任务
Svc -> DB: 关联查询发布者信息
DB --> Svc: 返回列表
Svc --> Ctrl: 待审核任务列表
Ctrl --> FE: 渲染任务列表
FE -> Admin: 显示待审核任务\n(标题/描述/发布者/预算/分类/时间)

== 审核通过 ==
Admin -> FE: 6.点击审核通过
FE -> Ctrl: 7.PUT /api/admin/tasks/{id}/approve
Ctrl -> Svc: 8.更新任务状态\nstatus=APPROVED
Svc -> DB: 9.更新数据库
DB --> Svc: 操作成功
Ctrl --> FE: 成功
FE -> Admin: 任务移出待审核列表\n广场可见

== 审核驳回 ==
Admin -> FE: 10.点击审核驳回
FE -> Ctrl: PUT /api/admin/tasks/{id}/reject\n{reason:"内容不完整"}
Ctrl -> Svc: status=REJECTED
Svc -> DB: 更新
DB --> Svc: 成功
Ctrl --> FE: 驳回成功
FE -> Admin: 任务移出列表\n发布者收到驳回通知
@enduml
```

#### 3.2 教练资质审核流程

**功能描述**：管理员查看教练入驻申请，核实资质证书真实性和专业性，审核通过后教练获得接单权限。

**核心流程（序列图）**：

```plantuml
@startuml
actor "管理员" as Admin
participant "AdminCoachesView.vue" as FE
participant "AdminController" as Ctrl
participant "CoachService" as Svc
database "CoachProfile(DB)" as DB

Admin -> FE: 1.进入教练审核页面
FE -> Ctrl: 2.GET /api/admin/coaches/pending
Ctrl -> Ctrl: 3.@PreAuthorize hasRole('ADMIN')
Ctrl -> Svc: 4.查询PENDING教练档案+关联用户
Svc -> DB: 连表查询 coach_profiles + users
DB --> Svc: 返回完整信息
Svc --> Ctrl: 待审核列表
Ctrl --> FE: 渲染列表
FE -> Admin: 显示待审核教练\n(用户名/真实姓名/资质证书/擅长项目/从业年限)

== 审核通过 ==
Admin -> FE: 6.审核通过
FE -> Ctrl: 7.PUT /api/admin/coaches/{id}/approve
Ctrl -> Svc: 8.状态=APPROVED\n等级=青铜(默认)
Svc -> DB: 9.更新数据库
DB --> Svc: 成功
Ctrl --> FE: 操作成功
FE -> Admin: 状态更新为"已通过"\n教练可开始接单

== 审核驳回 ==
Admin -> FE: 10.审核驳回
FE -> Ctrl: PUT /api/admin/coaches/{id}/reject\n{reason:"资质不足"}
Ctrl -> Svc: status=REJECTED
Svc -> DB: 更新
DB --> Svc: 成功
FE -> Admin: 教练收到驳回通知
@enduml
```

**管理后台审核面板功能总结**：

```
管理后台
├── 任务审核面板
│   ├── 待审核列表 (分页)
│   │   ├── 任务标题 / 描述摘要
│   │   ├── 发布者用户名 / 用户类别
│   │   ├── 运动分类 / 类型(付费/公益)
│   │   ├── 预算金额
│   │   └── 发布时间
│   ├── 审核操作
│   │   ├── 查看详情
│   │   ├── 通过 (with 确认弹窗)
│   │   └── 驳回 (with 原因输入框)
│   └── 已处理列表 (历史记录)
│       └── 通过/驳回 + 处理时间
│
├── 教练审核面板
│   ├── 待审核列表 (分页)
│   │   ├── 用户名 / 真实姓名
│   │   ├── 资质证书 (可预览)
│   │   ├── 擅长项目 / 从业年限
│   │   └── 申请时间
│   ├── 审核操作
│   │   ├── 查看详细信息
│   │   ├── 通过 → 自动分配默认等级
│   │   └── 驳回 → 填写原因
│   └── 已处理列表
│
└── 数据统计
    ├── 今日新增任务数
    ├── 待审核任务数
    ├── 待审核教练数
    └── 平台总订单数 / 总营收
```

> **前端截图占位**：此处将插入管理后台任务审核列表、教练审核页面、数据统计面板的实际截图。

---

### 4. 系统实现总结

| 模块 | 前端组件 | 后端 Controller | 核心 Service | 数据表 |
|------|---------|----------------|-------------|--------|
| 用户注册/登录 | RegisterView, LoginView | AuthController | AuthService | users |
| 用户中心 | UserCenter, UserOrders | UserController | UserService | users |
| 任务发布/广场 | TaskCreate, TaskDetail, TaskMarketplace | TaskController | TaskService | tasks |
| 教练入驻 | CoachRegister | CoachController | CoachService | coach_profiles, coach_levels |
| 教练接单 | CoachTasks, CoachDashboard | OrderController | OrderService | orders, tasks |
| 评价系统 | ReviewForm | ReviewController | ReviewService | reviews |
| 积分体系 | CoachPoints, PointsShop | PointsController | PointsService | points_records, points_goods |
| 任务审核 | AdminTasks | AdminController | TaskService | tasks |
| 教练审核 | AdminCoaches | AdminController | CoachService | coach_profiles |

---

## 九、部署指南

### 1. 数据库连接（切换为 MySQL）

#### 1.1 创建数据库

```sql
CREATE DATABASE rbac DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 1.2 配置 MySQL 连接

编辑 `backend/src/main/resources/application.yml`，使用 MySQL 配置：

```bash
# 使用 MySQL profile 启动
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

MySQL profile 的配置如下（已内置在 `application.yml` 中）：

```yaml
spring:
  config:
    activate:
      on-profile: mysql
  datasource:
    url: jdbc:mysql://localhost:3306/rbac?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的数据库密码
    driver-class-name: com.mysql.cj.jdbc.Driver
```

> 注意：切换到 MySQL 后需要手动执行 `schema.sql` 和 `data.sql` 初始化表结构和数据，或通过 JPA 配置 `ddl-auto: update` 自动建表。

### 2. 项目部署到服务器

#### 2.1 后端部署（jar 包方式）

```bash
# 1. 构建可执行 jar
cd backend
./gradlew bootJar

# 2. 将 jar 包上传到服务器
# 生成的 jar 在 build/libs/ 目录下
scp build/libs/rbac-0.0.1-SNAPSHOT.jar root@你的服务器IP:/app/

# 3. 服务器上启动后端（使用 MySQL）
ssh root@你的服务器IP
cd /app
nohup java -jar rbac-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql > app.log 2>&1 &

# 4. 检查启动日志
tail -f app.log
```

#### 2.2 前端部署（构建静态文件）

```bash
# 1. 构建前端
cd frontend
npm install
npm run build

# 2. 将 dist 目录上传到服务器
# 构建产物在 dist/ 目录下
scp -r dist/* root@你的服务器IP:/var/www/html/

# 3. 配置 Nginx 反向代理
```

#### 2.3 Nginx 配置示例

```nginx
server {
    listen 80;
    server_name 你的域名.com;  # 替换为实际域名

    # 前端静态文件
    location / {
        root /var/www/html;
        index index.html;
        try_files $uri $uri/ /index.html;  # Vue SPA 路由处理
    }

    # API 反向代理到后端
    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Swagger 文档
    location /swagger-ui.html {
        proxy_pass http://127.0.0.1:8080/swagger-ui.html;
    }

    location /v3/api-docs {
        proxy_pass http://127.0.0.1:8080/v3/api-docs;
    }
}
```

#### 2.4 配置域名访问

1. **购买域名**（如阿里云、腾讯云）
2. **DNS 解析**：将域名 A 记录指向服务器公网 IP
3. **Nginx 配置**：将上方配置中的 `server_name` 替换为实际域名
4. **重启 Nginx**：
   ```bash
   nginx -t          # 测试配置是否正确
   systemctl reload nginx   # 重载配置
   ```
5. **可选 — 配置 HTTPS**（推荐使用 Let's Encrypt 免费证书）：
   ```bash
   # 安装 certbot
   apt install certbot python3-certbot-nginx
   
   # 自动获取证书并配置 HTTPS
   certbot --nginx -d 你的域名.com
   ```

### 3. 部署后访问

| 服务 | 地址 |
|------|------|
| 前端页面 | `https://你的域名.com` |
| 后端 API | `https://你的域名.com/api` |
| Swagger 文档 | `https://你的域名.com/swagger-ui.html` |

---

## 十、创新特色与亮点

### 1. 技术维度的创新

#### 1.1 双 ORM 混合持久化

Spring Data JPA + MyBatis 双引擎并行工作：

- **JPA** 负责实体关系管理（User ↔ Role ↔ Permission 的多对多级联操作），利用 `CascadeType` 和 `@Version` 乐观锁简化开发
- **MyBatis** 负责业务复杂查询（任务广场的多条件组合筛选、教练排名统计），利用 XML 手写 SQL 精细优化性能

#### 1.2 三层锁机制保证订单安全

```
数据库 UNIQUE 约束  +  JPA @Version 乐观锁  +  @Transactional 事务
```

从 schema 定义到代码层面到事务边界，三重防护确保高并发场景下不会出现一单多接。

#### 1.3 无状态 JWT + RBAC 混合权限体系

JWT 承载用户身份与角色信息，服务端无需 Session。结合 Spring Security 的方法级 `@PreAuthorize` 注解，实现 URL、方法、数据三级权限控制。

---

### 2. 业务维度的创新

#### 2.1 公益积分与商业模式的闭环设计

```
公益指导(免费) → 获得积分 → 提升等级 → 降低抽成 → 更多收入 → 激励更多公益
                          → 兑换礼品 → 实物回报
                          → 等级标识 → 权威背书 → 更多用户选择
```

传统平台公益模块往往难以持续，本项目通过 **积分 ↔ 等级 ↔ 收入** 的强绑定关系，让公益行为产生可量化的经济回报，形成正向循环。

#### 2.2 教练等级成长体系

| 等级 | 门槛 | 核心权益 | 差异化设计 |
|------|------|---------|-----------|
| 青铜 | 注册即得 | 抽成 20%，日接 3 单 | 基础权益 |
| 白银 | 100 积分 | 抽成 15%，日接 5 单，专属标识 | 降低抽成 |
| 黄金 | 300 积分 | 抽成 12%，日接 8 单，优先曝光 | 流量倾斜 |
| 钻石 | 500 积分 | 抽成 10%，日接 10 单，首页推荐 | 顶级权益 |

**亮点**：不单纯以"完成订单量"作为等级标准，而是以"公益积分"为核心指标——这意味着教练必须参与公益才能提升等级，将商业行为与社会责任挂钩。

#### 2.3 垂直细分市场的精准定位

区别于 Keep 等泛健身平台的教练入驻模式，本项目切中三个被忽视的细分市场：

- **校园体育经济**：大学生体测、中考体考等刚需场景，支付意愿强、复购率高
- **公益健身空白**：老年人健身指导长期被市场忽视，纯公益模式建立平台社会形象
- **体育生兼职经济**：体育院校大学生技能闲置，提供低门槛兼职渠道

#### 2.4 "拼课"模式 — 降低用户成本

```
教练费率: 200元/小时
用户独自承担: 200元/小时
3人拼课: 约 67元/人/小时

优势:
├── 用户: 花费降低 60%+
├── 教练: 时薪从 160元(扣20%抽成) → 240元(3人×80元,扣同上)
└── 平台: 抽成绝对值增加约 50%
```

**三赢模型**：用户省钱了、教练赚更多了、平台抽成绝对值增加了。

---

### 3. 体验维度的创新

#### 3.1 智能体考模拟评估

针对中学生体考痛点，提供标准化的 **体考模拟测试** 功能：
- 按中考/高考体考标准生成测试项目（50米、立定跳远、引体向上、800/1000米等）
- 记录测试成绩并生成评分报告
- 自动推荐需要提升的项目和对应教练
- 训练前后数据对比，可视化进步曲线

#### 3.2 训练进度可视化（"成长轨迹"）

每次训练后，教练可上传训练记录和照片，系统自动生成 **个人成长轨迹**：

```
第1周: 引体向上 3个 ← 教练: 基础力量训练
第2周: 引体向上 5个 ← 教练: 背部肌群强化
第4周: 引体向上 8个 ← 教练: 技术动作矫正
第6周: 引体向上 12个 ← 教练: 考前冲刺
```

**亮点**：学生/家长可直观看到训练效果，增强续费信心；教练的教学成果可视化，提升个人品牌。

#### 3.3 运动安全守护

- **训练保险**：每次训练可购买 1 元短期运动意外险（对接保险平台 API）
- **位置共享**：训练开始后自动将位置共享给紧急联系人（老年人公益场景尤为实用）
- **急救指南**：内置常见运动损伤处理指南（抽筋、扭伤、中暑等）
- **教练安全认证**：公益教练需通过平台安全培训考核

#### 3.4 运动社交化设计

- **训练打卡**：完成训练后生成打卡卡片，可分享到社交平台
- **成就系统**：连续训练 7 天/30 天获得虚拟徽章
- **社区排行**：教练综合排名（积分+评价+订单量）、学员进步排行
- **运动搭子匹配**：同区域、同水平用户可组队拼课

#### 3.5 公益积分捐赠

用户和教练的公益积分可**捐赠**给指定公益项目（如山区学校体育设施建设），平台定期公示捐赠成果。

> **设计意图**：积分不再只是"自己花"，还可以"做公益"，增强平台的社会价值属性和用户归属感。

---

### 4. 创新特色总结一览

| 维度 | 创新点 | 解决的问题 | 差异化价值 |
|------|--------|-----------|-----------|
| **技术** | 双 ORM + 三锁机制 | 复杂关系管理 + 并发安全 | 开发效率与数据一致性兼得 |
| **商业模式** | 积分⇄等级⇄抽成闭环 | 公益不可持续 | 让公益"有利可图" |
| **市场定位** | 体考+校园+公益细分 | 泛健身平台覆盖不到 | 精准刚需，付费意愿强 |
| **定价模式** | 拼课制 | 私教价格过高 | 三赢：用户/教练/平台 |
| **训练效果** | 成长轨迹可视化 | 训练效果无法量化 | 增强续费，建立信任 |
| **安全保障** | 训练保险+急救+位置共享 | 运动安全隐患 | 放心训练，无后顾之忧 |
| **社会价值** | 公益积分可捐赠 | 平台社会责任 | 从工具到社区再到公益 |
