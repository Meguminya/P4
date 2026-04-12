# 项目综合设计 - 周进度报告

> **填写说明**：
> - 本报告每周填写一次，作为过程评价的重要依据
> - 报告内容应真实反映项目进展和个人贡献
> - 请在每周日晚 22:00 前提交至组长处，由组长汇总后提交
> - 提交地址：在个人的 GIT 项目中创建一个 reports 目录，每周的报告都提交到该目录下。
> - 提交格式：Markdown，文件名格式：`week_xx_report.md`

---

## 基本信息

| 项目 | 内容                                           |
|-----|----------------------------------------------|
| **报告周次** | 第 6 周                                        |
| **报告日期** | 2026 年 4 月 12 日                              |
| **团队名称** | 健行无忧团队                                       |
| **项目主题** | 健行无忧 - 科学运动服务平台                              |
| **报告人姓名** | 姬子鹏                                          |
| **报告人学号** | 222022320082002                              |
| **报告人角色** | 组长                                           |
| **本周 Git 提交次数** | 15 次                                          |
| **本周代码行数** | 约 1500 行（可使用 Git 统计：`git diff --stat HEAD~1`） |

---

## 一、本周工作总结

### 1.1 完成的功能/任务

| 任务编号  | 任务描述      | 完成度  | 负责人 | 备注                         |
|-------|-----------|------|-----|----------------------------|
| T-6-1 | RESTful API 架构重构 | 100% | 姬子鹏 | 将 auth 模块重构为 api 架构，包含 users/roles/permissions |
| T-6-2 | Permission 接口实现 | 100% | 姬子鹏 | getAllPermissions, getPermissionById |
| T-6-3 | Role 接口实现 | 100% | 姬子鹏 | getAllRoles, getRoleById, getRolePermissions |
| T-6-4 | User 接口实现 | 100% | 姬子鹏 | getUsers(分页), getUserById, deleteUser |
| T-6-5 | 全局异常处理配置 | 100% | 姬子鹏 | GlobalExceptionHandler 处理 IllegalArgumentException |
| T-6-6 | Controller 异常捕获 | 100% | 姬子鹏 | 为所有 Controller 添加 try-catch 异常处理 |
| T-6-7 | Swagger API 文档 | 100% | 姬子鹏 | 为所有接口添加 @Operation 和 @Tag 注解 |
| T-6-8 | 单元测试编写 | 100% | 姬子鹏 | 4 个 ControllerTest + 4 个 ServiceTest |
| T-6-9 | 用户更新接口（超额完成） | 100% | 姬子鹏 | PUT /api/users/{id} 接口 |

**完成度说明**：
- `100%`：已完成并测试通过
- `80%`：基本完成，有细节待优化
- `50%`：完成一半，仍在开发中
- `20%`：刚起步，遇到问题较多

---

### 1.2 技术实现要点

#### 功能 1：[RESTful API 架构设计与重构]

**实现思路**：
- 按照 `api/` 模块化架构组织代码：`api/auth/`、`api/users/`、`api/roles/`、`api/permissions/`
- 每个模块包含：`controller/`、`service/`、`dto/`
- 使用 DTO 模式进行数据转换，避免直接暴露实体类
- 实现统一的 `ApiResponse` 响应格式

**关键代码片段**：
```java
// ApiResponse 统一响应格式
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private Boolean success;
    private int code;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(String message, T data){
        return ApiResponse.<T> builder()
                .success(true)
                .code(200)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> badRequest(String message){
        return ApiResponse.<T> builder()
                .success(false)
                .code(400)
                .message(message)
                .build();
    }
}
```

**项目结构**：
api/
├── auth/
│   ├── controller/AuthController.java
│   ├── service/AuthService.java, AuthServiceImpl.java
│   └── dto/request/UserRegisterRequest.java
├── users/
│   ├── controller/UserController.java
│   ├── service/UserService.java, UserServiceImpl.java
│   └── dto/response/UserResponse.java, PageResult.java
├── roles/
│   ├── controller/RoleController.java
│   ├── service/RoleService.java, RoleServiceImpl.java
│   └── dto/response/RoleResponse.java
└── permissions/
├── controller/PermissionController.java
├── service/PermissionService.java, PermissionServiceImpl.java
└── dto/response/PermissionResponse.java

**遇到的难点及解决**：
- 难点：如何合理划分模块结构，避免循环依赖
- 解决方案：按照功能模块划分，每个模块独立，使用 DTO 进行数据转换，不直接依赖其他模块的实体类

---

#### 功能 2：[用户管理接口实现]

**实现思路**：
- 实现分页查询（支持按 username、email、enabled 筛选）
- 实现详情查询（包含用户的角色列表）
- 实现删除功能
- 实现用户更新功能（超额完成）

**关键代码片段**：
```java
// UserController - 用户更新接口
@Operation(summary = "更新用户", description = "根据ID更新用户信息")
@PutMapping("/{id}")
public ApiResponse<Void> updateUser(
        @PathVariable Long id,
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String email,
        @RequestParam(required = false) Boolean enabled) {
    try {
        userService.updateUser(id, username, email, enabled);
        return ApiResponse.success("更新成功", null);
    } catch (IllegalArgumentException e) {
        return ApiResponse.badRequest(e.getMessage());
    }
}
```

```java
// UserServiceImpl - 分页查询实现
@Override
public PageResult<UserResponse> getUsers(int page, int size,
        String username, String email, Boolean enabled) {
    // 限制每页最大数量
    if (size > 100) size = 100;
    if (size < 1) size = 10;

    // 构建查询参数
    Map<String, Object> params = new HashMap<>();
    params.put("offset", page * size);
    params.put("pageSize", size);
    if (username != null && !username.isEmpty()) params.put("username", username);
    if (email != null && !email.isEmpty()) params.put("email", email);
    if (enabled != null) params.put("enabled", enabled);

    // 执行查询
    List<User> users = userMapper.selectByPage(params);
    int total = userMapper.countUsers(params);

    return PageResult.<UserResponse>builder()
            .content(users.stream().map(this::convertBasic).collect(Collectors.toList()))
            .totalElements(total)
            .totalPages((int) Math.ceil((double) total / size))
            .currentPages(page)
            .pageSize(size)
            .build();
}
```

**遇到的难点及解决**：
- 难点：Controller 直接调用 Service 时，全局异常处理器不生效
- 解决方案：在每个 Controller 方法中添加 try-catch，手动捕获 Service 抛出的 IllegalArgumentException 并返回友好的错误响应

---

#### 功能 3：[单元测试编写]

**实现思路**：
- 为每个 Controller 编写测试：成功场景、失败场景、参数验证
- 为每个 Service 编写测试：边界条件、异常处理
- 使用 `@SpringBootTest` 和 `@ActiveProfiles("test")` 进行集成测试

**关键代码片段**：
```java
@SpringBootTest
@ActiveProfiles("test")
class PermissionControllerTest {

    @Autowired
    private PermissionController permissionController;

    @Test
    void testGetAllPermissions_Success() {
        // Given - 数据库已有初始数据（data.sql）

        // When - 调用接口
        ApiResponse<List<PermissionResponse>> response =
                permissionController.getAllPermissions();

        // Then - 验证成功
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(200, response.getCode());
        assertEquals("查询成功", response.getMessage());
        assertNotNull(response.getData());
        assertFalse(response.getData().isEmpty());
    }

    @Test
    void testGetPermissionById_NotFound() {
        // Given - 不存在的 ID
        Long permissionId = 9999L;

        // When
        ApiResponse<PermissionResponse> response =
                permissionController.getPermissionById(permissionId);

        // Then - 应该返回 400（业务异常）
        assertFalse(response.getSuccess());
        assertEquals(400, response.getCode());
        assertEquals("权限不存在", response.getMessage());
        assertNull(response.getData());
    }
}
```

**测试覆盖**：
| 测试类 | 测试方法数 | 覆盖场景 |
|--------|-----------|---------|
| PermissionControllerTest | 6 | 成功、失败、参数验证 |
| RoleControllerTest | 14 | 成功、失败、参数验证、业务逻辑 |
| UserControllerTest | 18 | 分页、筛选、成功、失败、参数验证 |
| AuthControllerTest | 12 | 成功、失败、参数验证 |
| UserServiceTest | 18 | 分页、筛选、成功、失败、参数验证 |
| RoleServiceTest | 14 | 成功、失败、参数验证、业务逻辑 |

**遇到的难点及解决**：
- 难点：单元测试直接调用 Controller 方法时，全局异常处理器不生效，导致 Service 抛出的异常直接传播到测试
- 解决方案：在 Controller 中添加 try-catch 手动捕获异常并返回 ApiResponse，而不是依赖全局异常处理器

---

## 二、技术收获与学习心得

### 2.1 本周学到的技术知识点

1. **[RESTful API 设计]**：
   - 学习场景：RBAC 权限系统接口设计
   - 掌握程度：☑️ 基本掌握
   - 学习心得：RESTful API 应该使用名词而非动词来命名端点，如 `/users` 而非 `/getUsers`。HTTP 方法（GET/POST/PUT/DELETE）对应 CRUD 操作，状态码应该准确反映结果。

2. **[DTO 模式]**：
   - 学习场景：实体类到响应对象的转换
   - 掌握程度：☑️ 基本掌握
   - 学习心得：DTO 可以过滤敏感字段、格式化数据、减少传输数据量。使用 Builder 模式创建 DTO 非常方便，可以只设置需要的字段。

3. **[Spring Boot 异常处理]**：
   - 学习场景：Controller 层异常处理
   - 掌握程度：☑️ 基本掌握
   - 学习心得：全局异常处理器 @RestControllerAdvice 只对 HTTP 请求生效，单元测试直接调用 Controller 方法时不会触发。因此 Controller 中也需要手动捕获异常，这是防御性编程的体现。

4. **[Swagger/OpenAPI 注解]**：
   - 学习场景：API 文档自动生成
   - 掌握程度：☑️ 了解
   - 学习心得：@Tag 给控制器分组，@Operation 描述接口详情，@Parameter 描述参数。只需要添加简单的 description 即可生成友好的 API 文档。

5. **[单元测试编写]**：
   - 学习场景：Controller 和 Service 测试
   - 掌握程度：☑️ 基本掌握
   - 学习心得：测试应该覆盖成功场景、失败场景、边界条件。使用 Given-When-Then 格式让测试代码更清晰。

---

### 2.2 代码质量改进

- [架构优化] 重构为 api 模块化架构，职责清晰
- [异常处理] 为所有 Controller 添加 try-catch 异常捕获
- [API 文档] 添加 Swagger 注解，方便前后端协作
- [测试覆盖] 编写完整的 Controller 和 Service 测试
- [代码规范] 统一使用 @Tag、@Operation 注解

**具体说明**：
- 将代码按照功能模块划分到 api/ 目录下，每个模块包含 controller、service、dto
- 确保所有 Controller 方法都能正确处理 Service 抛出的异常
- 使用 Swagger UI 可以方便地查看和测试所有接口

---

## 三、遇到的问题与解决方案

### 3.1 技术问题记录

| 问题编号  | 问题描述         | 影响范围   | 解决状态 | 解决方案                         | 参考链接 |
|-------|--------------|--------|---|------------------------------|--|
| P-6-1 | Controller 直接调用时全局异常处理器不生效 | 单元测试失败 | ✅ 已解决 | 在 Controller 中手动添加 try-catch |  |
| P-6-2 | @Valid 注解在直接调用时不生效 | 测试参数验证 | ✅ 已解决 | 在 Controller 中添加手动参数验证 |  |
| P-6-3 | @Email 注解验证无效 | 测试邮箱验证 | ✅ 已解决 | 添加正则表达式手动验证邮箱格式 |  |
| P-6-4 | RoleMapper.xml 缺少字段映射 | 角色详情返回为空 | ✅ 已解决 | 完善 resultMap，添加所有字段映射 |  |
| P-6-5 | Controller 缺少 @PathVariable | 路径参数获取失败 | ✅ 已解决 | 为路径参数添加 @PathVariable 注解 |  |

**解决状态说明**：
- ✅ 已解决：问题已完全解决
- ⏳ 进行中：正在解决，尚未完成
- ❌ 未解决：暂时搁置，需要后续处理

---

### 3.2 典型问题深度分析

**问题描述**：单元测试直接调用 Controller 方法时，全局异常处理器不生效

**问题分析**：
- 全局异常处理器 GlobalExceptionHandler 使用 @RestControllerAdvice 注解，它是通过 Spring MVC 的拦截器机制工作的
- 当我们通过 HTTP 请求访问 Controller 时，请求会经过拦截器，此时全局异常处理器会捕获异常
- 但在单元测试中直接调用 `permissionController.getPermissionById(9999L)` 时，异常直接抛出，没有经过拦截器

**解决过程**：
1. 尝试 1：修改测试代码，捕获异常（不优雅，测试代码变复杂）
2. 尝试 2：使用 MockMvc 进行测试（需要额外配置）
3. 最终方案：在 Controller 中添加 try-catch，手动捕获异常并返回 ApiResponse

**经验总结**：
- 防御性编程很重要：不能依赖全局异常处理器来处理所有异常
- Controller 应该自己处理业务异常，返回友好的错误响应
- 这样的设计也更符合单一职责原则

---

## 四、下周工作计划

### 4.1 计划完成的任务

| 任务编号  | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|-------|----------------|-------|-----|-----|
| T-7-1 | Spring Security 认证授权 | 100%  | 姬子鹏 | 高   |
| T-7-2 | JWT 令牌实现 | 100%   | 姬子鹏 | 高   |
| T-7-3 | 登录接口开发 | 100%   | 姬子鹏 | 高   |
| T-7-4 | 角色分配接口完善 | 100%  | 姬子鹏 | 中   |
| T-7-5 | 前端页面集成 | 80%  | 姬子鹏 | 中   |

**优先级说明**：
- 高：核心功能，必须完成
- 中：重要功能，尽量完成
- 低：锦上添花，可适当延后

---

### 4.2 需要提前准备的知识/技术

1. **[Spring Security + JWT]**：
   - 学习资源：[Spring Security 官方文档](https://spring.io/projects/spring-security)
   - 学习重点：认证流程、JWT 令牌生成和验证

2. **[前端集成]**：
   - 学习资源：[Vue.js 官方文档](https://vuejs.org/)
   - 学习重点：axios 调用后端 API、Token 存储

---

## 五、个人贡献声明（重要）

### 5.1 本周个人工作量统计

| 工作类型 | 具体内容                 | 工作量估计（小时）   |
|---------|----------------------|-------------|
| 架构设计 | RESTful API 模块化架构设计 | 2.0h        |
| 接口开发 | Permission/Role/User 接口实现 | 5.0h        |
| 异常处理 | Controller 异常捕获、全局异常处理器 | 2.0h        |
| API 文档 | Swagger 注解添加 | 1.5h        |
| 单元测试 | 8 个测试类编写与调试 | 5.0h        |
| 超额完成 | 用户更新接口实现 | 2.0h        |
| 问题调试 | 各种测试失败问题排查与修复 | 3.0h        |
| 文档编写 | 周报编写 | 1.5h        |
| Git 管理 | 15 次规范提交 | 1.0h        |
| 其他 | 查阅文档、AI 辅助学习 | 2.0h        |
| **合计** |                      | **25.0 小时** |

---

### 5.2 本周个人贡献亮点

1. **模块化架构设计**：将代码按照功能模块划分到 api/ 目录下，每个模块包含完整的 controller、service、dto，职责清晰，便于维护和扩展。

2. **完整的测试覆盖**：编写了 8 个测试类，覆盖所有 Controller 和 Service 方法，包括成功场景、失败场景、参数验证等。

3. **超额完成加分项**：实现了用户更新接口 PUT /api/users/{id}，比作业要求多完成了一个接口。

---

### 5.3 本周自我评价

| 评价维度 | 自我评分（1-5 分） | 说明                    |
|---------|------------|-----------------------|
| 代码质量 | 4.5 分        | 架构清晰，异常处理完善，测试覆盖率高 |
| 工作效率 | 4.0 分        | 功能较多，花费时间较长 |
| 团队协作 | 5.0 分        | 单人开发，进度可控 |
| 学习能力 | 5.0 分        | 快速掌握 RESTful API 设计 |
| 文档规范 | 4.0 分        | 周报及时完成 |
| **综合评分** | **4.5 分**  | 整体表现良好 |

**改进计划**：
1. 下周完善前端页面集成，实现完整的用户交互
2. 学习 Spring Security，实现安全的认证授权
3. 继续保持良好的代码规范和测试习惯

---

## 六、团队协作评价（仅组长填写）

### 6.1 本周团队整体进展

**团队目标完成情况**：目前单人开发
- 本周计划完成任务数：9 个
- 实际完成任务数：9 个
- 完成率：100%

**团队协作状态**：
- 个人独立开发，进度可控

---

## 七、对课程/老师的建议

### 7.1 本周课程内容反馈

| 评价维度 | 评分（1-5 分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 4 分     | 难度适中，需要理解 RESTful 设计原则 |
| 课程内容实用性 | 5 分    | 非常实用，直接应用到项目中 |
| 课堂教学效果 | 5 分    | 案例丰富，循序渐进 |
| 作业设计要求 | 5 分    | 要求明确，有挑战性 |

---

## 附录：参考资料

1. [RESTful API 设计最佳实践](https://zhuanlan.zhihu.com/p/61829312)
2. [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
3. [MyBatis 官方文档](https://mybatis.org/mybatis-3/zh/index.html)
4. [Swagger/OpenAPI 注解指南](https://swagger.io/docs/specification/)
5. [JUnit 5 用户指南](https://junit.org/junit5/docs/current/user-guide/)
6. [AI 辅助编程工具](https://www.doubao.com/chat/)
7. [DeepSeek AI](https://chat.deepseek.com/)

---

**报告人签名**：姬子鹏

**提交日期**：2026 年 4 月 12 日

---

## 教师评语（由教师填写）

| 评价项目 | 评分 | 评语 |
|---------|------|------|
| 工作量饱满度 | ___/20 | |
| 技术深度 | ___/20 | |
| 代码质量 | ___/20 | |
| 报告质量 | ___/20 | |
| 团队协作 | ___/20 | |
| **总分** | **___/100** | |

**教师签名**：____________________

**评定日期**：2026 年 4 月 12 日