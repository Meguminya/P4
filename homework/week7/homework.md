# 第7周作业：JWT 安全机制实现

> **截止日期**：下次上课前
> **提交方式**：提交到项目仓库下的 backend 目录中
> **评分标准**：认证实现(50%) + 权限控制(30%) + 单元测试(20%)

---

## 📋 作业概述

在第6周课程中，我们实现了一个完整的RBAC系统的RESTful API接口，但所有接口都是公开访问的。本周作业要求你**为自己的项目增加基于JWT的身份认证机制和API接口访问权限认证机制**。

### 🎯 学习目标

1. 理解JWT（JSON Web Token）的基本原理和应用场景
2. 掌握Spring Security的配置和使用
3. 实现用户登录认证机制
4. 实现基于JWT的无状态认证
5. 掌握基于角色的访问控制（RBAC）
6. 学会保护API接口，防止未授权访问

### 📚 前置知识

- 第6周：已完成用户管理、角色管理、权限管理的API接口
- 第7周课程：已学习JWT认证机制的实现原理
- 参考教程：`07-JWT安全机制实现.md`

---

## 🔧 实现要求

### 1. 用户认证模块

#### 1.1 实现 POST `/api/auth/login` - 用户登录

**接口说明**：验证用户凭据，返回JWT token

**请求示例**：
```bash
curl -X POST 'http://localhost:8080/api/auth/login' \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**成功响应**（200 OK）：
```json
{
  "success": true,
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImF1dGhvcml0aWVzIjpbIlJPTEVfQURNSU4iLCJ1c2VyOnJlYWQiXSwiaWF0IjoxNzQ0NTI3NjAwLCJleHAiOjE3NDQ2MTQwMH0.xyz...",
    "type": "Bearer",
    "username": "admin"
  }
}
```

**失败响应**（401 Unauthorized）：
```json
{
  "success": false,
  "code": 401,
  "message": "用户名或密码错误",
  "data": null
}
```

**实现提示**：
- 创建 `UserLoginRequest` DTO，包含 `username` 和 `password` 字段
- 创建 `LoginResponse` DTO，包含 `token`、`type`、`username` 字段
- 使用 `AuthenticationManager` 进行认证
- 认证成功后，使用 `JwtTokenProvider` 生成JWT token
- token的payload中应包含用户名和权限列表
- token默认有效期设置为24小时

---

#### 1.2 实现 JwtTokenProvider - JWT生成和验证

**类功能**：负责JWT token的生成、解析和验证

**核心方法**：

```java
public class JwtTokenProvider {
    // 生成JWT token
    public String generateToken(Authentication authentication);

    // 验证token是否有效
    public boolean validateToken(String token);

    // 从token中获取认证信息
    public Authentication getAuthentication(String token);

    // 从token中获取用户名
    public String getUsernameFromToken(String token);
}
```

**实现要求**：
- 使用 `io.jsonwebtoken:jjwt-api` 和 `io.jsonwebtoken:jjwt-impl` 库
- JWT签名算法使用 `HS256`（HMAC-SHA256）
- 从配置文件读取密钥（至少256位）
- token的 `sub`（subject）字段存储用户名
- token的自定义声明 `authorities` 存储权限列表
- 验证token时检查：签名是否正确、token是否过期
- token解析失败时抛出适当的异常

**配置示例**（`application.yaml`）：
```yaml
jwt:
  secret: mySecretKeyForJWTTokenGenerationMustBeAtLeast256BitsLongForSecurity
  expiration: 86400000  # 24小时（毫秒）
  header: Authorization
  prefix: Bearer
```

---

#### 1.3 实现 JwtAuthenticationFilter - JWT认证过滤器

**类功能**：拦截请求，从请求头提取JWT并验证

**实现要求**：
- 继承 `OncePerRequestFilter`
- 从 `Authorization` 请求头提取JWT token
- 验证token有效性
- 从token解析用户认证信息
- 将认证信息设置到 `SecurityContextHolder`
- 验证失败时记录日志，但不阻塞请求（由Spring Security处理）

**代码框架**：
```java
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        // 1. 从请求头提取JWT
        String jwt = extractJwtFromRequest(request);

        // 2. 验证JWT并设置认证信息
        if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
            Authentication authentication = jwtTokenProvider.getAuthentication(jwt);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 3. 继续过滤器链
        filterChain.doFilter(request, response);
    }
}
```

---

#### 1.4 实现 CustomUserDetailsService - 用户详情服务

**类功能**：从数据库加载用户详情和权限信息

**实现要求**：
- 实现 `UserDetailsService` 接口
- 实现 `loadUserByUsername(String username)` 方法
- 从数据库查询用户（包含角色信息）
- 查询用户的所有权限（包括用户直接权限和角色权限）
- 返回 `UserDetails` 对象（建议创建 `CustomUserDetails` 扩展）
- 用户不存在时抛出 `UsernameNotFoundException`

**代码框架**：
```java
@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        // 1. 从数据库查询用户（包含角色）
        User user = userMapper.selectByUsernameWithRoles(username);

        // 2. 检查用户是否存在
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        // 3. 加载用户的所有权限
        Set<Permission> permissions = new HashSet<>();
        permissions.addAll(permissionMapper.selectByUser(user.getId()));

        // 4. 为角色设置权限
        for (Role role : user.getRoles()) {
            List<Permission> rolePermissions = permissionMapper.selectByRole(role.getId());
            role.getPermissions().addAll(rolePermissions);
        }

        // 5. 构建UserDetails对象
        return CustomUserDetails.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .email(user.getEmail())
                .enabled(user.isEnabled())
                .roles(user.getRoles())
                .permissions(permissions)
                .build();
    }
}
```

---

### 2. Spring Security 配置

#### 2.1 实现 SecurityConfig - 安全配置

**配置要求**：

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF（使用JWT不需要CSRF保护）
            .csrf(AbstractHttpConfigurer::disable)

            // 配置会话管理为无状态
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 配置异常处理
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(jwtAccessDeniedHandler)
            )

            // 配置授权规则
            .authorizeHttpRequests(auth -> auth
                // 公开端点：注册和登录
                .requestMatchers("/api/auth/**").permitAll()

                // Swagger UI公开访问
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // 管理员专用端点
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // 其他所有请求需要认证
                .anyRequest().authenticated()
            )

            // 添加JWT认证过滤器
            .addFilterBefore(jwtAuthenticationFilter,
                           UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

**关键点**：
- 禁用CSRF：使用JWT不需要CSRF保护
- 无状态会话：不使用HttpSession，完全依赖JWT
- 公开端点：`/api/auth/**`（注册、登录）
- 受保护端点：所有其他API需要认证
- 添加过滤器：在 `UsernamePasswordAuthenticationFilter` 之前添加JWT过滤器

---

#### 2.2 实现异常处理器

**JwtAuthenticationEntryPoint** - 认证失败处理（401）：
```java
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request,
                        HttpServletResponse response,
                        AuthenticationException authException)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        String jsonResponse = String.format(
            "{\"success\":false,\"code\":401,\"message\":\"未授权，请先登录\",\"data\":null}"
        );

        response.getWriter().write(jsonResponse);
    }
}
```

**JwtAccessDeniedHandler** - 权限不足处理（403）：
```java
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request,
                      HttpServletResponse response,
                      AccessDeniedException accessDeniedException)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");

        String jsonResponse = String.format(
            "{\"success\":false,\"code\":403,\"message\":\"权限不足，无法访问\",\"data\":null}"
        );

        response.getWriter().write(jsonResponse);
    }
}
```

---

### 3. 密码加密

#### 3.1 配置 PasswordEncoder

在 `SecurityConfig` 中定义Bean：

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

**要求**：
- 使用 `BCryptPasswordEncoder` 进行密码加密
- 用户注册时，使用此加密器对密码加密后再存储到数据库
- 密码验证由 `DaoAuthenticationProvider` 自动处理

**初始化数据脚本**（`data.sql`）：
```sql
-- 插入管理员用户（密码使用BCrypt加密后的值）
INSERT INTO user (username, password, email, enabled, created_at)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'admin@swu.edu.cn', true, NOW());

-- 插入普通用户
INSERT INTO user (username, password, email, enabled, created_at)
VALUES ('user', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'user@swu.edu.cn', true, NOW());
```

**生成BCrypt密码的工具**：
```java
@Test
void generateBCrypt() {
    PasswordEncoder encoder = new BCryptPasswordEncoder();
    String rawPassword = "admin123";
    String encodedPassword = encoder.encode(rawPassword);
    System.out.println(encodedPassword);
    // 将输出的值复制到data.sql中
}
```

---

### 4. API接口权限控制

#### 4.1 基础认证要求

**第6周的所有接口都需要认证**（除了注册接口）：

```
/api/auth/register    # 公开访问（无需认证）
/api/auth/login       # 公开访问（无需认证）

/api/users/*          # 需要认证
/api/roles/*          # 需要认证
/api/permissions/*    # 需要认证
```

**测试方法**：
```bash
# 1. 先登录获取token
TOKEN=$(curl -s -X POST 'http://localhost:8080/api/auth/login' \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.data.token')

# 2. 使用token访问受保护接口
curl -X GET 'http://localhost:8080/api/users' \
  -H "Authorization: Bearer $TOKEN"
```

---

#### 4.2 基于角色的权限控制（额外加分项）

**管理员专用接口**（需要 `ROLE_ADMIN` 角色）：

```java
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    // 只有管理员可以删除用户
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        // ...
    }

    // 只有管理员可以创建角色
    @PostMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<RoleResponse> createRole(@RequestBody RoleRequest request) {
        // ...
    }
}
```

**细粒度权限控制**（额外加分项）：

```java
// 需要user:write权限
@PreAuthorize("hasAuthority('user:write')")
@PostMapping("/users")
public ApiResponse<UserResponse> createUser(@RequestBody UserRequest request) {
    // ...
}

// 需要user:read权限
@PreAuthorize("hasAuthority('user:read')")
@GetMapping("/users/{id}")
public ApiResponse<UserResponse> getUserById(@PathVariable Long id) {
    // ...
}
```

---

### 5. 实现检查清单

#### 必做项（基础认证）

- [ ] **登录接口**
    - [ ] 创建 `UserLoginRequest` DTO
    - [ ] 创建 `LoginResponse` DTO
    - [ ] 实现 `AuthController.login()` 方法
    - [ ] 使用 `AuthenticationManager` 进行认证
    - [ ] 生成并返回JWT token

- [ ] **JWT工具类**
    - [ ] 添加 `jjwt-api` 和 `jjwt-impl` 依赖
    - [ ] 配置JWT密钥和过期时间
    - [ ] 实现 `JwtTokenProvider.generateToken()`
    - [ ] 实现 `JwtTokenProvider.validateToken()`
    - [ ] 实现 `JwtTokenProvider.getAuthentication()`

- [ ] **JWT过滤器**
    - [ ] 创建 `JwtAuthenticationFilter`
    - [ ] 从请求头提取JWT
    - [ ] 验证JWT并设置认证信息到SecurityContext

- [ ] **用户详情服务**
    - [ ] 实现 `CustomUserDetailsService`
    - [ ] 从数据库加载用户和权限
    - [ ] 实现 `CustomUserDetails` 类

- [ ] **安全配置**
    - [ ] 创建 `SecurityConfig`
    - [ ] 配置密码编码器
    - [ ] 配置无状态会话
    - [ ] 配置公开端点和受保护端点
    - [ ] 添加JWT过滤器到过滤器链
    - [ ] 实现认证失败处理器（401）
    - [ ] 实现权限不足处理器（403）

- [ ] **密码加密**
    - [ ] 配置 `BCryptPasswordEncoder`
    - [ ] 更新数据库初始化脚本，使用加密后的密码
    - [ ] 注册接口对密码进行加密

- [ ] **接口保护**
    - [ ] 移除第6周临时添加的 `permitAll()` 配置
    - [ ] 测试未登录访问受保护接口返回401
    - [ ] 测试使用token访问受保护接口成功

#### 加分项（权限控制）

- [ ] **基于角色的控制**
    - [ ] 配置 `/api/admin/**` 需要管理员角色
    - [ ] 使用 `@PreAuthorize("hasRole('ADMIN')")` 保护方法
    - [ ] 测试普通用户访问管理员接口返回403

- [ ] **细粒度权限控制**
    - [ ] 为接口添加 `@PreAuthorize` 注解
    - [ ] 测试不同权限的用户访问不同接口
    - [ ] 实现动态权限分配

---

## ✅ 单元测试要求

### 测试文件结构

```
src/test/java/cn/edu/swu/yourproject/
├── security/
│   ├── JwtTokenProviderTest.java         # 测试JWT生成和验证
│   ├── JwtAuthenticationFilterTest.java  # 测试JWT过滤器
│   └── CustomUserDetailsServiceTest.java # 测试用户详情加载
├── auth/
│   └── AuthControllerTest.java           # 测试登录接口
└── controller/
    ├── UserControllerAuthTest.java       # 测试用户接口的认证
    └── RoleControllerAuthTest.java       # 测试角色接口的认证
```

### 测试覆盖要求

#### 1. JWT工具类测试

```java
@Test
void testGenerateToken() {
    // Given
    Authentication authentication = createMockAuthentication();

    // When
    String token = jwtTokenProvider.generateToken(authentication);

    // Then
    assertNotNull(token);
    assertTrue(token.split("\\.").length == 3); // JWT有3部分
}

@Test
void testValidateToken_ValidToken_Success() {
    // Given
    String token = generateValidToken();

    // When
    boolean isValid = jwtTokenProvider.validateToken(token);

    // Then
    assertTrue(isValid);
}

@Test
void testValidateToken_ExpiredToken_Failure() {
    // Given
    String token = generateExpiredToken();

    // When
    boolean isValid = jwtTokenProvider.validateToken(token);

    // Then
    assertFalse(isValid);
}

@Test
void testGetAuthentication_FromToken() {
    // Given
    String token = generateValidToken();

    // When
    Authentication auth = jwtTokenProvider.getAuthentication(token);

    // Then
    assertNotNull(auth);
    assertEquals("admin", auth.getName());
    assertTrue(auth.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
}
```

#### 2. 登录接口测试

```java
@Test
void testLogin_Success() {
    // Given
    UserLoginRequest request = new UserLoginRequest("admin", "admin123");

    // When
    ResponseEntity<ApiResponse<LoginResponse>> response =
        authController.login(request);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertTrue(response.getBody().isSuccess());
    assertNotNull(response.getBody().getData().getToken());
}

@Test
void testLogin_InvalidPassword_Failure() {
    // Given
    UserLoginRequest request = new UserLoginRequest("admin", "wrongpassword");

    // When & Then
    assertThrows(BadCredentialsException.class, () -> {
        authService.login(request);
    });
}
```

#### 3. 认证保护测试

```java
@Test
void testGetUsers_WithoutToken_Returns401() {
    // When
    ResponseEntity<ApiResponse<PageResult<UserResponse>>> response =
        userController.getUsers(0, 10, null, null, null);

    // Then
    assertEquals(401, response.getStatusCode().value());
}

@Test
void testGetUsers_WithValidToken_Success() {
    // Given
    String token = loginAndGetToken();

    // When
    ResponseEntity<ApiResponse<PageResult<UserResponse>>> response =
        userController.getUsers(0, 10, null, null, null);

    // Then
    assertEquals(200, response.getStatusCode().value());
}
```

### 测试运行命令

```bash
# 运行所有测试
./gradlew test

# 运行特定测试类
./gradlew test --tests JwtTokenProviderTest

# 查看测试报告
open build/reports/tests/test/index.html
```

---

## 📝 提交要求

### 1. 代码规范检查

- [ ] 所有新增类都有必要的注释
- [ ] JWT密钥不在代码中硬编码（使用配置文件）
- [ ] 密码在数据库中使用BCrypt加密存储
- [ ] 所有认证失败都有统一的错误响应格式

### 2. Swagger文档要求

登录接口需要添加Swagger注解：

```java
@PostMapping("/login")
@Operation(summary = "用户登录", description = "验证用户凭据并返回JWT token")
@ApiResponse(responseCode = "200", description = "登录成功")
@ApiResponse(responseCode = "401", description = "用户名或密码错误")
public ApiResponse<LoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
    // ...
}
```

受保护接口需要添加认证注解：

```java
@GetMapping
@Operation(summary = "获取用户列表", description = "需要JWT认证", security = @SecurityRequirement(name = "bearerAuth"))
@ApiResponse(responseCode = "200", description = "查询成功")
@ApiResponse(responseCode = "401", description = "未授权")
public ApiResponse<PageResult<UserResponse>> getUsers(...) {
    // ...
}
```

---

## 🎯 评分标准

| 评分项 | 分值 | 评分标准 |
|--------|------|----------|
| **认证实现** | 50分 | |
| └─ 登录接口 | 15分 | 正确实现用户登录，返回JWT token |
| └─ JWT工具类 | 15分 | Token生成、验证、解析功能完整 |
| └─ 过滤器配置 | 10分 | JWT过滤器正确配置和集成 |
| └─ 安全配置 | 10分 | SecurityConfig配置正确，公开/受保护端点区分清晰 |
| **权限控制** | 30分 | |
| └─ 基础认证 | 20分 | 所有接口（除注册/登录）需要认证才能访问 |
| └─ 密码加密 | 10分 | 使用BCrypt加密，注册和登录都正确处理密码 |
| **单元测试** | 20分 | |
| └─ 测试覆盖 | 10分 | JWT生成、验证、登录接口有对应测试 |
| └─ 测试质量 | 10分 | 测试包含成功和失败场景 |
| **额外加分** | +20分 | |
| └─ 基于角色控制 | +10分 | 实现管理员角色控制，添加@PreAuthorize注解 |
| └─ 细粒度权限 | +10分 | 实现基于权限的细粒度控制 |

---

## 💡 常见问题

### Q1: 如何生成BCrypt加密的密码？

**A**: 使用以下测试代码生成：

```java
@Test
void generatePassword() {
    PasswordEncoder encoder = new BCryptPasswordEncoder();
    String rawPassword = "admin123";
    String encodedPassword = encoder.encode(rawPassword);
    System.out.println(encodedPassword);
    // 输出：$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
    // 将此值复制到data.sql中
}
```

### Q2: JWT的密钥应该如何设置？

**A**:
- 生产环境：使用环境变量或配置中心管理
- 开发环境：可以在 `application.yaml` 中配置
- 密钥长度：至少256位（32个字符）
- 不要在代码中硬编码密钥

### Q3: 如何测试受保护的接口？

**A**: 使用curl或Postman：

```bash
# 1. 先登录获取token
TOKEN=$(curl -s -X POST 'http://localhost:8080/api/auth/login' \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' \
  | jq -r '.data.token')

# 2. 使用token访问接口
curl -X GET 'http://localhost:8080/api/users' \
  -H "Authorization: Bearer $TOKEN"
```

### Q4: JWT过期后如何处理？

**A**:
1. 客户端收到401响应
2. 提示用户重新登录
3. （进阶）实现refresh token机制

### Q5: 如何获取当前登录用户信息？

**A**: 在Controller中：

```java
@GetMapping("/me")
public ApiResponse<UserResponse> getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();
    // 从数据库查询用户信息
    User user = userService.getByUsername(username);
    return ApiResponse.success("查询成功", userResponse);
}
```

### Q6: 为什么我的JWT过滤器没有生效？

**A**: 检查以下几点：
1. `SecurityConfig` 中是否正确添加了过滤器
2. 过滤器的顺序是否正确（在 `UsernamePasswordAuthenticationFilter` 之前）
3. 请求头是否正确：`Authorization: Bearer <token>`
4. JWT配置的前缀是否是 "Bearer"

### Q7: 如何调试认证问题？

**A**:
1. 在 `JwtAuthenticationFilter` 中添加日志
2. 检查 `SecurityContextHolder.getContext().getAuthentication()` 是否为null
3. 使用Spring Security的debug模式：`@EnableWebSecurity(debug = true)`
4. 检查JWT token的内容：使用 jwt.io 或 jwt debugger

### Q8: 第6周的临时 `permitAll()` 配置需要移除吗？

**A**: 是的！第6周作业中，为了方便测试，可能将所有接口都设置为 `permitAll()`。第7周作业要求：
- 保留 `/api/auth/**` 的 `permitAll()`（注册和登录需要公开）
- 移除 `/api/users/**`、`/api/roles/**`、`/api/permissions/**` 的 `permitAll()`
- 这些接口应该改为 `authenticated()` 或使用 `anyRequest().authenticated()`

---

## 📚 参考资料

- [Spring Security官方文档](https://docs.spring.io/spring-security/reference/index.html)
- [JSON Web Token 入门教程 - 阮一峰](https://www.ruanyifeng.com/blog/2018/07/json_web_token-tutorial.html)
- [JJWT库文档](https://github.com/jwtk/jjwt)
- 第7周教程：`07-JWT安全机制实现.md`
- 示例代码：`week_07/demo/` 目录

---

## 🚀 开始之前

1. **确保环境正确**：JDK 21，Gradle 8.x
2. **完成第6周作业**：确保用户管理、角色管理、权限管理接口已实现
3. **添加依赖**：
   ```gradle
   implementation 'org.springframework.boot:spring-boot-starter-security'
   implementation 'io.jsonwebtoken:jjwt-api:0.12.3'
   runtimeOnly 'io.jsonwebtoken:jjwt-impl:0.12.3'
   runtimeOnly 'io.jsonwebtoken:jjwt-jackson:0.12.3'
   ```
4. **阅读教程**：仔细阅读 `07-JWT安全机制实现.md`
5. **理解JWT**：了解JWT的结构、原理和使用场景

---

## 🎓 进阶挑战（可选）

### 1. 实现Refresh Token机制

当access token过期时，使用refresh token获取新的access token，无需重新登录。

**接口**：
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### 2. 实现登出功能

虽然JWT是无状态的，但可以通过以下方式实现"登出"：
- 客户端删除token
- 服务端维护token黑名单（使用Redis）

### 3. 实现权限的动态分配

允许管理员为用户和角色动态分配权限，无需重启应用。

---

**祝你好运！如有问题，请参考示例代码或咨询助教。**
