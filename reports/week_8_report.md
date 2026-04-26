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
| **报告周次** | 第 8 周                                        |
| **报告日期** | 2026 年 4 月 25 日                              |
| **团队名称** | 健行无忧团队                                       |
| **项目主题** | 健行无忧 - 科学运动服务平台                              |
| **报告人姓名** | 姬子鹏                                          |
| **报告人学号** | 222022320082002                              |
| **报告人角色** | 组长                                           |
| **本周 Git 提交次数** | 15 次                                          |
| **本周代码行数** | 约 1200 行（可使用 Git 统计：`git diff --stat HEAD~1`） |

---

## 一、本周工作总结

### 1.1 完成的功能/任务

| 任务编号  | 任务描述      | 完成度  | 负责人 | 备注                         |
|-------|-----------|------|-----|----------------------------|
| T-8-1 | SpringDoc 配置类创建 | 100% | 姬子鹏 | SpringDocConfig 配置 OpenAPI 3.0 |
| T-8-2 | JWT Bearer 认证配置 | 100% | 姬子鹏 | 在 Swagger UI 中配置 JWT 认证 |
| T-8-3 | SecurityConfig Swagger 路径配置 | 100% | 姬子鹏 | 放行 /swagger-ui/**, /v3/api-docs/**, /webjars/** |
| T-8-4 | Swagger UI 访问问题修复 | 100% | 姬子鹏 | 解决依赖冲突和路径配置问题 |
| T-8-5 | 单元测试补充 | 100% | 姬子鹏 | 完善 Mapper/Service/Controller 测试 |


**完成度说明**：
- `100%`：已完成并测试通过
- `80%`：基本完成，有细节待优化
- `50%`：完成一半，仍在开发中
- `20%`：刚起步，遇到问题较多

---

### 1.2 技术实现要点

#### 功能 1：[SpringDoc OpenAPI 配置]

**实现思路**：
- 使用 Knife4j (springdoc-openapi-starter) 作为 Swagger UI 实现
- 配置 OpenAPI 3.0 规范，包含 API 基本信息
- 配置 JWT Bearer 认证方案，支持在 Swagger UI 中输入 Token
- 添加全局安全要求，所有接口默认需要认证

**关键代码片段**：
```java
@Configuration
public class SpringDocConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("健无忧-系统 API文档")
                        .description("基于Spring Boot的角色访问控制系统")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Megumin")
                                .email("15225981707@163.com")
                                .url("http://116.62.139.106:8081/"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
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

**遇到的难点及解决**：
- 难点：SpringDoc 依赖版本冲突导致启动失败
- 解决方案：移除重复的 `springdoc-openapi-starter-webmvc-ui` 依赖，只保留 `knife4j-openapi3-spring-boot-starter`

---

#### 功能 2：[SecurityConfig Swagger 路径配置]

**实现思路**：
- 在 SecurityConfig 中放行 Swagger UI 相关路径
- 确保公开端点包括：swagger-ui、v3/api-docs、webjars
- 配置 /api/admin/** 路径需要 ADMIN 角色

**关键代码片段**：
```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(
                "/api/auth/**",           // 认证接口
                "/h2-console/**",         // H2数据库控制台
                "/swagger-ui/**",         // Swagger UI资源
                "/swagger-ui.html",       // Swagger UI页面
                "/v3/api-docs/**",        // OpenAPI文档
                "/webjars/**",            // Swagger依赖资源
                "/error"                  // 错误页面
            ).permitAll()
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        )
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(exception -> exception
            .authenticationEntryPoint(jwtAuthenticationEntryPoint)
            .accessDeniedHandler(jwtAccessDeniedHandler))
        .addFilterBefore(jwtAuthenticationFilter,
                          UsernamePasswordAuthenticationFilter.class);
    return http.build();
}
```

**遇到的难点及解决**：
- 难点：Swagger UI 静态资源（CSS、JS）从 /webjars 加载，被 Security 拦截
- 解决方案：添加 `/webjars/**` 到 permitAll 列表

---

#### 功能 3：[application.yml SpringDoc 配置]

**关键配置**：
```yaml
springdoc:
  api-docs:
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    default-models-expand-depth: 2
    display-request-duration: true
    deep-linking: true
    try-it-out-enabled: true
    operations-sorter: method
    tags-sorter: alpha
```

---

## 二、技术收获与学习心得

### 2.1 本周学到的技术知识点

1. **[OpenAPI 3.0 规范]**：
   - 学习场景：API 文档标准化
   - 掌握程度：☑️ 基本掌握
   - 学习心得：OpenAPI 是一种机器可读的 API 描述规范，使用 JSON/YAML 定义 API 的端点、参数、响应等。Swagger UI 可以根据 OpenAPI 规范自动生成交互式 API 文档。

2. **[SpringDoc / Knife4j]**：
   - 学习场景：Spring Boot API 文档集成
   - 掌握程度：☑️ 基本掌握
   - 学习心得：Knife4j 是 Swagger UI 的增强版，提供了更好的中文支持和界面体验。只需要添加依赖和简单配置，即可自动生成 API 文档。

3. **[JWT Bearer 认证配置]**：
   - 学习场景：在 Swagger UI 中测试 JWT 认证
   - 掌握程度：☑️ 基本掌握
   - 学习心得：通过配置 SecurityScheme 为 HTTP Bearer 认证，可以在 Swagger UI 页面顶部输入 JWT Token，之后所有请求都会自动携带该 Token，方便测试受保护的 API。

4. **[Spring Security 路径配置]**：
   - 学习场景：放行静态资源路径
   - 掌握程度：☑️ 基本掌握
   - 学习心得：Spring Security 默认拦截所有请求，需要明确放行公开访问的路径。Swagger UI 的静态资源从 /webjars 加载，必须将这个路径也加入白名单。

5. **[单元测试策略]**：
   - 学习场景：测试金字塔（单元测试、集成测试、E2E 测试）
   - 掌握程度：☑️ 了解
   - 学习心得：单元测试快速、隔离，适合测试单个类；集成测试验证组件协作；E2E 测试模拟真实用户场景。合理的测试策略能提高代码质量和开发效率。

---

### 2.2 代码质量改进

- [文档完善] 添加完整的 API 文档注释，使用 @Tag、@Operation 等注解
- [安全配置] 优化 Swagger 路径配置，确保文档端点可访问
- [测试覆盖] 补充 Mapper、Service、Controller 各层测试用例
- [异常处理] 统一异常响应格式，便于前端处理

---

## 三、遇到的问题与解决方案

### 3.1 技术问题记录

| 问题编号  | 问题描述         | 影响范围   | 解决状态 | 解决方案                         | 参考链接 |
|-------|--------------|--------|---|------------------------------|--|
| P-8-1 | SpringDoc 依赖版本冲突导致启动失败 | 整个项目启动 | ✅ 已解决 | 移除重复的 springdoc 依赖，只保留 knife4j |  |
| P-8-2 | Swagger UI 静态资源被 Security 拦截 | Swagger UI 访问 | ✅ 已解决 | 添加 /webjars/** 到 permitAll 列表 |  |
| P-8-3 | Swagger UI 显示 404 | Swagger UI 访问 | ✅ 已解决 | 使用正确路径 /swagger-ui/index.html |  |
| P-8-4 | SpringDocConfig 中 scheme 配置错误 | JWT 认证 | ✅ 已解决 | 将 "bear" 改为 "bearer" |  |
| P-8-5 | addList 参数使用字符串而非变量 | 安全配置 | ✅ 已解决 | 修正为 .addList(securitySchemeName) |  |

**解决状态说明**：
- ✅ 已解决：问题已完全解决
- ⏳ 进行中：正在解决，尚未完成
- ❌ 未解决：暂时搁置，需要后续处理

---

### 3.2 典型问题深度分析

**问题描述**：SpringDoc 依赖版本冲突导致启动失败

**问题分析**：
```
冲突的依赖：
├── knife4j-openapi3-spring-boot-starter:4.1.0  (包含 springdoc 2.8.0)
└── springdoc-openapi-starter-webmvc-ui:2.8.0   (重复添加)
     ↓
导致类路径中存在两个版本的 springdoc 类
     ↓
SwaggerWelcomeCommon 找不到 AbstractSwaggerWelcome 的正确方法
```

**解决过程**：
1. 尝试 1：升级所有依赖到最新版本（结果：可能引入更多兼容性问题）
2. 尝试 2：排除冲突依赖（结果：knife4j 功能不完整）
3. 最终方案：删除重复的 `springdoc-openapi-starter-webmvc-ui` 依赖，只保留 knife4j

**经验总结**：
- Knife4j 已经包含了完整的 SpringDoc 依赖，不需要再单独添加
- 依赖冲突时，应该使用 Gradle 的 `dependencies` 或 `dependencyInsight` 任务分析
- 保留一个可靠的来源（knife4j），避免多个来源的版本不一致

---

## 四、下周工作计划

### 4.1 计划完成的任务

| 任务编号  | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|-------|----------------|-------|-----|-----|
| T-9-1 | 前端页面开发 | 100%  | 姬子鹏 | 高   |
| T-9-2 | 登录页面实现 | 100%   | 姬子鹏 | 高   |
| T-9-3 | 用户管理页面 | 100%   | 姬子鹏 | 高   |
| T-9-4 | 角色管理页面 | 100%  | 姬子鹏 | 中   |
| T-9-5 | 权限管理页面 | 100%  | 姬子鹏 | 中   |

**优先级说明**：
- 高：核心功能，必须完成
- 中：重要功能，尽量完成
- 低：锦上添花，可适当延后

---

### 4.2 需要提前准备的知识/技术

1. **[Vue.js 前端开发]**：
   - 学习资源：[Vue.js 官方文档](https://vuejs.org/)
   - 学习重点：组件化开发、Axios 请求、Router 路由

2. **[Element Plus UI 框架]**：
   - 学习资源：[Element Plus 官方文档](https://element-plus.org/)
   - 学习重点：表格、表单、对话框等组件使用

3. **[前后端 Token 交互]**：
   - 学习资源：[JWT 最佳实践](https://jwt.io/)
   - 学习重点：Token 存储、刷新机制、登出处理

---

## 五、个人贡献声明（重要）

### 5.1 本周个人工作量统计

| 工作类型 | 具体内容                 | 工作量估计（小时）   |
|---------|----------------------|-------------|
| Swagger 集成 | SpringDocConfig、SecurityConfig 配置 | 3.0h        |
| 问题排查 | 依赖冲突、路径配置问题修复 | 2.5h        |
| 测试补充 | Mapper/Service/Controller 测试 | 3.0h        |
| 文档完善 | API 文档注解添加 | 1.5h        |
| 文档编写 | 周报编写 | 1.5h        |
| Git 管理 | 15 次规范提交 | 1.0h        |
| 其他 | 查阅文档、AI 辅助学习 | 2.0h        |
| **合计** |                      | **14.5 小时** |

---

### 5.2 本周个人贡献亮点

1. **Swagger API 文档集成**：成功配置了完整的 API 文档体系，包括 OpenAPI 配置、JWT Bearer 认证、Security 路径放行等。

2. **问题排查能力强**：遇到 SpringDoc 依赖冲突和 Swagger UI 路径问题时，能快速定位原因并找到最佳解决方案。

3. **测试覆盖完善**：补充了 Mapper、Service、Controller 各层的测试用例，提高了代码质量。

---

### 5.3 本周自我评价

| 评价维度 | 自我评分（1-5 分） | 说明                    |
|---------|------------|-----------------------|
| 代码质量 | 4.5 分        | API 文档完善，测试覆盖率高 |
| 工作效率 | 4.0 分        | 问题排查花费较多时间 |
| 团队协作 | 5.0 分        | 单人开发，进度可控 |
| 学习能力 | 4.5 分        | 快速掌握 SpringDoc 配置 |
| 文档规范 | 4.0 分        | 周报及时完成 |
| **综合评分** | **4.3 分**  | 整体表现良好 |

**改进计划**：
1. 下周完成前端页面开发，实现完整的用户交互
2. 学习 Vue.js 和 Element Plus，加快前端开发进度
3. 继续保持良好的代码规范和测试习惯

---

## 六、团队协作评价（仅组长填写）

### 6.1 本周团队整体进展

**团队目标完成情况**：目前单人开发
- 本周计划完成任务数：5 个
- 实际完成任务数：5 个
- 完成率：100%

**团队协作状态**：
- 个人独立开发，进度可控

---

## 七、对课程/老师的建议

### 7.1 本周课程内容反馈

| 评价维度 | 评分（1-5 分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 3 分     | Swagger 配置相对简单 |
| 课程内容实用性 | 5 分    | 非常实用，API 文档是前后端协作的基础 |
| 课堂教学效果 | 5 分    | 讲解清晰，案例丰富 |
| 作业设计要求 | 4 分    | 要求明确 |

---

## 附录：参考资料

1. [SpringDoc 官方文档](https://springdoc.org/)
2. [Knife4j 官方文档](https://doc.xiaoyuanmin.cn/)
3. [OpenAPI 3.0 规范](https://swagger.io/specification/)
4. [Swagger 注解指南](https://github.com/swagger-api/swagger-core/wiki/Swagger-2.X---Annotations)
5. [JWT 官方文档](https://jwt.io/)
6. [JUnit 5 用户指南](https://junit.org/junit5/docs/current/user-guide/)
7. [Mockito 官方文档](https://site.mockito.org/)

---

**报告人签名**：姬子鹏

**提交日期**：2026 年 4 月 25 日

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

**评定日期**：2026 年 4 月 25 日
