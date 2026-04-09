# RESTful API 开发教程

> 本教程以"用户注册"功能为例，帮助学生理解如何基于 Spring Boot 框架实现 RESTful 风格的 API 接口。

## 目录

1. [RESTful API 基础概念](#1-restful-api-基础概念)
2. [分层架构设计](#2-分层架构设计)
3. [实现步骤](#3-实现步骤)
4. [测试API](#4-测试api)
5. [常见问题](#5-常见问题)

---

## 1. RESTful API 基础概念

### 1.1 什么是 RESTful API？

REST（Representational State Transfer）是一种软件架构风格，RESTful API 是遵循 REST 架构风格的 Web API。

**核心原则：**

| 原则 | 说明 | 示例 |
|------|------|------|
| **资源导向** | 一切皆资源，用 URI 表示 | `/api/users` 表示用户资源 |
| **统一接口** | 使用标准 HTTP 方法 | GET（查询）、POST（创建）、PUT（更新）、DELETE（删除） |
| **无状态** | 每个请求包含所有必要信息 | 不依赖会话状态 |
| **分层系统** | 客户端不知道是连接到终端服务器还是中间层 | 可以有缓存层、负载均衡 |

### 1.2 HTTP 方法与资源操作

```
GET    /api/users          → 查询用户列表
GET    /api/users/123      → 查询指定用户
POST   /api/users          → 创建新用户
PUT    /api/users/123      → 更新指定用户
DELETE /api/users/123      → 删除指定用户
```

### 1.3 统一响应格式

本项目使用统一的 API 响应格式：

```json
{
  "success": true,          // 请求是否成功
  "code": 200,              // HTTP 状态码
  "message": "操作成功",     // 响应消息
  "data": { "userId": 123 } // 响应数据（可选）
}
```

---

## 2. 分层架构设计

本项目的分层架构（从上到下）：

```
┌─────────────────────────────────────────┐
│           Controller 层                 │  ← 接收 HTTP 请求
│  (处理请求路由、参数验证、响应封装)        │
├─────────────────────────────────────────┤
│           Service 层                    │  ← 业务逻辑处理
│  (业务规则、事务管理、数据处理)            │
├─────────────────────────────────────────┤
│           Mapper 层                     │  ← 数据访问
│  (SQL 执行、数据库操作)                   │
├─────────────────────────────────────────┤
│           Database                      │  ← 数据存储
└─────────────────────────────────────────┘
```

**各层职责：**

- **Controller 层**：处理 HTTP 请求和响应，不包含业务逻辑
- **Service 层**：实现业务逻辑，协调多个 Mapper 完成复杂操作
- **Mapper 层**：执行数据库操作（已实现）

---

## 3. 实现步骤

### Step 1: 创建 DTO（数据传输对象）

**问题：为什么需要 DTO？**

实体类 `User` 包含所有字段（包括密码、角色等敏感信息），直接暴露不安全。DTO 可以：
- 只包含必要的字段
- 添加验证规则
- 隔离内部实体和外部接口

**创建用户注册请求 DTO：**

文件位置：`src/main/java/cn/edu/swu/bookstore/auth/dto/UserRegisterRequest.java`

```java
package cn.edu.swu.bookstore.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户注册请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterRequest {

    /**
     * 用户名
     * @NotBlank - 不能为 null 或空字符串
     * @Size - 长度限制
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在6-100个字符之间")
    private String password;

    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    /**
     * 邮箱
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;
}
```

**教学点：**

1. **Jakarta Validation 注解**
    - `@NotBlank`：验证字段不为空（字符串会去除空格后检查）
    - `@Size(min=3, max=50)`：验证字符串长度范围
    - `@Email`：验证邮箱格式

2. **Lombok 注解**
    - `@Data`：自动生成 getter/setter
    - `@Builder`：支持构建者模式
    - `@NoArgsConstructor`：生成无参构造器
    - `@AllArgsConstructor`：生成全参构造器

---

### Step 2: 创建统一响应类

文件位置：`src/main/java/cn/edu/swu/bookstore/common/ApiResponse.java`

```java
package cn.edu.swu.bookstore.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一API响应格式
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /**
     * 请求是否成功
     */
    private boolean success;

    /**
     * HTTP状态码
     */
    private int code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 成功响应（带消息和数据）
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .code(200)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * 失败响应（400 Bad Request）
     */
    public static <T> ApiResponse<T> badRequest(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .code(400)
                .message(message)
                .build();
    }

    /**
     * 未找到响应（404 Not Found）
     */
    public static <T> ApiResponse<T> notFound(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .code(404)
                .message(message)
                .build();
    }

    /**
     * 服务器错误响应（500 Internal Server Error）
     */
    public static <T> ApiResponse<T> serverError(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .code(500)
                .message(message)
                .build();
    }
}
```

**教学点：泛型设计**

```java
public class ApiResponse<T>  // T 是类型参数
```

使用泛型可以让响应类支持任意数据类型：

```java
ApiResponse<Map<String, Long>>    // 返回包含用户ID的Map
ApiResponse<List<User>>           // 返回用户列表
ApiResponse<String>               // 返回字符串
```

---

### Step 3: 实现 Service 层

Service 层负责业务逻辑处理。我们先定义接口，再实现。

#### 3.1 定义 Service 接口

文件位置：`src/main/java/cn/edu/swu/bookstore/auth/service/AuthService.java`

```java
package cn.edu.swu.bookstore.auth.service;

import cn.edu.swu.bookstore.auth.dto.UserRegisterRequest;

public interface AuthService {
    /**
     * 用户注册
     * @param registerRequest 注册请求
     * @return 注册成功的用户ID
     */
    Long register(UserRegisterRequest registerRequest);
}
```

#### 3.2 实现 Service

文件位置：`src/main/java/cn/edu/swu/bookstore/auth/service/AuthServiceImpl.java`

```java
package cn.edu.swu.bookstore.auth.service;

import cn.edu.swu.bookstore.mapper.RoleMapper;
import cn.edu.swu.bookstore.mapper.UserRoleMapper;
import cn.edu.swu.bookstore.mapper.UserMapper;
import cn.edu.swu.bookstore.auth.dto.UserRegisterRequest;
import cn.edu.swu.bookstore.model.Role;
import cn.edu.swu.bookstore.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    // 使用 @RequiredArgsConstructor 注入依赖（推荐方式）
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Long register(UserRegisterRequest registerRequest) {
        log.info("User registration attempt: {}", registerRequest.getUsername());

        // 1. 验证密码和确认密码是否匹配
        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("密码和确认密码不匹配");
        }

        // 2. 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(registerRequest.getUsername());
        if (existingUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 3. 检查邮箱是否已存在
        existingUser = userMapper.selectByEmail(registerRequest.getEmail());
        if (existingUser != null) {
            throw new IllegalArgumentException("邮箱已被使用");
        }

        // 4. 创建新用户
        User user = User.builder()
                .username(registerRequest.getUsername())
                // 使用BCrypt加密密码（重要：永远不要明文存储密码！）
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .email(registerRequest.getEmail())
                .enabled(true)
                .roles(new HashSet<>())
                .build();

        // 5. 保存用户到数据库
        userMapper.insert(user);
        log.info("User created with ID: {}", user.getId());

        // 6. 为新用户分配默认角色（ROLE_USER）
        Role defaultRole = roleMapper.selectByName("ROLE_USER");
        if (defaultRole == null) {
            throw new IllegalStateException("默认角色 ROLE_USER 不存在");
        }

        // 7. 保存用户-角色关联
        userRoleMapper.insert(user.getId(), defaultRole.getId());
        log.info("Default role ROLE_USER assigned to user: {}", user.getUsername());

        return user.getId();
    }
}
```

**教学点：**

1. **依赖注入**
   ```java
   @RequiredArgsConstructor  // Lombok注解，自动生成构造器
   private final UserMapper userMapper;  // Spring自动注入
   ```

2. **业务验证流程**
   ```
   密码匹配验证 → 用户名唯一性 → 邮箱唯一性 → 创建用户 → 分配角色
   ```

3. **异常处理**
    - `IllegalArgumentException`：参数验证失败（400 Bad Request）
    - `IllegalStateException`：系统状态错误（500 Internal Server Error）

4. **密码加密**
    - 使用 `BCryptPasswordEncoder` 加密密码
    - 永远不要明文存储密码！

---

### Step 4: 创建全局异常处理器

当 Service 层抛出异常时，需要统一捕获并转换为友好的 API 响应。

文件位置：`src/main/java/cn/edu/swu/bookstore/conf/GlobalExceptionHandler.java`

```java
package cn.edu.swu.bookstore.conf;

import cn.edu.swu.bookstore.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 统一处理应用中的各种异常
 */
@Slf4j
@RestControllerAdvice  // 组合了 @ControllerAdvice + @ResponseBody
public class GlobalExceptionHandler {

    /**
     * 处理非法参数异常
     * 当业务逻辑验证失败时抛出 IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex) {
        log.error("Illegal argument: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)  // 返回 400 状态码
                .body(ApiResponse.badRequest(ex.getMessage()));
    }

    /**
     * 处理非法状态异常
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalStateException(
            IllegalStateException ex) {
        log.error("Illegal state: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)  // 返回 500 状态码
                .body(ApiResponse.serverError(ex.getMessage()));
    }

    /**
     * 处理所有其他未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception ex) {
        log.error("Unexpected error: ", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.serverError("服务器内部错误"));
    }
}
```

**教学点：**

1. **@RestControllerAdvice**
    - 组合了 `@ControllerAdvice` 和 `@ResponseBody`
    - 全局拦截 Controller 抛出的异常

2. **@ExceptionHandler**
    - 指定处理的异常类型
    - 可以定义多个方法处理不同的异常

3. **异常处理流程**
   ```
   Controller → Service抛出异常 → GlobalExceptionHandler捕获 → 返回统一格式的错误响应
   ```

---

### Step 5: 实现 Controller 层

现在，我们来创建 RESTful API 端点。

文件位置：`src/main/java/cn/edu/swu/bookstore/auth/controller/AuthController.java`

```java
package cn.edu.swu.bookstore.auth.controller;

import cn.edu.swu.bookstore.auth.dto.UserRegisterRequest;
import cn.edu.swu.bookstore.auth.service.AuthService;
import cn.edu.swu.bookstore.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 认证控制器
 * 处理用户注册、登录等认证相关请求
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户注册
     * POST /api/auth/register
     *
     * @param registerRequest 注册请求（自动验证）
     * @return 包含用户ID的响应
     */
    @PostMapping("/register")
    public ApiResponse<Map<String, Long>> register(
            @Valid @RequestBody UserRegisterRequest registerRequest) {

        log.info("User registration request: {}", registerRequest.getUsername());

        // 调用 Service 层处理业务逻辑
        Long userId = authService.register(registerRequest);

        // 返回成功响应
        return ApiResponse.success("注册成功", Map.of("userId", userId));
    }
}
```

**教学点：Spring Web 注解详解**

| 注解 | 说明 | 示例 |
|------|------|------|
| `@RestController` | 组合了 `@Controller` + `@ResponseBody`，表示这是一个 REST 控制器 | |
| `@RequestMapping("/api/auth")` | 定义基础路径，所有方法都会加上此前缀 | 类级别 |
| `@PostMapping("/register")` | 映射 HTTP POST 请求到该方法 | 方法级别 |
| `@RequestBody` | 将 HTTP 请求体中的 JSON 数据反序列化为 Java 对象 | 参数 |
| `@Valid` | 触发 Jakarta Validation 验证 | 参数 |

---

### Step 6: 配置安全访问权限

最后，需要在 Spring Security 配置中允许注册端点公开访问。

文件位置：`src/main/java/cn/edu/swu/bookstore/conf/SecurityConfig.java`

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
            // 禁用 CSRF（API项目通常不需要CSRF保护）
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    // 公开端点：无需认证即可访问
                    .requestMatchers(
                            "/api/auth/**",        // ← 添加这行，允许认证相关接口
                            "/h2-console/**",
                            "/error"
                    ).permitAll()
                    // 其他请求需要认证
                    .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );

    return http.build();
}
```

---

## 4. 测试 API

### 4.1 启动应用

```bash
./gradlew bootRun
```

等待应用启动，看到类似输出：
```
Started Application in 2.345 seconds
```

### 4.2 使用 curl 测试

**成功注册示例：**

```bash
curl -X 'POST' \
  'http://localhost:8080/api/auth/register' \
  -H 'accept: */*' \
  -H 'Content-Type: application/json' \
  -d '{
  "username": "wusheng",
  "password": "123456",
  "confirmPassword": "123456",
  "email": "wusheng@swu.edu.cn"
}'
```

**期望响应：**

```json
{
  "success": true,
  "code": 200,
  "message": "注册成功",
  "data": {
    "userId": 5
  }
}
```

**用户名已存在：**

```bash
curl -X 'POST' \
  'http://localhost:8080/api/auth/register' \
  -H 'Content-Type: application/json' \
  -d '{
  "username": "admin",
  "password": "123456",
  "confirmPassword": "123456",
  "email": "admin@test.com"
}'
```

**期望响应：**

```json
{
  "success": false,
  "code": 400,
  "message": "用户名已存在",
  "data": null
}
```

**密码不匹配：**

```bash
curl -X 'POST' \
  'http://localhost:8080/api/auth/register' \
  -H 'Content-Type: application/json' \
  -d '{
  "username": "testuser",
  "password": "123456",
  "confirmPassword": "654321",
  "email": "test@test.com"
}'
```

**期望响应：**

```json
{
  "success": false,
  "code": 400,
  "message": "密码和确认密码不匹配",
  "data": null
}
```

### 4.3 使用 H2 控制台验证

1. 访问：http://localhost:8080/h2_console
2. 连接信息：
    - JDBC URL: `jdbc:h2:mem:bookstore`
    - 用户名: `root`
    - 密码: `123456`
3. 执行 SQL 查询：

```sql
-- 查询新注册的用户
SELECT * FROM users WHERE username = 'wusheng';

-- 查询用户的角色
SELECT r.name FROM roles r
JOIN user_role ur ON r.id = ur.role_id
JOIN users u ON ur.user_id = u.id
WHERE u.username = 'wusheng';
```

---

## 5. 常见问题

### Q1: 为什么要使用 DTO 而不是直接使用实体类？

**A:** 原因如下：

| 方面 | DTO | 实体类 |
|------|-----|--------|
| 安全性 | 只暴露必要字段 | 包含所有字段（如密码） |
| 灵活性 | 可以不同于数据库结构 | 必须匹配数据库表 |
| 验证 | 可以添加特定的验证规则 | 验证规则可能与数据库约束冲突 |

### Q2: @Valid 和 @Validated 有什么区别？

**A:**

- `@Valid`：标准 Jakarta Bean Validation 注解
- `@Validated`：Spring 提供的注解，支持分组验证

```java
// @Valid - 验证请求体
@PostMapping("/register")
public ApiResponse<?> register(@Valid @RequestBody UserRegisterRequest request) { }

// @Validated - 验证路径变量或请求参数
@GetMapping("/users/{id}")
public ApiResponse<?> getUser(@PathVariable @Validated @Min(1) Long id) { }
```

### Q3: 为什么要使用 Builder 模式？

**A:** Builder 模式的优势：

```java
// 传统方式（参数顺序容易出错）
User user = new User("wusheng", "encoded_password", "email@test.com", true, new HashSet<>(), LocalDateTime.now(), LocalDateTime.now());

// Builder 方式（清晰、可读、可选参数）
User user = User.builder()
        .username("wusheng")
        .password("encoded_password")
        .email("email@test.com")
        .enabled(true)
        .roles(new HashSet<>())
        .build();
```

### Q4: 如何实现其他 CRUD 操作？

参考以下模式：

```java
// 查询用户列表
@GetMapping("/users")
public ApiResponse<List<User>> listUsers() {
    List<User> users = userService.list();
    return ApiResponse.success(users);
}

// 根据ID查询用户
@GetMapping("/users/{id}")
public ApiResponse<User> getUser(@PathVariable Long id) {
    User user = userService.getById(id);
    return ApiResponse.success(user);
}

// 更新用户
@PutMapping("/users/{id}")
public ApiResponse<User> updateUser(
        @PathVariable Long id,
        @Valid @RequestBody UserUpdateRequest request) {
    User user = userService.update(id, request);
    return ApiResponse.success("更新成功", user);
}

// 删除用户
@DeleteMapping("/users/{id}")
public ApiResponse<Void> deleteUser(@PathVariable Long id) {
    userService.delete(id);
    return ApiResponse.success("删除成功");
}
```

### Q5: 如何处理文件上传？

```java
@PostMapping("/upload")
public ApiResponse<String> uploadFile(@RequestParam("file") MultipartFile file) {
    if (file.isEmpty()) {
        return ApiResponse.badRequest("文件不能为空");
    }

    // 保存文件
    String fileName = fileStorageService.store(file);

    return ApiResponse.success("上传成功", fileName);
}
```

---

## 总结

实现 RESTful API 的关键步骤：

1. ✅ **创建 DTO** - 定义请求/响应数据结构
2. ✅ **实现 Service** - 编写业务逻辑
3. ✅ **创建 Controller** - 暴露 API 端点
4. ✅ **异常处理** - 统一的错误响应格式
5. ✅ **安全配置** - 配置访问权限
6. ✅ **测试** - 验证功能正确性

**设计原则：**

- **单一职责**：每层只负责自己的职责
- **依赖倒置**：Controller 依赖 Service 接口，不是具体实现
- **开闭原则**：对扩展开放，对修改关闭
- **统一响应**：所有 API 返回相同的响应格式

**下一步练习：**

1. 实现用户登录功能
2. 实现图书管理 CRUD API
3. 添加分页和排序功能
4. 实现 JWT 认证

---

> 本教程由 Spring Boot Bookstore 项目提供
> 项目地址：[GitHub 链接]
> 作者：西南大学计算机学院教学团队
