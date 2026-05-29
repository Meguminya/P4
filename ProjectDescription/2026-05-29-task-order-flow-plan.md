# Task → Order → Confirm Flow Implementation Plan

> **REQUIRED SUB-SKILL:** TDD. Save plan here per user request.

Goal: Implement a minimal end-to-end flow where a user creates a task, it appears in the marketplace, a coach accepts it (creates an order), and the user confirms completion.

Architecture: Reuse existing backend controllers/services (Task, Order) and frontend pages (TaskCreate, TaskMarketplace, TaskDetail, CoachOrders, UserOrders). Keep changes minimal and incremental; validate via controller/service tests and manual UI checks.

Tech Stack: Java 21, Spring Boot 3, MyBatis/JPA, H2 (dev), Vue 3, Axios, Gradle, npm

---

### Task 1: Verify existing models & enums

Files to inspect (no code changes):
- backend/src/main/java/cn/edu/swu/je/model/Task.java
- backend/src/main/java/cn/edu/swu/je/model/Order.java
- backend/src/main/java/cn/edu/swu/je/enums/TaskStatus.java
- backend/src/main/java/cn/edu/swu/je/enums/OrderStatus.java

Checklist:
- [ ] Confirm Task has id, title, description, creatorId, status, @Version field
- [ ] Confirm Order links to taskId, coachId, userId and unique constraint on orders.task_id

Commands to run:
- cd backend && ./gradlew test --tests "*Mapper*" || ./gradlew test

Success: models contain required fields and DB constraints exist.

### Task 2: Add/adjust backend API (controller + service) — TDD

Files:
- Modify: backend/src/main/java/cn/edu/swu/je/api/tasks/TaskController.java
- Modify: backend/src/main/java/cn/edu/swu/je/api/order/OrderController.java
- Modify: backend/src/main/java/cn/edu/swu/je/api/tasks/TaskService.java
- Modify: backend/src/main/java/cn/edu/swu/je/api/order/OrderService.java
- Test: backend/src/test/java/cn/edu/swu/je/api/tasks/TaskControllerTest.java
- Test: backend/src/test/java/cn/edu/swu/je/api/order/OrderControllerTest.java

API to verify/implement:
- POST /api/tasks — create task (body: title, description, price). Headers: Authorization: Bearer <jwt>, X-User-Id
- GET /api/tasks — list marketplace tasks (query status=OPEN)
- POST /api/orders — accept task (body: taskId). Headers: Authorization, X-User-Id (coach id)
- PUT /api/orders/{orderId}/confirm — user confirms completion (headers: Authorization, X-User-Id)

TDD Steps (example for accept flow):
- [ ] Write failing test OrderControllerTest.testAcceptTask_conflictWhenTaken() using MockMvc.
- [ ] Run `./gradlew test --tests "*OrderControllerTest"` to see failure.
- [ ] Implement minimal transactional logic in OrderService.acceptTask(): check task status == OPEN, set to ASSIGNED, create Order, save within @Transactional.
- [ ] Add optimistic locking handling (catch OptimisticLockingFailureException -> return 409).
- [ ] Run tests and commit.

Run/verify:
- ./gradlew test

Success: tests pass; API returns ApiResponse wrapper with 200 on success and 409 on concurrent accept.

### Task 3: Frontend: minimal UI wiring

Files:
- Modify: frontend/src/views/TaskCreate.vue
- Modify: frontend/src/views/TaskMarketplace.vue
- Modify: frontend/src/views/TaskDetail.vue
- Modify: frontend/src/views/CoachOrders.vue
- Modify: frontend/src/views/UserOrders.vue
- Modify: frontend/src/api/index.js (Axios client)

Steps:
- [ ] Ensure axios sends Authorization and X-User-Id headers (reuse existing interceptor in api/index.js)
- [ ] TaskCreate: POST /api/tasks then redirect to marketplace
- [ ] Marketplace: show tasks with Accept button for coaches (calls POST /api/orders)
- [ ] TaskDetail: show Accept (coach) and Confirm Completion (task owner) buttons
- [ ] CoachOrders / UserOrders: poll or refresh lists after actions

Local verify:
- cd frontend && npm install && npm run serve
- Use two browser windows (user and coach) or two accounts to simulate flow

Success: user creates task → visible in marketplace → coach clicks Accept → order created → user sees Confirm button → user clicks confirm → order status becomes COMPLETED

### Task 4: Concurrency & DB protections

Checklist (backend):
- [ ] UNIQUE constraint on orders.task_id exists (resources/db/schema.sql)
- [ ] Task entity has @Version and repository uses optimistic locking
- [ ] Order creation + task status flip wrapped in @Transactional
- [ ] Controller maps optimistic locking to 409 response

Tests:
- Add a service-level test that spawns two concurrent accept attempts and expects one success and one 409.

### Task 5: Tests & QA

Add tests:
- Controller tests for create/list/accept/confirm
- Service tests for concurrency
- Mapper tests if using MyBatis for listing

Manual QA steps:
1. Start backend (H2) and frontend
2. Login as user -> create task
3. Open marketplace as another account -> accept task
4. Try accepting again -> should fail
5. Back as user -> confirm completion -> verify coach order lists updated

### Task 6: Commit messages & small PR

Make small commits per task, example:
- feat(task): add acceptTask service + tests
- feat(api): wire axios headers
- test(order): add concurrency test

Notes & gotchas:
- APIs return ApiResponse<T> wrapper — respect it in frontend
- Dev uses H2; schema.sql / data.sql drive initial constraints
- Headers: frontend must send X-User-Id alongside JWT until full JWT decoding implemented

---

Plan saved here by request. Next: run Task 1 inspections and confirm any missing fields; tell me to proceed and I will open a TDD task (write failing test) for accept flow.