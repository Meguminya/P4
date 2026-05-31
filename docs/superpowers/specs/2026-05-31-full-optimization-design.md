# 健行无忧 (Kinetic Archive) 全面优化设计方案

> 日期：2026-05-31
> 优先级顺序：Bug修复 → 数据完善 → 新功能 → 创新点 → 界面优化

---

## 一、数据初始化修复（需求1）

### 问题
项目存在两套数据初始化机制冲突：
1. **schema.sql + data.sql** — Docker 部署时 `SPRING_SQL_INIT_MODE=always` 导致每次重启执行 `DROP TABLE IF EXISTS`，清空用户数据
2. **DataInitializer.java** — Java 代码层通过 `CommandLineRunner` 执行建表和数据插入，有 `hasData()` 防重复检查

### 修复方案

| 改动文件 | 改动内容 |
|---------|---------|
| `docker-compose.yml` | `SPRING_SQL_INIT_MODE=always` → `never`，删除 `CONTINUE_ON_ERROR` |
| `DataInitializer.java` | 补充缺失的建表逻辑：`reviews`, `points_records`, `mall_items`, `exchange_records`, `revenue_records` |
| `DataInitializer.java` | `users` 表补充 `phone`, `avatar`, `category`, `nickname` 列 |
| `DataInitializer.java` | 补充积分商城初始商品数据 |
| `schema.sql` / `data.sql` | 保留不动（供测试使用） |

### 执行流程

```
应用启动 → DataInitializer.run()
  → tableExists("users")? 
    → 否：CREATE TABLE IF NOT EXISTS 建所有表（含缺失表）
    → 是：跳过建表
  → hasData("users")?
    → 否：insertInitialData() 插入种子数据（权限、角色、用户、教练等级、任务、商城商品）
    → 是：跳过，保留用户数据
```

### 部署优化

不再需要删除项目重新 clone。ECS 上只需：
```bash
git pull
docker compose down
docker compose up --build -d
```
H2 数据通过 volume 持久化，重启不丢失。

---

## 二、订单修复 + 数据持久化（需求3）

### 问题诊断

`OrderService.completeOrder()` 当前只更新了订单和任务状态，**没有触发后续的积分/收益流水**：

```
completeOrder() 现在做：
  ✓ 更新 orders.status = COMPLETED
  ✓ 更新 tasks.status = COMPLETED
  ✗ 未给教练增加公益积分
  ✗ 未记录收益流水
  ✗ 未更新 coach_profiles.total_points
```

### 修复方案

修改 [OrderService.java](file:///g:/11idea/demo/backend/src/main/java/cn/edu/swu/je/api/order/service/OrderService.java) 的 `completeOrder()` 方法：

```
completeOrder() {
  // 1. 校验订单存在、属于当前教练、状态为 UNPAID（已有）
  // 2. 更新订单状态为 COMPLETED（已有）
  // 3. 更新任务状态为 COMPLETED（已有）

  // 4. 【新增】触发后续流程
  if (任务类型 == CHARITY_WORK) {
    → PointsService.addPoints(教练userId, +50, "完成公益任务", "EARN")
    → CoachProfile.total_points += 50
  } else {
    → 计算平台抽成（按教练等级）
    → RevenueRecordMapper.insert(教练userId, 订单金额-抽成, "ORDER_INCOME")
    → CoachProfile.total_points += 10
  }

  // 5. 更新教练等级（根据最新总积分重新判定）
  → 重新计算 coach.level_id
}
```

同时修改 `OrderResponse` DTO，增加 `publisherId` 和 `publisherName` 字段供前端展示。

---

## 三、界面优化（需求5）

### 清理

- 删除 `TodoApp.vue` / `HelloWorld.vue` 旧脚手架组件

### 交互增强

| 改进项 | 具体操作 |
|--------|---------|
| 页面过渡动画 | Router view 包裹 `<transition name="fade">` |
| 按钮加载态 | 提交按钮增加简易 spinner 动画 |
| 空状态统一 | 所有空状态页面使用 Material Icons + 友好文案 + 行动按钮 |
| Toast 提示 | 实现全局 `showToast()` 函数，右上角自动消失 |
| 任务卡片 hover | 增加抬起阴影动效 |
| 移动端微调 | 触摸目标统一 ≥ 44px，列表间距调优 |

---

## 四、项目创新点（需求6）

### 创新点A — 运动能力雷达图（个人成长档案）

每个用户在个人中心增加**运动能力雷达图**，展示 5 个维度的成长曲线：

| 维度 | 数据来源 | 计算方式 |
|------|---------|---------|
| 耐力 | RUNNING 类任务完成数 | 按任务计数，每个 RUNNING +1 |
| 柔韧 | YOGA/TAIJI 类任务完成数 | 按任务计数 |
| 力量 | 健身/力量训练任务完成数 | 按任务计数 |
| 协调 | 球类/舞蹈类任务完成数 | 按任务计数 |
| 公益值 | CHARITY_WORK 完成数 + 公益积分 | 综合计算 |

**实现方案**：
- 后端新增 1 个接口 `GET /api/users/{id}/stats` 聚合各维度数据（SQL 按 category 分组 COUNT）
- 前端用 Canvas 或 SVG 绘制五边形雷达图
- 显示在个人中心 ProfilePage 上方

### 创新点B — 公益排行榜

在积分页面增加"公益排行"标签页，显示公益积分 Top 10 用户。

**实现方案**：
- 后端新增 1 个接口 `GET /api/points/leaderboard?limit=10`
- 前端列表展示：排名、头像、用户名、公益积分、等级徽章

---

## 五、教练广场（需求8）

### 后端新增

| 接口 | 说明 | 实现 |
|-----|------|------|
| `GET /api/coaches` | 返回所有已认证教练列表 | Controller 调用现有 `CoachMapper.selectAllWithLevel()` |
| `POST /api/order/assign?taskId=X&coachUserId=Y` | 发布者指定教练接单 | 调用现有 `OrderService.createOrder(taskId, coachUserId)` |

### 前端新增

| 文件 | 说明 |
|-----|------|
| `src/views/CoachesPage.vue` | 教练广场主页面 |
| `src/components/CoachCard.vue` | 教练卡片组件 |
| `src/components/CoachDetailModal.vue` | 教练详情弹窗（含指定下单表单） |

### 预置演示数据

在 DataInitializer 中补充：
- **教练数据**：8~10 个虚拟教练（不同专长、不同等级）
- **商城商品**：10~15 个积分商城商品（运动水杯、弹力带、瑜伽垫、运动毛巾、护腕、发带等）
- **任务数据**：额外 3~5 个覆盖更多分类的任务
1）运动水杯
特点：大容量、便携、防漏、吸管 / 直饮两用


运动水杯
2）瑜伽垫
特点：防滑、TPE 环保、6–10mm 厚、居家训练必备


3）弹力带（阻力带）
特点：便携、练臀 / 背 / 肩、多阻力可选


弹力带
4）运动毛巾（速干毛巾）
特点：吸汗快干、便携、抗菌


运动毛巾
5）护腕（运动护腕）
特点：防扭伤、吸汗、支撑手腕


护腕
6）运动发带
特点：吸汗防滑、束发、跑步健身用


运动发带
7）跳绳（竞速 / 健身跳绳）
特点：减脂神器、便携、不占地


跳绳
8）握力器
特点：练小臂、解压、办公党 / 学生党适用


握力器
9）瑜伽球（普拉提球 / 瑞士球）
特点：核心训练、拉伸、改善体态


10）哑铃（小重量 / 可调节）
特点：全身力量训练、居家增肌塑形



### 教练广场 → 指定下单流程

```
用户打开教练广场
  → 浏览教练卡片列表（筛选/搜索）
  → 点击教练查看详情弹窗（档案、评价）
  → 点击"指定教练"
  → 填写任务表单（标题、描述、预算等）
  → 前端：
    1. POST /api/tasks 创建任务（获取 taskId）
    2. POST /api/order/assign?taskId=X&coachUserId=Y 指定教练接单
  → 跳转到订单列表查看进度
```

---

## 六、用户订单页面显示问题

### 问题诊断

用户在本地开发环境中，发布任务后，即使教练已接单并完成任务，发布者在"我的订单"页面也看不到任何内容。

经过全链路代码审查，问题定位如下：

**根本原因：`OrderService.toResponse()` 没有 null 安全保护**

```java
private OrderResponse toResponse(Order order) {
    resp.setTaskId(order.getTask().getId());     // 如果 task 为 null → NPE！
    resp.setCoachId(order.getCoach().getId());   // 如果 coach 为 null → NPE！
    resp.setStatus(order.getStatus().name());    // 如果 status 为 null → NPE！
}
```

当 MyBatis 的 `OrderMapper.xml` 的 ResultMap 映射 `task` 或 `coach` 关联时，如果任一关联为 null（例如缓存问题、序列化顺序问题），`toResponse()` 会抛出 **NullPointerException**。

由于 Java `Stream.map()` 中抛出 NPE，整个流式处理中断，异常传播到 `GlobalExceptionHandler`，最终返回 **HTTP 500**。前端接收后进入 `catch` 分支，`orders` 保持空数组，页面显示"暂无订单"。

```javascript
// UserOrders.vue
try {
    const res = await getPublishedOrders()
    // 如果后端返回 500，这行不会执行
    if (res.success) { ... }
} catch (e) {
    console.error('获取订单失败', e)  // ← 进入这里
}  // orders 仍然是空数组 []
```

### 修复方案

**后端修复（Robust Fix）：**

修改 `OrderService.toResponse()` 增加 null 安全保护：

```java
private OrderResponse toResponse(Order order) {
    OrderResponse resp = new OrderResponse();
    resp.setId(order.getId());
    resp.setTaskId(order.getTask() != null ? order.getTask().getId() : null);
    resp.setTaskTitle(order.getTask() != null ? order.getTask().getTitle() : null);
    resp.setCoachId(order.getCoach() != null ? order.getCoach().getId() : null);
    resp.setCoachName(order.getCoach() != null && order.getCoach().getUser() != null
            ? order.getCoach().getUser().getUsername() : null);
    resp.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
    resp.setAmount(order.getAmount());
    resp.setCreatedAt(order.getCreatedAt());
    return resp;
}
```

**前端增强（UX Improvement）：**

同时，我的订单页面应该能显示"已发布但无人接单"的任务，而非只有已生成订单的记录：

修改 `UserOrders.vue` 的 `onMounted`，同时拉取我的任务和我的订单做合并展示。

```javascript
const [tasksRes, ordersRes] = await Promise.all([
    getMyTasks(),           // → GET /api/tasks/my
    getPublishedOrders()    // → GET /api/order/published
])
```



---

## 七、业务逻辑重构（需求10）— 克制方案

### 原则

尽量复用现有后端接口，以**前端串联流程**为主。

### 两种模式并存

| 模式 | 流程 | 改动量 |
|-----|------|-------|
| **A. 用户发布 → 教练接单** | 任务广场→发布任务→教练浏览→接单→完成→评价 | ✅ 已有，基本不改 |
| **B. 用户选教练 → 指定下单** | 教练广场→选教练→填写任务→自动创建任务并指定教练→完成→评价 | 后端 +2 接口，前端新页面 |

### 订单状态流转

```
UNPAID（待支付/待开始）
  → 教练标记完成 → COMPLETED（已完成）
    → 触发积分/收益流水
    → 用户可评价
```

### 平台抽成规则

| 教练等级 | 积分门槛 | 平台抽成比例 |
|---------|---------|------------|
| 青铜 | 0 | 20% |
| 白银 | 100 | 15% |
| 黄金 | 300 | 12% |
| 钻石 | 500 | 10% |

公益任务全额转换为公益积分（+50分/次），平台不抽成。

---

## 七、涉及文件清单

### 后端修改

| 文件 | 改动类型 |
|-----|---------|
| `DataInitializer.java` | 修改（补充建表、商城商品、预置教练/任务数据） |
| `OrderService.java` | 修改（completeOrder 增加积分/收益逻辑） |
| `OrderController.java` | 修改（添加 assignOrder 接口） |
| `TaskController.java` | 无需改动 |
| `CoachController.java` | 修改（添加 getCoachesList 接口） |
| `OrderResponse.java` | 修改（增加 publisherId/publisherName 字段） |
| `docker-compose.yml` | 修改（SQL init mode → never） |
| `application.yml` | 无需改动 |

### 前端修改

| 文件 | 改动类型 |
|-----|---------|
| `CoachesPage.vue` | **新建** — 教练广场 |
| `coachCard.vue` | **新建** — 教练卡片 |
| `CoachDetailModal.vue` | **新建** — 教练详情弹窗 |
| `StatsRadar.vue` | **新建** — 运动能力雷达图组件 |
| `ProfilePage.vue` | 修改 — 集成雷达图 |
| `PointsPage.vue` | 修改 — 增加公益排行榜 |
| `AppSidebar.vue` | 修改 — 增加"教练广场"菜单项 |
| `router/index.js` | 修改 — 添加 /coaches 路由 |
| `App.vue` | 修改 — 添加 router transition |
| `AppLayout.vue` | 修改 — 增加全局 toast 支持 |
| `TaskMarketplace.vue` | 修改 — 增加 hover 效果、标签颜色 |

### 删除

| 文件 | 原因 |
|-----|------|
| `HelloWorld.vue` | 旧脚手架模板 |
| `TodoApp.vue` | 旧脚手架模板 |
