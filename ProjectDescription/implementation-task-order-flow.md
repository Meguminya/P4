# 实现指南：用户发布任务 → 任务广场 → 教练接单 → 用户确认完成

目标：给出可逐步执行的实现计划，包含后端/前端关键代码片段、测试示例、每步应提交的 git commit 信息。按任务拆分，便于你逐个实现并提交。

总说明
- 开发模式：TDD（先写失败测试，再实现）。
- 后端技术栈：Spring Boot 3, JPA + MyBatis 共存（以现有模式为准）。
- 前端：Vue 3 + Axios（api/index.js 有拦截器）。
- API 响应格式：ApiResponse<T>（请前端读取 response.data.data）。
- 临时 Header：X-User-Id（前端在 JWT 解码前需发此头）。

任务列表（按顺序，每项一个小提交）

任务 1 — 确认/补齐实体与 DB 约束（30-45m）
- 文件：
  - backend/src/main/java/cn/edu/swu/je/model/Task.java
  - backend/src/main/java/cn/edu/swu/je/model/Order.java
  - resources/schema.sql
- 变更要点：Task 添加 @Version 字段；orders 表对 task_id 添加 UNIQUE 约束。
- SQL 示例（添加到 schema.sql）：
  ALTER TABLE orders ADD CONSTRAINT uq_orders_task_id UNIQUE (task_id);
- 提交信息：feat(db): add unique constraint orders.task_id and Task.version

任务 2 — 后端：接单接口 TDD（1.5h）
- 文件：
  - backend/src/main/java/cn/edu/swu/je/api/order/OrderController.java
  - backend/src/main/java/cn/edu/swu/je/api/order/OrderService.java
  - backend/src/test/java/cn/edu/swu/je/api/order/OrderControllerTest.java

- Controller（示例）：
@PostMapping("/api/orders")
public ApiResponse<Order> accept(@RequestBody Map<String,Long> body,
    @RequestHeader("X-User-Id") Long coachId) {
  try {
    Order o = orderService.acceptTask(body.get("taskId"), coachId);
    return ApiResponse.success(o);
  } catch (OptimisticLockingFailureException | IllegalStateException ex) {
    return ApiResponse.error(409, "任务已被接单");
  }
}

- Service（核心逻辑示例）：
@Transactional
public Order acceptTask(Long taskId, Long coachId) {
  Task task = taskRepo.findById(taskId).orElseThrow(NotFoundException::new);
  if (task.getStatus() != TaskStatus.OPEN) throw new IllegalStateException("已被接单");
  task.setStatus(TaskStatus.ASSIGNED);
  taskRepo.save(task);
  Order order = new Order(...); // set taskId, coachId, userId
  return orderRepo.save(order);
}

- 测试：写一个 MockMvc 测试以模拟两次接单，断言一次 200 一次 409（或用并发服务层测试）。
- 提交信息：feat(order): add acceptTask service + controller + tests

任务 3 — 后端：用户确认完成（45m）
- API：PUT /api/orders/{orderId}/confirm
- 校验：只有订单的发布者（userId）可以确认。
- Service 示例：在事务内把 order.status -> COMPLETED，并把对应 Task 状态更新为 COMPLETED。
- Controller 捕获权限错误返回 403。
- 提交信息：feat(order): add confirm completion endpoint and tests

任务 4 — 并发保护与 DB 层（30-45m）
- 确保：
  - orders.task_id UNIQUE
  - Task 实体有 @Version（乐观锁）
  - acceptTask 用 @Transactional
  - Controller 捕获 OptimisticLockingFailureException 映射到 409
- 增加服务层并发测试（CountDownLatch 或 ExecutorService）确保只有一个成功。
- 提交信息：test(order): add concurrency test for acceptTask

任务 5 — 前端最小接入（1h）
- 文件：
  - frontend/src/api/index.js（确保拦截器发送 Authorization 与 X-User-Id）
  - frontend/src/views/TaskMarketplace.vue（接单按钮）
  - frontend/src/views/TaskDetail.vue（确认完成按钮）

- axios 拦截器示例：
instance.interceptors.request.use(cfg => {
  const token = localStorage.getItem('token');
  if (token) cfg.headers.Authorization = `Bearer ${token}`;
  const uid = localStorage.getItem('userId');
  if (uid) cfg.headers['X-User-Id'] = uid;
  return cfg;
});

- Marketplace 接单示例（简化）：
async accept(taskId){
  try{ await api.post('/orders',{taskId}); alert('接单成功'); this.fetch(); }
  catch(e){ alert(e.response?.data?.message || '接单失败'); }
}

- TaskDetail：如果当前用户是发布者，显示“确认完成”按钮，调用 PUT /api/orders/{orderId}/confirm。
- 提交信息：feat(ui): wire task marketplace accept button and axios headers

任务 6 — 测试与手动验收（30m）
- 后端：运行 ./gradlew test
- 前端：npm run serve，使用两个浏览器/无痕窗口（user vs coach）执行完整流程。
- 手动步骤：
  1) user 发单 → 在市场页可见
  2) coach 接单 → 另一个 coach 再接应失败
  3) user 确认完成 → 状态更新为 COMPLETED
- 提交信息：test: add manual qa notes

任务 7 — 可选：实时通知（websocket / Server-Sent Events）（可后置）
- 建议：先用短轮询刷新列表（简单），在稳定后再加 WebSocket 推送。

常见注意事项
- ApiResponse 包装：前端读取 response.data.data
- H2 与 MySQL：schema.sql 保持兼容 SQL。
- 不要在 Controller 中吞掉异常，务必返回明确 HTTP 状态码以便前端处理。

文件保存
我已将本指南保存到：ProjectDescription/implementation-task-order-flow.md。你可以按任务顺序逐项实现，遇到某个任务需要完整的文件补丁（完整 Controller/Service/DTO/测试文件）时告诉我，我会为该任务生成可直接粘贴的完整源文件内容。

下一步建议：先执行任务 1（模型 & schema 校验），确认后我为任务 2 生成完整的测试用例和 Controller/Service 代码片段以供你粘贴实现。