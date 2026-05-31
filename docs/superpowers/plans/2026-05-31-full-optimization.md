# 健行无忧全面优化实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复数据初始化冲突、订单显示/完成/积分收益问题，新增教练广场、运动雷达图、公益排行榜、预置数据，优化界面交互

**Architecture:** 后端以最小改动（DataInitializer + OrderService + 2个新接口）为主，前端以新页面（CoachesPage、雷达图组件、排行榜组件）+ 现有页面增强为主。

**Tech Stack:** Spring Boot 4.0 + MyBatis + H2/MySQL, Vue 3 + Vue Router + CSS tokens

---

## 文件结构映射

### 后端修改

| 文件 | 操作 | 职责 |
|------|------|------|
| `backend/src/main/java/cn/edu/swu/je/common/DataInitializer.java` | 修改 | 补充缺失建表表（reviews, points_records, mall_items, exchange_records, revenue_records）；补充商城商品/教练/任务预置数据；users表补充phone/avatar/category/nickname列 |
| `backend/src/main/java/cn/edu/swu/je/api/order/service/OrderService.java` | 修改 | toResponse()增加null安全保护；completeOrder()增加积分/收益流水 |
| `backend/src/main/java/cn/edu/swu/je/api/order/dto/response/OrderResponse.java` | 修改 | 增加 publisherId, publisherName 字段 |
| `backend/src/main/java/cn/edu/swu/je/api/order/controller/OrderController.java` | 修改 | 增加 assignOrder 接口 |
| `backend/src/main/java/cn/edu/swu/je/api/coaches/controller/CoachController.java` | 修改 | 增加 getCoachesList 接口（返回所有认证教练） |
| `backend/src/main/java/cn/edu/swu/je/api/coaches/service/CoachService.java` | 修改 | 增加 getAllCoaches() 方法 |
| `backend/src/main/java/cn/edu/swu/je/api/coaches/dto/response/CoachResponse.java` | 修改 | 增加评分统计、任务数等字段 |
| `backend/src/main/java/cn/edu/swu/je/mapper/ReviewMapper.java` | 修改 | 增加 selectByCoachOrders 方法 |
| `backend/src/main/java/cn/edu/swu/je/mapper/TaskMapper.java` | 修改 | 增加按分类/类型统计已完成任务数方法 |
| `backend/src/main/java/cn/edu/swu/je/mapper/PointsRecordMapper.java` | 修改 | 增加 sumPointsByUserIdAndType 方法 |
| `backend/src/main/java/cn/edu/swu/je/api/users/controller/UserController.java` | 修改 | 增加 getUserStats 接口 |
| `backend/src/main/java/cn/edu/swu/je/api/users/service/UserService.java` | 修改 | 增加 getUserStats 方法 |
| `backend/src/main/java/cn/edu/swu/je/api/points/controller/PointsController.java` | 修改 | 增加 getLeaderboard 接口 |
| `docker-compose.yml` | 修改 | SPRING_SQL_INIT_MODE=always → never |

### 前端新建

| 文件 | 职责 |
|------|------|
| `frontend/src/views/CoachesPage.vue` | 教练广场页面（列表+筛选+详情弹窗+指定下单） |
| `frontend/src/components/StatsRadar.vue` | 运动能力雷达图组件 |

### 前端修改

| 文件 | 职责 |
|------|------|
| `frontend/src/views/UserOrders.vue` | 修复：同时加载任务+订单，防止空数据 |
| `frontend/src/views/PointsPage.vue` | 新增公益排行榜标签页 |
| `frontend/src/views/ProfilePage.vue` | 集成运动能力雷达图 |
| `frontend/src/views/TaskMarketplace.vue` | hover效果优化、公益/付费标签颜色 |
| `frontend/src/App.vue` | 添加 router transition 过渡动画 |
| `frontend/src/components/AppLayout.vue` | 全局 toast 支持 |
| `frontend/src/components/AppSidebar.vue` | 导航添加"教练广场" |
| `frontend/src/router/index.js` | 添加 /coaches 路由 |
| `frontend/src/api/index.js` | 添加教练列表、指定下单、用户统计接口 |

---

## Task 1: 修复 UserOrders 页面 — 合并展示我的任务+订单（最高优先级）

**Files:**
- Modify: `frontend/src/views/UserOrders.vue`

### 问题

用户发布任务后，即使教练已接单并完成任务，发布者在"我的订单"页面也看不到任何内容。

**根本原因**：`OrderService.toResponse()` 没有 null 安全保护，当 MyBatis 关联的 task/coach 对象为 null 时抛出 NPE，导致 HTTP 500。前端进入 catch 分支，orders 保持空数组。

详见设计文档 Section 6 的完整分析。

### Step 1: 重写 UserOrders.vue 的 onMounted

- [ ] **修改 `UserOrders.vue` 的 `<script>` 部分，同时拉取我的任务和已生成的订单**

将 `onMounted` 改为：

```javascript
import { ref, reactive, onMounted } from 'vue'
import { getPublishedOrders, getMyTasks, createReview } from '../api/index'
import AppLayout from '../components/AppLayout.vue'

const orders = ref([])
const myTasks = ref([])
const loading = ref(true)
const username = ref(localStorage.getItem('username') || '用户')

const statusMap = {
  UNPAID: '待支付', PAID: '已支付', COMPLETED: '已完成',
  CANCELLED: '已取消', REFUNDED: '已退款'
}

const reviewForms = reactive({})
const reviewSubmitting = reactive({})
const reviewMessage = reactive({})
const reviewMsgOk = reactive({})

onMounted(async () => {
  try {
    const [tasksRes, ordersRes] = await Promise.all([
      getMyTasks(),
      getPublishedOrders()
    ])
    if (tasksRes.success) {
      myTasks.value = (tasksRes.data || []).filter(t => t.status === 'OPEN')
    }
    if (ordersRes.success) {
      orders.value = ordersRes.data || []
      for (const order of orders.value) {
        if (order.status === 'COMPLETED' && !order.reviewed) {
          reviewForms[order.id] = { rating: 0, comment: '' }
        }
      }
    }
  } catch (e) {
    console.error('获取数据失败', e)
  } finally {
    loading.value = false
  }
})
```

### Step 2: 修改 UserOrders.vue 模板

- [ ] **在 `<div v-else class="order-list">` 之前增加"我发布的任务"卡片组**

```html
<div v-if="myTasks.length > 0" class="section">
  <h3 class="section-title">已发布的任务（等待教练接单）</h3>
  <div v-for="task in myTasks" :key="'t-'+task.id" class="order-card">
    <div class="order-header">
      <span class="order-status pending-label">等待接单</span>
      <span class="order-date">{{ task.createdAt ? task.createdAt.substring(0, 10) : '' }}</span>
    </div>
    <h3 class="order-title">{{ task.title }}</h3>
    <div class="order-meta">
      <div class="order-amount" v-if="task.budget">
        <span class="meta-label">预算</span>
        <span class="meta-value">¥{{ task.budget }}</span>
      </div>
      <div>
        <span class="meta-label">分类</span>
        <span class="meta-value coach-name">{{ task.category || '未分类' }}</span>
      </div>
    </div>
  </div>
</div>

<h3 v-if="orders.length > 0" class="section-title">订单记录</h3>
```

### Step 3: 添加样式

- [ ] **在 `<style>` 中添加**

```css
.section { margin-bottom: 24px; }
.section-title { font-size: 16px; font-weight: 700; margin-bottom: 12px; color: var(--color-ink); }
.pending-label { background: var(--color-warning-bg); color: var(--color-warning); }
```

---

## Task 2: DataInitializer 补充建表 + 预置数据

**Files:**
- Modify: `backend/src/main/java/cn/edu/swu/je/common/DataInitializer.java`
- Modify: `docker-compose.yml`

### Step 1: 修改 docker-compose.yml

- [ ] **修改 docker-compose.yml**

```yaml
# 改前
environment:
  - SPRING_SQL_INIT_MODE=always
  - SPRING_SQL_INIT_CONTINUE_ON_ERROR=true

# 改后  
environment:
  - SPRING_SQL_INIT_MODE=never
```

### Step 2: 在 DataInitializer.createTables() 中补充缺失的建表语句

- [ ] **在 `createTables()` 方法末尾追加以下建表语句**

在 `jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS orders (...)");` 之后追加：

```java
// 评价表
jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS reviews (" +
        "id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY," +
        "order_id BIGINT NOT NULL," +
        "reviewer_id BIGINT NOT NULL," +
        "rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5)," +
        "comment VARCHAR(500)," +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
        "FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE," +
        "FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE)");

// 积分记录表
jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS points_records (" +
        "id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY," +
        "user_id BIGINT NOT NULL," +
        "points INT NOT NULL," +
        "reason VARCHAR(100) NOT NULL," +
        "type VARCHAR(20) NOT NULL," +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
        "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

// 商城商品表
jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS mall_items (" +
        "id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY," +
        "name VARCHAR(100) NOT NULL," +
        "description VARCHAR(200)," +
        "image_url VARCHAR(500)," +
        "points INT NOT NULL," +
        "stock INT NOT NULL DEFAULT 0," +
        "enabled BOOLEAN DEFAULT TRUE," +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

// 兑换记录表
jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS exchange_records (" +
        "id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY," +
        "user_id BIGINT NOT NULL," +
        "item_id BIGINT NOT NULL," +
        "item_name VARCHAR(100) NOT NULL," +
        "points INT NOT NULL," +
        "status VARCHAR(20) NOT NULL DEFAULT 'PENDING'," +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
        "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
        "FOREIGN KEY (item_id) REFERENCES mall_items(id) ON DELETE CASCADE)");

// 收益记录表
jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS revenue_records (" +
        "id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY," +
        "coach_user_id BIGINT NOT NULL," +
        "order_id BIGINT," +
        "amount DECIMAL(10,2) NOT NULL," +
        "type VARCHAR(30) NOT NULL," +
        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
        "FOREIGN KEY (coach_user_id) REFERENCES users(id) ON DELETE CASCADE)");

// 用户表补充字段（用 ALTER TABLE ADD COLUMN IF NOT EXISTS 兼容已有表）
jdbcTemplate.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS phone VARCHAR(20)");
jdbcTemplate.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar VARCHAR(500)");
jdbcTemplate.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS category VARCHAR(20)");
jdbcTemplate.execute("ALTER TABLE users ADD COLUMN IF NOT EXISTS nickname VARCHAR(50)");

// 索引
jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_reviews_order ON reviews(order_id)");
jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_reviews_reviewer ON reviews(reviewer_id)");
jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_points_records_user ON points_records(user_id)");
jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_exchange_user ON exchange_records(user_id)");
jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_revenue_coach ON revenue_records(coach_user_id)");
```

### Step 3: 在 DataInitializer.insertInitialData() 中补充商城商品和演示教练/任务数据

- [ ] **在 `insertSampleTasks()` 之后追加商城商品数据方法**

```java
private void insertMallItems() {
    Object[][] items = {
        {"运动水杯 500ml", "BPA-free 运动水杯，适合健身房和户外运动", 200, 50},
        {"弹力带套装", "5条装不同阻力弹力带，居家训练必备", 150, 30},
        {"瑜伽垫 6mm", "TPE环保瑜伽垫，防滑耐磨", 300, 20},
        {"运动毛巾", "速干运动毛巾，轻便吸汗", 100, 100},
        {"护腕护膝套装", "专业运动护具，保护关节", 250, 25},
        {"运动发带", "速干运动发带，吸汗防滑", 80, 80},
        {"跳绳专业版", "竞速跳绳，可调节长度", 120, 40},
        {"健行无忧限量T恤", "纯棉运动T恤，健行无忧logo", 500, 10}
    };
    for (Object[] item : items) {
        MallItem mallItem = MallItem.builder()
                .name((String) item[0])
                .description((String) item[1])
                .points((Integer) item[2])
                .stock((Integer) item[3])
                .enabled(true)
                .build();
        mallItemMapper.insert(mallItem);
    }
}

private void insertDemoCoaches() {
    User admin = userMapper.selectByUsername("admin");
    if (admin != null && coachMapper.selectByUserId(admin.getId()) == null) {
        CoachProfile adminCoach = CoachProfile.builder()
                .user(admin)
                .bio("国家二级运动员，10年教学经验，擅长青少年体能训练和中高考体育特训")
                .expertise("BASKETBALL,RUNNING")
                .status("APPROVED")
                .totalPoints(500)
                .build();
        coachMapper.insert(adminCoach);
    }
    try {
        if (userMapper.selectByUsername("coach_zhang") == null) {
            User coachUser = User.builder()
                    .username("coach_zhang")
                    .password(passwordEncoder.encode("coach123"))
                    .email("zhang@coach.com")
                    .enabled(true)
                    .build();
            userMapper.insert(coachUser);
            CoachProfile coach = CoachProfile.builder()
                    .user(coachUser).bio("前省队运动员，专注中考体育训练，耐心细致")
                    .expertise("RUNNING,YOGA").status("APPROVED").totalPoints(300)
                    .build();
            coachMapper.insert(coach);
        }
        if (userMapper.selectByUsername("coach_li") == null) {
            User coachUser = User.builder()
                    .username("coach_li")
                    .password(passwordEncoder.encode("coach123"))
                    .email("li@coach.com")
                    .enabled(true)
                    .build();
            userMapper.insert(coachUser);
            CoachProfile coach = CoachProfile.builder()
                    .user(coachUser).bio("体育教育专业硕士，擅长儿童体适能和老年人康养运动")
                    .expertise("TAIJI,YOGA").status("APPROVED").totalPoints(200)
                    .build();
            coachMapper.insert(coach);
        }
    } catch (Exception e) {
        log.warn("创建演示教练数据时出现预期内的异常: {}", e.getMessage());
    }
}
```

- [ ] **在 `DataInitializer` 类中添加 `mallItemMapper` 字段并在 `insertInitialData()` 中调用**

```java
// 字段
private final MallItemMapper mallItemMapper;

// 在 insertInitialData() 中的 insertSampleTasks() 后调用
insertMallItems();
insertDemoCoaches();
```

### Step 4: 运行验证

- [ ] **启动后端，观察日志**

Run: `cd backend && ./gradlew bootRun`

Expected: 日志显示 `数据库表结构初始化完成` 和 `初始数据插入完成`，无异常堆栈。

- [ ] **再次启动，观察日志**

Expected: 日志显示 `数据库表已存在，跳过建表` 和 `初始数据已存在，跳过数据初始化`，用户数据保留。

---

## Task 3: 修复 OrderService — null 安全 + 完成订单积分/收益

**Files:**
- Modify: `backend/src/main/java/cn/edu/swu/je/api/order/service/OrderService.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/order/dto/response/OrderResponse.java`

### Step 1: OrderResponse 增加字段

- [ ] **给 OrderResponse.java 增加 publisherId 和 publisherName**

```java
@Schema(description = "发布者ID")
private Long publisherId;

@Schema(description = "发布者名")
private String publisherName;
```

### Step 2: 修复 toResponse() null 安全

- [ ] **修改 `OrderService.toResponse()` 方法**

```java
private OrderResponse toResponse(Order order) {
    OrderResponse resp = new OrderResponse();
    resp.setId(order.getId());
    resp.setTaskId(order.getTask() != null ? order.getTask().getId() : null);
    resp.setTaskTitle(order.getTask() != null ? order.getTask().getTitle() : null);
    resp.setPublisherId(order.getTask() != null && order.getTask().getPublisher() != null
            ? order.getTask().getPublisher().getId() : null);
    resp.setPublisherName(order.getTask() != null && order.getTask().getPublisher() != null
            ? order.getTask().getPublisher().getUsername() : null);
    resp.setCoachId(order.getCoach() != null ? order.getCoach().getId() : null);
    resp.setCoachName(order.getCoach() != null && order.getCoach().getUser() != null
            ? order.getCoach().getUser().getUsername() : null);
    resp.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
    resp.setAmount(order.getAmount());
    resp.setCreatedAt(order.getCreatedAt());
    return resp;
}
```

### Step 3: 修复 completeOrder() 增加积分/收益流水

- [ ] **注入 PointsService、CoachMapper、RevenueRecordMapper、JdbcTemplate 到 OrderService**

确认 imports 中包含：

```java
import org.springframework.jdbc.core.JdbcTemplate;
import cn.edu.swu.je.model.CoachLevel;
import java.util.List;
```

在类字段区域追加：

```java
private final PointsService pointsService;
private final CoachMapper coachMapper;
private final RevenueRecordMapper revenueRecordMapper;
private final JdbcTemplate jdbcTemplate;
```

- [ ] **重写 `completeOrder()` 方法**

```java
@Transactional
public OrderResponse completeOrder(Long orderId, Long coachUserId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
        throw new IllegalArgumentException("订单不存在");
    }
    if (order.getCoach() == null || order.getCoach().getUser() == null ||
            !order.getCoach().getUser().getId().equals(coachUserId)) {
        throw new IllegalArgumentException("无权操作此订单");
    }
    if (order.getStatus() != OrderStatus.UNPAID) {
        throw new IllegalArgumentException("订单状态异常，无法完成");
    }

    orderMapper.updateStatus(orderId, OrderStatus.COMPLETED.name());

    Task task = order.getTask();
    int updated = taskMapper.updateStatusWithVersion(
            task.getId(),
            TaskStatus.COMPLETED.name(),
            task.getVersion(),
            TaskStatus.IN_PROGRESS.name()
    );
    if (updated == 0) {
        throw new IllegalStateException("任务状态已变更，无法完成");
    }

    // 【新增】触发积分/收益流水
    CoachProfile coach = order.getCoach();
    if (task.getType() == TaskType.CHARITY_WORK) {
        pointsService.addPoints(coachUserId, 50, "完成公益任务", "EARN");
        coach.setTotalPoints(coach.getTotalPoints() != null ? coach.getTotalPoints() + 50 : 50);
    } else {
        double commissionRate = 0.20;
        if (coach.getLevel() != null && coach.getLevel().getCommissionRate() != null) {
            commissionRate = coach.getLevel().getCommissionRate().doubleValue() / 100.0;
        }
        BigDecimal commission = order.getAmount().multiply(BigDecimal.valueOf(commissionRate));
        BigDecimal netAmount = order.getAmount().subtract(commission);
        RevenueRecord record = RevenueRecord.builder()
                .coachUserId(coachUserId)
                .orderId(orderId)
                .amount(netAmount)
                .type("ORDER_INCOME")
                .build();
        revenueRecordMapper.insert(record);
        coach.setTotalPoints(coach.getTotalPoints() != null ? coach.getTotalPoints() + 10 : 10);
    }

    coachMapper.updateById(coach);

    int totalPoints = coach.getTotalPoints() != null ? coach.getTotalPoints() : 0;
    List<CoachLevel> levels = jdbcTemplate.query(
            "SELECT * FROM coach_levels WHERE points_threshold <= ? ORDER BY points_threshold DESC LIMIT 1",
            new Object[]{totalPoints},
            (rs, rowNum) -> {
                CoachLevel cl = new CoachLevel();
                cl.setId(rs.getLong("id"));
                cl.setName(rs.getString("name"));
                cl.setCommissionRate(rs.getBigDecimal("commission_rate"));
                return cl;
            });
    if (!levels.isEmpty()) {
        coach.setLevel(levels.get(0));
        coachMapper.updateById(coach);
    }

    return toResponse(orderMapper.selectById(orderId));
}
```

### Step 4: 运行测试

- [ ] **启动后端，执行创建订单→完成订单流程，检查日志**

Run: `cd backend && ./gradlew bootRun`

Expected: 完成订单后日志显示 points_records 和 revenue_records 插入成功，订单状态更新为 COMPLETED。

---

## Task 4: 新增教练列表接口 + 指定教练接单接口

**Files:**
- Modify: `backend/src/main/java/cn/edu/swu/je/api/coaches/controller/CoachController.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/coaches/service/CoachService.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/coaches/dto/response/CoachResponse.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/order/controller/OrderController.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/mapper/ReviewMapper.java`
- Modify: `frontend/src/api/index.js`

### Step 1: 添加教练列表 DTO 字段

- [ ] **在 `CoachResponse.java` 中添加统计字段**

```java
@Schema(description = "教练等级名称")
private String levelName;

@Schema(description = "完成订单数")
private int orderCount;

@Schema(description = "平均评分")
private Double avgRating;

@Schema(description = "评价数")
private int reviewCount;
```

### Step 2: 添加教练列表服务方法

- [ ] **在 `CoachService.java` 中添加列表方法，并注入 OrderMapper、ReviewMapper**

```java
private final OrderMapper orderMapper;
private final ReviewMapper reviewMapper;

public List<CoachResponse> getAllCoaches() {
    List<CoachProfile> coaches = coachMapper.selectAllWithLevel();
    return coaches.stream()
            .filter(c -> "APPROVED".equals(c.getStatus()))
            .map(this::toResponse)
            .collect(Collectors.toList());
}

private CoachResponse toResponse(CoachProfile coach) {
    CoachResponse resp = new CoachResponse();
    resp.setId(coach.getId());
    resp.setUserId(coach.getUser() != null ? coach.getUser().getId() : null);
    resp.setUsername(coach.getUser() != null ? coach.getUser().getUsername() : null);
    resp.setBio(coach.getBio());
    resp.setExpertise(coach.getExpertise());
    resp.setStatus(coach.getStatus());
    resp.setTotalPoints(coach.getTotalPoints());
    resp.setLevelName(coach.getLevel() != null ? coach.getLevel().getName() : "青铜");
    
    List<Order> orders = orderMapper.selectByCoachId(coach.getId());
    resp.setOrderCount(orders.size());
    
    List<Review> reviews = reviewMapper.selectByCoachOrders(coach.getId());
    if (!reviews.isEmpty()) {
        resp.setAvgRating(reviews.stream().mapToInt(Review::getRating).average().orElse(0));
        resp.setReviewCount(reviews.size());
    }
    return resp;
}
```

### Step 3: 添加教练列表 Controller

- [ ] **在 `CoachController.java` 中添加**

```java
@Operation(summary = "获取所有认证教练列表", description = "返回所有已认证教练的档案信息，含评分统计")
@GetMapping
public ApiResponse<List<CoachResponse>> getAllCoaches() {
    return ApiResponse.success("查询成功", coachService.getAllCoaches());
}
```

### Step 4: 添加指定教练接单接口

- [ ] **在 `OrderController.java` 中添加**

```java
@Operation(summary = "指定教练接单", description = "发布者直接指定某位教练接取任务")
@PostMapping("/assign")
public ApiResponse<OrderResponse> assignOrder(
        @Parameter(description = "任务ID") @RequestParam Long taskId,
        @Parameter(description = "教练用户ID") @RequestParam Long coachUserId) {
    try {
        return ApiResponse.success("已指定教练接单", orderService.createOrder(taskId, coachUserId));
    } catch (IllegalArgumentException e) {
        return ApiResponse.error(400, e.getMessage());
    } catch (IllegalStateException e) {
        return ApiResponse.error(409, e.getMessage());
    }
}
```

### Step 5: 在 ReviewMapper 中补充根据教练ID查评价的方法

- [ ] **添加方法**

```java
@Select("SELECT r.* FROM reviews r " +
        "INNER JOIN orders o ON r.order_id = o.id " +
        "WHERE o.coach_id = #{coachId} ORDER BY r.created_at DESC")
List<Review> selectByCoachOrders(@Param("coachId") Long coachId);
```

### Step 6: api/index.js 增加前端接口

- [ ] **在末尾新增**

```javascript
export function getCoachesList() {
  return api.get('/coaches')
}

export function assignOrder(taskId, coachUserId) {
  return api.post('/order/assign', null, {
    params: { taskId, coachUserId },
    headers: { 'X-User-Id': localStorage.getItem('userId') }
  })
}

export function getUserStats(userId) {
  return api.get(`/users/${userId || localStorage.getItem('userId')}/stats`)
}

export function getPointsLeaderboard() {
  return api.get('/points/leaderboard')
}
```

---

## Task 5: 创新点 — 运动能力雷达图

**Files:**
- Create: `frontend/src/components/StatsRadar.vue`
- Modify: `frontend/src/views/ProfilePage.vue`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/users/controller/UserController.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/users/service/UserServiceImpl.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/mapper/TaskMapper.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/mapper/PointsRecordMapper.java`

### Step 1: 后端添加用户统计查询

- [ ] **在 `TaskMapper.java` 添加新查询方法**

```java
@Select("SELECT COUNT(*) FROM tasks t " +
        "INNER JOIN orders o ON o.task_id = t.id " +
        "WHERE t.publisher_id = #{userId} AND t.category = #{category} " +
        "AND o.status = 'COMPLETED'")
int countCompletedByPublisherAndCategory(@Param("userId") Long userId, @Param("category") String category);

@Select("SELECT COUNT(*) FROM tasks t " +
        "INNER JOIN orders o ON o.task_id = t.id " +
        "WHERE t.publisher_id = #{userId} AND t.type = #{type} " +
        "AND o.status = 'COMPLETED'")
int countCompletedByPublisherAndType(@Param("userId") Long userId, @Param("type") String type);
```

- [ ] **在 `PointsRecordMapper.java` 添加按类型统计**

```java
@Select("SELECT COALESCE(SUM(points), 0) FROM points_records WHERE user_id = #{userId} AND type = #{type}")
int sumPointsByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);
```

### Step 2: 后端添加用户统计接口

- [ ] **在 `UserServiceImpl.java` 添加实现**

```java
public Map<String, Object> getUserStats(Long userId) {
    Map<String, Object> stats = new LinkedHashMap<>();
    stats.put("endurance", taskMapper.countCompletedByPublisherAndCategory(userId, "RUNNING"));
    stats.put("flexibility", taskMapper.countCompletedByPublisherAndCategory(userId, "YOGA")
            + taskMapper.countCompletedByPublisherAndCategory(userId, "TAIJI"));
    stats.put("strength", taskMapper.countCompletedByPublisherAndCategory(userId, "FITNESS"));
    stats.put("coordination", taskMapper.countCompletedByPublisherAndCategory(userId, "BASKETBALL"));
    
    int charityTasks = taskMapper.countCompletedByPublisherAndType(userId, "CHARITY_WORK");
    int charityPoints = pointsRecordMapper.sumPointsByUserIdAndType(userId, "EARN");
    stats.put("charity", charityTasks * 10 + charityPoints / 10);
    
    return stats;
}
```

- [ ] **在 `UserController.java` 添加接口**

```java
@Operation(summary = "获取用户运动统计", description = "按运动分类统计用户完成的任务数，用于雷达图展示")
@GetMapping("/{id}/stats")
public ApiResponse<Map<String, Object>> getUserStats(@PathVariable Long id) {
    return ApiResponse.success("查询成功", userService.getUserStats(id));
}
```

### Step 3: 创建 StatsRadar.vue 组件

- [ ] **创建 `frontend/src/components/StatsRadar.vue`**

```vue
<template>
  <div class="radar-wrapper">
    <canvas ref="canvasRef" :width="size" :height="size"></canvas>
    <div v-if="!hasData" class="radar-empty">
      <span class="material-symbols-outlined">monitoring</span>
      <p>完成运动任务后生成你的能力雷达图</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'

const props = defineProps({
  stats: { type: Object, default: () => ({}) },
  size: { type: Number, default: 280 }
})

const canvasRef = ref(null)
const hasData = ref(false)

function drawRadar() {
  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const cx = props.size / 2
  const cy = props.size / 2
  const radius = props.size * 0.38

  const labels = ['耐力', '柔韧', '力量', '协调', '公益值']
  const keys = ['endurance', 'flexibility', 'strength', 'coordination', 'charity']
  const values = keys.map(k => props.stats[k] || 0)
  const maxVal = Math.max(...values, 5)

  hasData.value = values.some(v => v > 0)
  if (!hasData.value) return

  ctx.clearRect(0, 0, props.size, props.size)

  const levels = 4
  for (let l = 1; l <= levels; l++) {
    const r = (radius / levels) * l
    ctx.beginPath()
    for (let i = 0; i < labels.length; i++) {
      const angle = (Math.PI * 2 * i) / labels.length - Math.PI / 2
      const x = cx + r * Math.cos(angle)
      const y = cy + r * Math.sin(angle)
      i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y)
    }
    ctx.closePath()
    ctx.strokeStyle = 'rgba(168, 162, 158, 0.3)'
    ctx.lineWidth = 1
    ctx.stroke()
  }

  for (let i = 0; i < labels.length; i++) {
    const angle = (Math.PI * 2 * i) / labels.length - Math.PI / 2
    ctx.beginPath()
    ctx.moveTo(cx, cy)
    ctx.lineTo(cx + radius * Math.cos(angle), cy + radius * Math.sin(angle))
    ctx.strokeStyle = 'rgba(168, 162, 158, 0.3)'
    ctx.stroke()
  }

  ctx.beginPath()
  for (let i = 0; i < labels.length; i++) {
    const angle = (Math.PI * 2 * i) / labels.length - Math.PI / 2
    const r = (values[i] / maxVal) * radius
    const x = cx + r * Math.cos(angle)
    const y = cy + r * Math.sin(angle)
    i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y)
  }
  ctx.closePath()
  ctx.fillStyle = 'rgba(249, 115, 22, 0.15)'
  ctx.fill()
  ctx.strokeStyle = '#F97316'
  ctx.lineWidth = 2
  ctx.stroke()

  for (let i = 0; i < labels.length; i++) {
    const angle = (Math.PI * 2 * i) / labels.length - Math.PI / 2
    const r = (values[i] / maxVal) * radius
    const x = cx + r * Math.cos(angle)
    const y = cy + r * Math.sin(angle)
    ctx.beginPath()
    ctx.arc(x, y, 4, 0, Math.PI * 2)
    ctx.fillStyle = '#F97316'
    ctx.fill()
  }

  ctx.fillStyle = '#57534E'
  ctx.font = '12px Lexend, sans-serif'
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  for (let i = 0; i < labels.length; i++) {
    const angle = (Math.PI * 2 * i) / labels.length - Math.PI / 2
    const labelR = radius + 22
    const x = cx + labelR * Math.cos(angle)
    const y = cy + labelR * Math.sin(angle)
    ctx.fillText(`${labels[i]} ${values[i]}`, x, y)
  }
}

onMounted(drawRadar)
watch(() => props.stats, drawRadar, { deep: true })
</script>

<style scoped>
.radar-wrapper { position: relative; display: flex; justify-content: center; }
.radar-empty {
  position: absolute; inset: 0; display: flex; flex-direction: column;
  align-items: center; justify-content: center; color: var(--color-ink-muted); gap: 8px;
}
.radar-empty .material-symbols-outlined { font-size: 48px; }
.radar-empty p { font-size: 13px; text-align: center; }
</style>
```

### Step 4: 在 ProfilePage.vue 中集成雷达图

- [ ] **在模板中合适位置插入雷达图**

```html
<div class="profile-section">
  <h3>运动能力雷达</h3>
  <StatsRadar :stats="userStats" />
</div>
```

```javascript
import StatsRadar from '../components/StatsRadar.vue'

const userStats = ref({})

onMounted(async () => {
  try {
    const res = await getUserStats()
    if (res.success) userStats.value = res.data
  } catch (e) { /* ignore */ }
})
```

---

## Task 6: 创新点 — 公益排行榜

**Files:**
- Modify: `frontend/src/views/PointsPage.vue`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/points/controller/PointsController.java`
- Modify: `backend/src/main/java/cn/edu/swu/je/api/points/service/PointsService.java`

### Step 1: 后端添加排行榜接口

- [ ] **在 `PointsService.java` 添加，并注入 CoachMapper**

```java
private final CoachMapper coachMapper;

public List<Map<String, Object>> getLeaderboard(int limit) {
    List<CoachProfile> coaches = coachMapper.selectAllWithLevel();
    return coaches.stream()
            .filter(c -> c.getTotalPoints() != null && c.getTotalPoints() > 0)
            .sorted((a, b) -> b.getTotalPoints().compareTo(a.getTotalPoints()))
            .limit(limit)
            .map(c -> {
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("userId", c.getUser() != null ? c.getUser().getId() : null);
                entry.put("username", c.getUser() != null ? c.getUser().getUsername() : "未知");
                entry.put("points", c.getTotalPoints());
                entry.put("levelName", c.getLevel() != null ? c.getLevel().getName() : "青铜");
                return entry;
            }).collect(Collectors.toList());
}
```

- [ ] **在 `PointsController.java` 添加接口**

```java
@Operation(summary = "公益排行榜", description = "按公益积分排名，取前N名")
@GetMapping("/leaderboard")
public ApiResponse<List<Map<String, Object>>> getLeaderboard(
        @RequestParam(defaultValue = "10") int limit) {
    return ApiResponse.success("查询成功", pointsService.getLeaderboard(limit));
}
```

### Step 2: 在 PointsPage.vue 添加排行榜标签

- [ ] **在模板中添加 tab 切换和排行榜区块**

```html
<!-- tab 切换按钮 -->
<div class="tab-bar">
  <button :class="{ active: activeTab === 'points' }" @click="activeTab = 'points'">我的积分</button>
  <button :class="{ active: activeTab === 'leaderboard' }" @click="activeTab = 'leaderboard'">排行榜</button>
</div>

<!-- 排行榜区块 -->
<template v-if="activeTab === 'leaderboard'">
  <div class="leaderboard-section">
    <h3>公益排行榜 Top 10</h3>
    <div v-if="leaderboard.length === 0" class="empty">暂无排行数据</div>
    <div v-for="(item, index) in leaderboard" :key="item.userId" class="rank-item">
      <span class="rank-num" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
      <span class="rank-name">{{ item.username }}</span>
      <span class="rank-level">{{ item.levelName }}</span>
      <span class="rank-points">{{ item.points }} 积分</span>
    </div>
  </div>
</template>
```

```javascript
const activeTab = ref('points')
const leaderboard = ref([])

async function loadLeaderboard() {
  try {
    const res = await getPointsLeaderboard()
    if (res.success) leaderboard.value = res.data || []
  } catch (e) { console.error(e) }
}

onMounted(() => {
  loadLeaderboard()
})
```

添加样式：

```css
.tab-bar { display: flex; gap: 8px; margin-bottom: 20px; }
.tab-bar button {
  padding: 8px 20px; border: 1px solid var(--color-border); border-radius: var(--radius-pill);
  background: var(--color-surface); font-family: var(--font-family); cursor: pointer;
  font-size: 14px; color: var(--color-ink-secondary); transition: all var(--transition-fast);
}
.tab-bar button.active { background: var(--gradient-primary); color: var(--color-surface); border-color: transparent; }
.rank-item { display: flex; align-items: center; gap: 12px; padding: 12px 0; border-bottom: 1px solid var(--color-border-light); }
.rank-num { width: 28px; height: 28px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 13px; background: var(--color-border-light); color: var(--color-ink-secondary); }
.rank-num.rank-1 { background: #F59E0B; color: #fff; }
.rank-num.rank-2 { background: #9CA3AF; color: #fff; }
.rank-num.rank-3 { background: #D97706; color: #fff; }
.rank-name { flex: 1; font-weight: 600; font-size: 14px; }
.rank-level { font-size: 12px; color: var(--color-ink-muted); }
.rank-points { font-weight: 700; color: var(--color-primary); font-size: 14px; }
```

---

## Task 7: 教练广场页面

**Files:**
- Create: `frontend/src/views/CoachesPage.vue`
- Modify: `frontend/src/components/AppSidebar.vue`
- Modify: `frontend/src/router/index.js`

### Step 1: 创建 CoachesPage.vue

- [ ] **创建 `frontend/src/views/CoachesPage.vue`**

完整模板请参考设计文档，核心功能：
1. 搜索框（按姓名过滤教练）
2. 筛选标签（全部/篮球/瑜伽/跑步/太极）
3. 教练卡片网格（卡片含头像、姓名、专长标签、等级、评分、订单数）
4. 点击卡片打开详情弹窗
5. 弹窗内展示教练简介、统计信息
6. 弹窗内点击"指定教练"展开下单表单
7. 下单流程：创建任务 → 指定教练接单

### Step 2: 修改 router/index.js

- [ ] **在路由表中添加**

```javascript
{
  path: '/coaches',
  name: 'CoachesPage',
  component: () => import('../views/CoachesPage.vue'),
  meta: { requiresAuth: true }
}
```

### Step 3: 修改 AppSidebar.vue

- [ ] **在合适的菜单位置插入导航项**

```html
<router-link to="/coaches" class="nav-item" active-class="active">
  <span class="material-symbols-outlined">groups</span>
  <span class="nav-label">教练广场</span>
</router-link>
```

---

## Task 8: 界面增强 — 过渡动画 + Toast + 卡片优化

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/components/AppLayout.vue`
- Modify: `frontend/src/views/TaskMarketplace.vue`

### Step 1: App.vue 添加路由过渡

- [ ] **在 `<template>` 中包裹 transition**

```html
<router-view v-slot="{ Component }">
  <transition name="page-fade" mode="out-in">
    <component :is="Component" />
  </transition>
</router-view>
```

```css
.page-fade-enter-active, .page-fade-leave-active {
  transition: opacity 0.2s ease;
}
.page-fade-enter-from, .page-fade-leave-to {
  opacity: 0;
}
```

### Step 2: AppLayout.vue 添加全局 Toast

- [ ] **在模板底部增加 toast 容器**

```html
<Teleport to="body">
  <div v-if="toast.visible" class="global-toast" :class="toast.type">{{ toast.message }}</div>
</Teleport>
```

```javascript
import { ref, reactive, provide } from 'vue'

const toast = reactive({ visible: false, message: '', type: 'success' })

function showToast(message, type = 'success', duration = 3000) {
  toast.message = message
  toast.type = type
  toast.visible = true
  setTimeout(() => { toast.visible = false }, duration)
}

provide('showToast', showToast)
```

```css
.global-toast {
  position: fixed; top: 20px; right: 20px; z-index: 9999;
  padding: 12px 24px; border-radius: var(--radius-sm); font-size: 14px;
  font-weight: 600; box-shadow: var(--shadow-lg);
  animation: toast-in 0.3s ease;
}
.global-toast.success { background: var(--color-success); color: var(--color-surface); }
.global-toast.error { background: var(--color-error); color: var(--color-surface); }
@keyframes toast-in {
  from { opacity: 0; transform: translateX(40px); }
  to { opacity: 1; transform: translateX(0); }
}
```

### Step 3: TaskMarketplace.vue 卡片优化

- [ ] **给卡片类添加 hover 效果**

```css
.task-card {
  transition: all var(--transition-fast);
}
.task-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}
```

- [ ] **公益/付费标签区分颜色**

```css
.type-badge.charity { background: var(--color-charity-bg); color: var(--color-charity); }
.type-badge.paid { background: var(--color-paid-bg); color: var(--color-paid); }
```

---

## 自审检查

- [ ] **Spec 覆盖度**: 每个需求点都有对应的 Task
- [ ] **占位符检查**: 无 "TBD", "TODO", "implement later" 等占位符
- [ ] **类型一致性**: 所有方法签名、字段名、组件名前后一致
- [ ] **文件路径准确**: 所有路径都是相对于项目根目录的绝对路径
