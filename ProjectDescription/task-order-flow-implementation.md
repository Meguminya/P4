# 用户发单 → 任务广场 → 教练接单 → 用户确认完成：实施指南（中文）

目标：实现最小可运行端到端流程——用户发布任务出现在任务广场，教练在任务广场接单并生成订单，用户确认完成后订单状态更新。

前提：项目遵循 CLAUDE.md 中约定（后端 Spring Boot + JPA/MyBatis，前端 Vue3，API 返回 ApiResponse<T>），开发时使用 H2（dev）或 MySQL（prod）。

总原则：小步快跑，TDD（先写失败测试），每个任务一个提交。

目录（按任务执行）：
- 任务 1：确认/补齐模型与 DB 约束（schema + 实体） — 预计 30–45 分钟
- 任务 2：后端：实现接单接口与业务（Service + Controller + 测试） — 1.5–2 小时
- 任务 3：后端：实现用户确认完成接口（Service + Controller + 测试） — 45 分钟
- 任务 4：前端：Axios headers 与 TaskMarketplace、TaskDetail 按钮交互 — 1 小时
- 任务 5：并发测试（服务层并发接单场景） — 45 分钟
- 任务 6：手动验收与文档、提交 PR 文案 — 30 分钟

---

任务 1：确认/补齐模型与 DB（路径）
- 检查文件：
  - backend/src/main/java/cn/edu/swu/je/model/Task.java:1
  - backend/src/main/java/cn/edu/swu/je/model/Order.java:1
  - backend/src/main/java/cn/edu/swu/je/enums/TaskStatus.java:1
  - backend/src/main/java/cn/edu/swu/je/enums/OrderStatus.java:1
  - resources/schema.sql（或 resources/db/schema.sql）:1

要点：
- Task 至少包含字段：id, title, description, creatorId（发布者用户 id）, status（TaskStatus）, @Version（乐观锁）
- Order 至少包含字段：id, taskId, coachId, userId（发布者 id）, status（OrderStatus）, createdAt
- 在 schema.sql 中确保对 orders.task_id 有 UNIQUE 约束：

示例 SQL（添加到 schema.sql）：

ALTER TABLE orders ADD CONSTRAINT uq_orders_task_id UNIQUE (task_id);

如果 Task 实体缺 @Version，请添加：

@Entity
public class Task {
    @Id @GeneratedValue
    private Long id;
    private Long creatorId;
    private String title;
    private String description;
    private TaskStatus status;
    @Version
    private Long version;
    // getters/setters
}

提交信息示例：
- feat(db): add unique constraint orders.task_id and Task.version

成功标准：实体包含字段且数据库有唯一约束，应用可用（./gradlew test 通过基础测试）。

---

任务 2：后端 — 接单逻辑（TDD）
Files to change:
- backend/src/main/java/cn/edu/swu/je/api/order/OrderController.java:1
- backend/src/main/java/cn/edu/swu/je/api/order/OrderService.java:1
- backend/src/test/java/cn/edu/swu/je/api/order/OrderControllerTest.java:1

API 设计：
- POST /api/orders  请求体 { "taskId": 123 }
  - Header: Authorization: Bearer <jwt>, X-User-Id: <coachId>
  - 成功：200, ApiResponse.data = order
  - 并发冲突：409, ApiResponse.success = false

最小测试（MockMvc）示例：

@Test
public void acceptTask_conflictWhenTaken() throws Exception {
    // Arrange: create task in OPEN state
    // Act: call POST /api/orders twice concurrently (or call once after service forcing status change)
    // Assert: one 200, one 409
}

OrderService 最小实现：

@Service
public class OrderService {
    @Autowired
    private TaskRepository taskRepo;
    @Autowired
    private OrderRepository orderRepo;

    @Transactional
    public Order acceptTask(Long taskId, Long coachId) {
        Task task = taskRepo.findById(taskId).orElseThrow(() -> new NotFoundException("task"));
        if (task.getStatus() != TaskStatus.OPEN) {
            throw new IllegalStateException("任务已被接单");
        }
        task.setStatus(TaskStatus.ASSIGNED);
        taskRepo.save(task);

        Order order = new Order();
        order.setTaskId(taskId);
        order.setCoachId(coachId);
        order.setUserId(task.getCreatorId());
        order.setStatus(OrderStatus.ASSIGNED);
        return orderRepo.save(order);
    }
}

Controller 捕获并发/乐观锁异常：

@PostMapping("/api/orders")
public ApiResponse<Order> accept(@RequestBody Map<String,Long> body, @RequestHeader("X-User-Id") Long coachId) {
    try {
        Order o = orderService.acceptTask(body.get("taskId"), coachId);
        return ApiResponse.success(o);
    } catch (OptimisticLockingFailureException | IllegalStateException ex) {
        return ApiResponse.error(409, "任务已被接单");
    }
}

提交信息示例：
- feat(order): add acceptTask service + controller + tests

成功标准：OrderControllerTest 中并发场景断言通过，单用户正常接单返回 200。

---

任务 3：后端 — 用户确认完成
Files:
- backend/src/main/java/cn/edu/swu/je/api/order/OrderController.java:1
- backend/src/main/java/cn/edu/swu/je/api/order/OrderService.java:1
- backend/src/test/java/cn/edu/swu/je/api/order/OrderControllerTest.java:1

API：
- PUT /api/orders/{orderId}/confirm
  - Header: Authorization, X-User-Id (必须为任务发布者 userId)
  - 成功：200, 订单状态变为 COMPLETED
  - 非法：403 或 400

服务层伪码：

@Transactional
public Order confirmCompletion(Long orderId, Long userId) {
    Order order = orderRepo.findById(orderId).orElseThrow(...);
    if (!order.getUserId().equals(userId)) throw new AccessDeniedException();
    order.setStatus(OrderStatus.COMPLETED);
    taskRepo.findById(order.getTaskId()).ifPresent(t -> { t.setStatus(TaskStatus.COMPLETED); taskRepo.save(t); });
    return orderRepo.save(order);
}

测试覆盖：owner 非发布者确认不能通过，发布者能通过并更新 Task 状态。

提交信息示例：
- feat(order): add confirm completion endpoint and tests

成功标准：确认接口通过测试，前端能收到 200 并刷新列表。

---

任务 4：前端 最小接入（Vue）
修改文件：
- frontend/src/api/index.js:1
- frontend/src/views/TaskMarketplace.vue:1
- frontend/src/views/TaskDetail.vue:1
- frontend/src/views/CoachOrders.vue:1 或 frontend/src/views/UserOrders.vue:1

1) axios 拦截器（确保 header）

// frontend/src/api/index.js
import axios from 'axios';
const instance = axios.create({ baseURL: '/api' });
instance.interceptors.request.use(cfg => {
  const token = localStorage.getItem('token');
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  const uid = localStorage.getItem('userId');
  if (uid) cfg.headers['X-User-Id'] = uid;
  return cfg;
});
export default instance;

2) TaskMarketplace 简化示例：

<template>
  <div v-for="t in tasks" :key="t.id">
    <h3>{{ t.title }}</h3>
    <button v-if="isCoach" @click="accept(t.id)">接单</button>
  </div>
</template>

<script>
import api from '@/api';
export default {
  data: () => ({ tasks: [] }),
  methods: {
    async fetch() { this.tasks = (await api.get('/tasks?status=OPEN')).data.data; },
    async accept(taskId) {
      try {
        await api.post('/orders', { taskId });
        alert('接单成功');
        this.fetch();
      } catch (e) {
        alert(e.response?.data?.message || '接单失败');
      }
    }
  },
  mounted() { this.fetch(); }
}
</script>

3) TaskDetail 添加发布者的“确认完成”按钮：
- 触发 PUT /api/orders/{orderId}/confirm

提交示例信息：
- feat(ui): wire task marketplace accept button and axios headers

成功标准：在浏览器中用户发布任务后能在市场页看到；教练点击接单，返回成功并在列表消失或状态变化；发布者可确认完成。

---

任务 5：并发测试（服务层）
- 编写一个 Service 层集成测试，使用 CountDownLatch 启动两个线程同时调用 acceptTask，断言只有一个成功。

示例伪码：

@Test
public void concurrentAccept_onlyOneSucceeds() throws Exception {
    ExecutorService es = Executors.newFixedThreadPool(2);
    CountDownLatch latch = new CountDownLatch(1);
    Future<Boolean> f1 = es.submit(() -> { latch.await(); try { service.acceptTask(taskId, coach1); return true; } catch(...) { return false; } });
    Future<Boolean> f2 = es.submit(() -> { latch.await(); try { service.acceptTask(taskId, coach2); return true; } catch(...) { return false; } });
    latch.countDown();
    int success = (f1.get()?1:0) + (f2.get()?1:0);
    assertEquals(1, success);
}

提交信息：
- test(order): add concurrency test for acceptTask

成功标准：并发测试通过；若失败，原因可能是事务/锁设置不正确。

---

任务 6：手动验证 & 文档
手工步骤：
1. 启动后端：cd backend && ./gradlew bootRun
2. 启动前端：cd frontend && npm run serve
3. 使用两浏览器或无痕窗口登录不同用户（user vs coach）
4. user 发单 → marketplace 可见
5. coach 点击接单 → 成功（另一个 coach 再点应收到失败）
6. user 在 TaskDetail/我的订单 界面点击“确认完成” → 订单、任务状态变为 COMPLETED

PR 提交说明样例（短）：
- feat(task/order): end-to-end task publish → accept → confirm flow

---

附注/常见问题：
- API 返回包装：前端需读取 response.data.data（ApiResponse 结构）
- 临时头 X-User-Id：若 JWT 解码尚未集成前端需发送该头
- H2 与 MySQL：开发用 H2，生产启用 mysql profile 时请确认 schema 中的约束语法兼容

结束语：我已把这个实施计划保存为 ProjectDescription\task-order-flow-implementation.md。请先审阅里面的任务清单与提交顺序，确认后我可以帮你把每个任务拆成更小的具体变更（包括完整的测试代码、Controller/Service/DTO 代码块，以及前端组件补丁），或者你就按该文档逐步实现并在任意一步请求我生成具体的代码片段或测试样例。