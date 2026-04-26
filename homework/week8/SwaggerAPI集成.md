# 第8章：Swagger API文档集成

## 📚 学习目标

完成本章学习后，你将能够：
- ✅ 理解OpenAPI规范和Swagger的作用
- ✅ 集成SpringDoc到Spring Boot项目
- ✅ 配置JWT认证的Swagger UI
- ✅ 编写API文档注解
- ✅ 使用Swagger UI测试API

## 🎯 8.1 OpenAPI和Swagger简介

### 8.1.1 什么是OpenAPI？

**OpenAPI规范（原Swagger规范）**是一种用于描述REST API的格式规范。它允许我们：
- 定义API的结构和端点(endpoint)
- 文档化请求和响应格式
- 提供可交互的API文档
- 生成客户端SDK

### 8.1.2 SpringDoc vs Swagger

| 工具 | 说明 |
|------|------|
| **Swagger** | 最初的API文档工具集 |
| **OpenAPI** | API规范的官方名称 |
| **SpringDoc** | Spring Boot的OpenAPI 3.0实现 |

**为什么选择SpringDoc？**
- ✅ 专门为Spring Boot设计
- ✅ 支持OpenAPI 3.0
- ✅ 自动集成Spring Security
- ✅ 无需代码生成，编译时集成

### 8.1.3 本项目的集成目标

```
┌─────────────────┐
│  Swagger UI     │  ← API文档界面
│  /swagger-ui    │
└────────┬────────┘
         │
         ↓
┌─────────────────┐
│  OpenAPI JSON   │  ← API规范（机器可读）
│  /v3/api-docs   │
└────────┬────────┘
         │
         ↓
┌─────────────────┐
│  SpringDoc      │  ← 自动生成文档
│  + Annotations  │
└─────────────────┘
```

## 💻 8.2 添加依赖

### 8.2.1 更新build.gradle

编辑 `build.gradle`，添加SpringDoc依赖：

```gradle
dependencies {
    // ... 其他依赖 ...

    // SpringDoc OpenAPI (Swagger)
    implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.0'
}
```

**版本说明**：
- Spring Boot 4.x 需要使用 SpringDoc 2.8.0+
- Spring Boot 3.x 使用 SpringDoc 2.x
- Spring Boot 2.x 使用 SpringDoc 1.x

### 8.2.2 下载依赖

```bash
./gradlew build --refresh-dependencies
```

## ⚙️ 8.3 配置SpringDoc

### 8.3.1 创建OpenAPI配置类

创建 `src/main/java/cn/edu/swu/rbac/config/SpringDocConfig.java`:

```java
package cn.edu.swu.rbac.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI配置
 *
 * 教学点：
 * 1. OpenAPI 3.0规范配置
 * 2. JWT Bearer认证配置
 * 3. API文档元数据设置
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        // 定义JWT认证方案
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // API基本信息
                .info(new Info()
                        .title("RBAC系统API文档")
                        .description("基于Spring Boot的角色访问控制系统")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("西南大学")
                                .email("admin@swu.edu.cn")
                                .url("https://www.swu.edu.cn"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                // 安全配置：JWT认证
                .addSecurityItem(new SecurityRequirement()
                        .addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("请输入JWT token，无需添加'Bearer'前缀")
                        )
                );
    }
}
```

**教学点详解**：

1. **@Configuration**: 标记为配置类
2. **@Bean**: 定义OpenAPI bean
3. **SecurityScheme**: 定义JWT Bearer认证
    - `type: HTTP`: HTTP认证方案
    - `scheme: bearer`: Bearer token
    - `bearerFormat: JWT`: token格式

### 8.3.2 配置application.yaml

编辑 `src/main/resources/application.yaml`:

```yaml
# SpringDoc OpenAPI (Swagger) 配置
springdoc:
  # 启用API文档
  api-docs:
    enabled: true
  # Swagger UI路径
  swagger-ui:
    path: /swagger-ui.html
    # 启用Swagger UI
    enabled: true
    # 默认展开的标签
    default-models-expand-depth: 2
    # 显示请求持续时间
    display-request-duration: true
    # 启用深度链接
    deep-linking: true
    # 启用"Try it out"功能
    try-it-out-enabled: true
    # 按方法排序
    operations-sorter: method
    # 按标签排序
    tags-sorter: alpha
```

## 🔐 8.4 配置Spring Security

### 8.4.1 允许Swagger公开访问

编辑 `src/main/java/cn/edu/swu/rbac/security/config/SecurityConfig.java`:

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                    // 公开端点：认证、H2控制台、Swagger
                    .requestMatchers(
                            "/api/auth/**",
                            "/h2-console/**",
                            "/error",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/swagger-resources/**",
                            "/webjars/**"
                    ).permitAll()
                    // 管理员端点
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    // 其他请求需要认证
                    .anyRequest().authenticated()
            )
            // ... 其他配置 ...

    return http.build();
}
```

**教学点**：
- `/swagger-ui/**`: Swagger UI资源
- `/v3/api-docs/**`: OpenAPI JSON文档
- `/webjars/**`: Swagger UI依赖的静态资源

## 📝 8.5 添加API文档注解

### 8.5.1 Controller级别注解

```java
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/**
 * 认证控制器
 */
@Tag(name = "认证接口", description = "用户注册、登录、认证相关操作")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    @Operation(
            summary = "用户登录",
            description = "使用用户名和密码登录系统，成功后返回JWT token"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功"),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误"),
            @ApiResponse(responseCode = "400", description = "请求参数验证失败")
    })
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        // 实现
    }
}
```

**注解说明**：

| 注解 | 说明 | 示例 |
|------|------|------|
| `@Tag` | 控制器分组 | `@Tag(name = "用户管理")` |
| `@Operation` | 接口说明 | `@Operation(summary = "创建用户")` |
| `@ApiResponse` | 响应说明 | `@ApiResponse(responseCode = "200")` |
| `@Parameter` | 参数说明 | `@Parameter(description = "用户ID")` |
| `@Schema` | 模型说明 | `@Schema(description = "用户名")` |

### 8.5.2 Model级别注解

```java
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户登录请求")
public class UserLoginRequest {

    @Schema(
        description = "用户名",
        example = "admin",
        required = true
    )
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(
        description = "密码",
        example = "password123",
        required = true,
        minLength = 6,
        maxLength = 100
    )
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100)
    private String password;
}
```

## 🧪 8.6 使用Swagger UI

### 8.6.1 访问Swagger UI

1. 启动应用：
```bash
./gradlew bootRun
```

2. 浏览器打开：
```
http://localhost:8080/swagger-ui.html
```

### 8.6.2 配置JWT认证

**步骤1：获取Token**

在Swagger UI中：
1. 展开 `POST /api/auth/login`
2. 点击 "Try it out"
3. 输入用户名和密码
4. 点击 "Execute"
5. 从响应中复制 `token` 值

**步骤2：配置认证**

1. 点击页面右上角的 🔓 **Authorize** 按钮
2. 在弹出的对话框中粘贴JWT token
3. 点击 **Authorize**
4. 关闭对话框

现在所有请求都会自动携带JWT token！

### 8.6.3 测试API

**示例：获取当前用户信息**

1. 展开 `GET /api/users/me`
2. 点击 "Try it out"
3. 点击 "Execute"
4. 查看响应：

```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 5,
    "username": "testuser",
    "email": "testuser@example.com",
    "enabled": true,
    "roles": ["ROLE_USER"],
    "permissions": ["user:read", "role:read", "permission:read"]
  }
}
```

## 📊 8.7 高级配置

### 8.7.1 API分组配置

创建不同的API分组：

```java
// 用户管理API
@Tag(name = "用户管理", description = "用户的增删改查操作")
public class UserController {
    // ...
}

// 角色管理API
@Tag(name = "角色管理", description = "角色的增删改查操作")
public class RoleController {
    // ...
}

// 权限管理API
@Tag(name = "权限管理", description = "权限的增删改查操作")
public class PermissionController {
    // ...
}
```

### 8.7.2 全局参数配置

```java
@Bean
public OpenAPI customOpenAPI() {
    return new OpenAPI()
            // ... 其他配置 ...
            .components(new Components()
                    // 添加全局参数
                    .addParameters("Authorization",
                        new Parameter()
                            .in(ParameterIn.HEADER)
                            .name("Authorization")
                            .description("JWT token")
                            .required(false)
                            .schema(new Schema().type("string"))
                    )
            );
}
```

### 8.7.3 响应示例配置

```java
@Operation(
    summary = "获取用户列表",
    responses = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "成功",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = "{\"success\":true,\"code\":200,\"message\":\"操作成功\"}"
                )
            )
        )
    }
)
@GetMapping
public ApiResponse<List<User>> getUsers() {
    // ...
}
```

## 🐛 8.8 常见问题

### Q1: Swagger UI显示404？

**A**: 检查SecurityConfig是否允许Swagger路径：
```java
.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
```

### Q2: OpenAPI文档为空？

**A**: 确保：
1. Controller上有 `@Tag` 注解
2. 方法上有 `@Operation` 注解
3. SpringDoc依赖正确

### Q3: JWT认证不工作？

**A**: 检查：
1. 是否已点击Authorize按钮
2. Token格式是否正确（不包含"Bearer "前缀）
3. Token是否已过期

### Q4: 如何在生产环境禁用Swagger？

**A**: 使用Profile配置：
```java
@Profile("!prod")  // 非生产环境才启用
@Configuration
public class SpringDocConfig {
    // ...
}
```

然后在生产环境配置：
```yaml
spring:
  profiles:
    active: prod
```

## ✅ 8.9 验证清单

完成本章后，你应该能够：
- [ ] 成功集成SpringDoc
- [ ] 访问Swagger UI
- [ ] 查看自动生成的API文档
- [ ] 配置JWT认证
- [ ] 使用Swagger UI测试API
- [ ] 添加API文档注解

## 📚 8.10 扩展阅读

- [SpringDoc官方文档](https://springdoc.org/)
- [OpenAPI 3.0规范](https://swagger.io/specification/)
- [Swagger注解指南](https://github.com/swagger-api/swagger-core/wiki/Swagger-2.X---Annotations)

## 🎯 8.11 小结

本章我们完成了：
1. ✅ 集成SpringDoc到项目
2. ✅ 配置OpenAPI文档
3. ✅ 配置JWT Bearer认证
4. ✅ 添加API文档注解
5. ✅ 使用Swagger UI测试API

**完整的RBAC系统现已实现！** 🎉

## 📖 下一章

所有核心章节已完成！你可以：
- 回顾之前的章节巩固知识
- 查看 `SWAGGER_GUIDE.md` 了解详细使用说明
- 开始扩展系统功能
- 准备部署到生产环境
