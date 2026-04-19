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
| **报告周次** | 第 7 周                                        |
| **报告日期** | 2026 年 4 月 18 日                              |
| **团队名称** | 健行无忧团队                                       |
| **项目主题** | 健行无忧 - 科学运动服务平台                              |
| **报告人姓名** | 姬子鹏                                          |
| **报告人学号** | 222022320082002                              |
| **报告人角色** | 组长                                           |
| **本周 Git 提交次数** | 18 次                                          |
| **本周代码行数** | 约 1800 行（可使用 Git 统计：`git diff --stat HEAD~1`） |

---

## 一、本周工作总结

### 1.1 完成的功能/任务

| 任务编号  | 任务描述      | 完成度  | 负责人 | 备注                         |
|-------|-----------|------|-----|----------------------------|
| T-7-1 | JWT Token Provider 实现 | 100% | 姬子鹏 | generateToken, validateToken, getAuthentication |
| T-7-2 | JWT Authentication Filter 实现 | 100% | 姬子鹏 | 从请求头提取JWT，设置SecurityContext |
| T-7-3 | CustomUserDetailsService 实现 | 100% | 姬子鹏 | 从数据库加载用户和权限信息 |
| T-7-4 | SecurityConfig 安全配置 | 100% | 姬子鹏 | BCrypt密码加密、无状态会话、过滤器链 |
| T-7-5 | JWT 异常处理器实现 | 100% | 姬子鹏 | JwtAuthenticationEntryPoint (401)、JwtAccessDeniedHandler (403) |
| T-7-6 | 登录接口完善 | 100% | 姬子鹏 | POST /api/auth/login，使用AuthenticationManager认证 |
| T-7-7 | 接口权限保护 | 100% | 姬子鹏 | 所有API接口需要认证，/api/admin/**需要ADMIN角色 |
| T-7-8 | 单元测试编写 | 100% | 姬子鹏 | 6个测试类，覆盖所有安全组件 |


**完成度说明**：
- `100%`：已完成并测试通过
- `80%`：基本完成，有细节待优化
- `50%`：完成一半，仍在开发中
- `20%`：刚起步，遇到问题较多

---

### 1.2 技术实现要点

#### 功能 1：[JWT Token Provider 实现]

**实现思路**：
- 使用 JJWT 库（jjwt-api、jjwt-impl、jjwt-jackson）处理 JWT
- 从配置文件读取密钥（至少256位）和过期时间
- Token 包含用户名和权限列表，使用 HS256 算法签名
- 实现 Token 生成、验证、解析的完整流程

**关键代码片段**：
```java
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
    private final JwtConfig jwtConfig;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        byte[] keyBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("Jwt密钥已初始化");
    }

    public String generateToken(Authentication authentication) {
        String username = authentication.getName();
        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + jwtConfig.getExpiration());

        String token = Jwts.builder()
                .subject(username)
                .claim("authorities", authorities)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(secretKey)
                .compact();
        return token;
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token expired: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        }
        return false;
    }

    public Authentication getAuthentication(String token) {
        Claims claims = parseToken(token);
        String username = claims.getSubject();
        @SuppressWarnings("unchecked")
        List<String> authorities = (List<String>) claims.get("authorities", List.class);
        List<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        return new UsernamePasswordAuthenticationToken(username, null, grantedAuthorities);
    }
}
```

**遇到的难点及解决**：
- 难点：JWT 密钥需要至少 256 位，否则会抛出异常
- 解决方案：在 `application.yml` 中配置足够长的密钥，并使用 `Keys.hmacShaKeyFor()` 创建密钥对象

---

#### 功能 2：[JWT Authentication Filter 实现]

**实现思路**：
- 继承 `OncePerRequestFilter`，确保每个请求只执行一次
- 从 `Authorization` 请求头提取 Bearer Token
- 验证 Token 有效性，有效则设置认证信息到 SecurityContext
- 无论认证成功与否，都继续执行过滤器链

**关键代码片段**：
```java
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtConfig jwtConfig;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = extractJwtFromRequest(request);
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                Authentication authentication = jwtTokenProvider.getAuthentication(jwt);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage());
        }
        filterChain.doFilter(request, response);
    }

    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(jwtConfig.getHeader());
        if (StringUtils.hasText(bearerToken)
                && bearerToken.startsWith(jwtConfig.getPrefix() + " ")) {
            return bearerToken.substring(jwtConfig.getPrefix().length() + 1);
        }
        return null;
    }
}
```

**遇到的难点及解决**：
- 难点：过滤器中异常处理不当会导致请求被阻塞
- 解决方案：使用 try-catch 捕获所有异常，记录日志但不影响过滤器链继续执行

---

#### 功能 3：[SecurityConfig 安全配置]

**实现思路**：
- 配置 BCryptPasswordEncoder 进行密码加密
- 配置无状态会话（STATELESS），完全依赖 JWT
- 配置公开端点（/api/auth/**）和受保护端点
- 添加 JWT 过滤器到过滤器链
- 配置认证失败和权限不足的异常处理器

**关键代码片段**：
```java
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@Configuration
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/h2-console/**",
                    "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(jwtAccessDeniedHandler))
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

**遇到的难点及解决**：
- 难点：Spring Security 6.x 版本配置方式有较大变化
- 解决方案：使用 Lambda DSL 方式配置 HttpSecurity，避免 deprecated 警告

---

#### 功能 4：[CustomUserDetails 实现]

**实现思路**：
- 创建 CustomUserDetails 类，实现 UserDetails 接口
- 整合用户的角色权限和直接分配的权限
- 在 CustomUserDetailsService 中从数据库加载完整用户信息

**关键代码片段**：
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {
    private Long id;
    private String username;
    private String password;
    private String email;
    private boolean enabled;
    private Set<Role> roles;
    private Set<Permission> permissions;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();
        if (roles != null) {
            Set<GrantedAuthority> roleAuthorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().replace("ROLE_", "")))
                    .collect(Collectors.toSet());
            authorities.addAll(roleAuthorities);
        }
        if (permissions != null) {
            Set<GrantedAuthority> permissionAuthorities = permissions.stream()
                    .map(permission -> new SimpleGrantedAuthority(permission.getResource() + ":" + permission.getAction()))
                    .collect(Collectors.toSet());
            authorities.addAll(permissionAuthorities);
        }
        return authorities;
    }
}
```

---

## 二、技术收获与学习心得

### 2.1 本周学到的技术知识点

1. **[JWT 认证机制]**：
   - 学习场景：用户无状态认证
   - 掌握程度：☑️ 基本掌握
   - 学习心得：JWT 由 Header、Payload、Signature 三部分组成，通过签名验证确保安全性。无状态认证适合 API 接口，避免了 Session 的局限性。

2. **[Spring Security 6.x]**：
   - 学习场景：安全配置和过滤器链
   - 掌握程度：☑️ 基本掌握
   - 学习心得：Spring Security 通过过滤器链实现认证授权。JWT 过滤器需要在 `UsernamePasswordAuthenticationFilter` 之前添加，才能确保认证信息正确设置。

3. **[BCrypt 密码加密]**：
   - 学习场景：用户密码存储
   - 掌握程度：☑️ 基本掌握
   - 学习心得：BCrypt 是单向哈希函数，自带盐值，安全性高。同一个密码每次加密结果都不同，但都能验证通过。

4. **[RBAC 权限模型]**：
   - 学习场景：基于角色的访问控制
   - 掌握程度：☑️ 基本掌握
   - 学习心得：RBAC 通过角色连接用户和权限，简化了权限管理。用户 -> 角色 -> 权限 的多对多关系通过中间表实现。

5. **[Spring Security Test]**：
   - 学习场景：安全组件单元测试
   - 掌握程度：☑️ 了解
   - 学习心得：使用 `@WithMockUser` 可以模拟认证用户，使用 `SecurityMockMvcRequestPostProcessors` 可以添加认证信息到请求。

---

### 2.2 代码质量改进

- [安全加固] 移除第6周临时添加的 permitAll 配置，所有API接口都需要认证
- [异常处理] 添加 JWT 异常处理器，返回友好的 JSON 错误响应
- [密码安全] 使用 BCrypt 加密存储密码，不再明文存储
- [测试覆盖] 编写 6 个测试类，覆盖所有安全组件

**具体说明**：
- 公开端点仅限于 `/api/auth/**`（登录、注册）
- 其他所有端点都需要有效 JWT Token 才能访问
- 权限不足时返回 403 Forbidden

---

## 三、遇到的问题与解决方案

### 3.1 技术问题记录

| 问题编号  | 问题描述         | 影响范围   | 解决状态 | 解决方案                         | 参考链接 |
|-------|--------------|--------|---|------------------------------|--|
| P-7-1 | JWT 密钥长度不足导致启动失败 | 整个项目启动 | ✅ 已解决 | 配置至少256位（32字节）的密钥 |  |
| P-7-2 | Spring Security 6.x 配置方式变化 | 安全配置 | ✅ 已解决 | 使用 Lambda DSL 方式配置 |  |
| P-7-3 | BCrypt 密码不匹配导致登录失败 | 用户登录 | ✅ 已解决 | 确保 data.sql 中使用 BCrypt 加密的密码 |  |
| P-7-4 | JwtAuthenticationFilterTest 中 doFilterInternal 访问权限问题 | 单元测试 | ✅ 已解决 | 使用公共方法 doFilter() 替代 |  |
| P-7-5 | 接口返回 403 但没有 JSON 响应体 | 异常处理 | ✅ 已解决 | 在异常处理器中手动写入 JSON 响应 |  |

**解决状态说明**：
- ✅ 已解决：问题已完全解决
- ⏳ 进行中：正在解决，尚未完成
- ❌ 未解决：暂时搁置，需要后续处理

---

### 3.2 典型问题深度分析

**问题描述**：JWT 过滤器在单元测试中无法直接调用 doFilterInternal

**问题分析**：
- `JwtAuthenticationFilter` 继承自 `OncePerRequestFilter`
- `doFilterInternal` 方法是 `protected` 访问权限
- 测试类在不同的包下（`cn.edu.swu.rbac.security` vs `cn.edu.swu.rbac.security.jwt`）
- 无法直接调用 `protected` 方法

**解决过程**：
1. 尝试 1：使用反射调用 `doFilterInternal`（结果：代码复杂，不推荐）
2. 尝试 2：使用 `@SpringBootTest` 进行集成测试（结果：需要启动整个 Spring 容器）
3. 最终方案：使用 `doFilter()` 公共方法，它内部会调用 `doFilterInternal()`

**经验总结**：
- 测试 Filter 时，应该使用 `doFilter()` 而非 `doFilterInternal()`
- `OncePerRequestFilter` 的 `doFilter()` 是公共方法，会正确调用 `doFilterInternal()`
- 这样的设计确保了 Filter 的核心逻辑不会被外部直接访问

---

## 四、下周工作计划

### 4.1 计划完成的任务

| 任务编号  | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|-------|----------------|-------|-----|-----|
| T-8-1 | 前端页面集成 | 100%  | 姬子鹏 | 高   |
| T-8-2 | 登录页面和 Token 管理 | 100%   | 姬子鹏 | 高   |
| T-8-3 | 用户管理页面 | 100%   | 姬子鹏 | 高   |
| T-8-4 | 角色管理页面 | 100%  | 姬子鹏 | 中   |
| T-8-5 | 权限管理页面 | 100%  | 姬子鹏 | 中   |

**优先级说明**：
- 高：核心功能，必须完成
- 中：重要功能，尽量完成
- 低：锦上添花，可适当延后

---

### 4.2 需要提前准备的知识/技术

1. **[Vue.js 前端开发]**：
   - 学习资源：[Vue.js 官方文档](https://vuejs.org/)
   - 学习重点：组件化开发、Axios 请求、Router 路由

2. **[前后端 Token 交互]**：
   - 学习资源：[JWT 最佳实践](https://jwt.io/)
   - 学习重点：Token 存储、刷新机制、登出处理

3. **[前端权限控制]**：
   - 学习资源：[Vue ACL 权限控制](https://router.vuejs.org/)
   - 学习重点：路由守卫、动态菜单、按钮级别权限

---

## 五、个人贡献声明（重要）

### 5.1 本周个人工作量统计

| 工作类型 | 具体内容                 | 工作量估计（小时）   |
|---------|----------------------|-------------|
| JWT 实现 | JwtTokenProvider、JwtAuthenticationFilter | 4.0h        |
| 安全配置 | SecurityConfig、异常处理器 | 3.0h        |
| 用户认证 | CustomUserDetailsService、登录接口完善 | 3.0h        |
| 密码加密 | BCrypt 配置、data.sql 更新 | 1.5h        |
| 单元测试 | 6 个安全组件测试类编写与调试 | 4.0h        |
| 问题调试 | 各种安全配置和测试问题排查与修复 | 3.0h        |
| 文档编写 | 周报编写 | 1.5h        |
| Git 管理 | 18 次规范提交 | 1.0h        |
| 其他 | 查阅文档、AI 辅助学习 | 2.0h        |
| **合计** |                      | **23.0 小时** |

---

### 5.2 本周个人贡献亮点

1. **完整的 JWT 安全体系**：实现了从 Token 生成、验证、解析的完整流程，包括登录认证、接口保护、异常处理等全套安全机制。

2. **规范的测试覆盖**：编写了 6 个测试类，覆盖 JwtTokenProvider、JwtAuthenticationFilter、CustomUserDetailsService、AuthController 等所有安全组件，测试覆盖率高。

3. **问题排查能力强**：遇到 Spring Security 6.x 配置变化、Filter 测试访问权限等问题时，能快速定位原因并找到最佳解决方案。

---

### 5.3 本周自我评价

| 评价维度 | 自我评分（1-5 分） | 说明                    |
|---------|------------|-----------------------|
| 代码质量 | 4.5 分        | 安全机制完善，代码规范，测试覆盖率高 |
| 工作效率 | 4.0 分        | 功能较多，花费时间较长 |
| 团队协作 | 5.0 分        | 单人开发，进度可控 |
| 学习能力 | 5.0 分        | 快速掌握 Spring Security 6.x |
| 文档规范 | 4.0 分        | 周报及时完成 |
| **综合评分** | **4.5 分**  | 整体表现良好 |

**改进计划**：
1. 下周完成前端页面集成，实现完整的用户交互
2. 学习 Vue.js 前端框架，加快前端开发进度
3. 继续保持良好的代码规范和安全意识

---

## 六、团队协作评价（仅组长填写）

### 6.1 本周团队整体进展

**团队目标完成情况**：目前单人开发
- 本周计划完成任务数：8 个
- 实际完成任务数：8 个
- 完成率：100%

**团队协作状态**：
- 个人独立开发，进度可控

---

## 七、对课程/老师的建议

### 7.1 本周课程内容反馈

| 评价维度 | 评分（1-5 分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 4 分     | 难度适中，需要理解 Spring Security 过滤器链 |
| 课程内容实用性 | 5 分    | 非常实用，直接应用到项目中 |
| 课堂教学效果 | 5 分    | 案例丰富，循序渐进 |
| 作业设计要求 | 5 分    | 要求明确，有挑战性 |

---

## 附录：参考资料

1. [Spring Security 官方文档](https://spring.io/projects/spring-security)
2. [JWT 官方文档](https://jwt.io/)
3. [JJWT 库 GitHub](https://github.com/jwtk/jjwt)
4. [BCrypt 密码加密原理](https://en.wikipedia.org/wiki/Bcrypt)
5. [Spring Security 6.x 迁移指南](https://spring.io/blog/2022/02/14/spring-security-without-the-websecurityconfigureradapter)
6. [AI 辅助编程工具](https://www.doubao.com/chat/)
7. [DeepSeek AI](https://chat.deepseek.com/)

---

**报告人签名**：姬子鹏

**提交日期**：2026 年 4 月 18 日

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

**评定日期**：2026 年 4 月 18 日
