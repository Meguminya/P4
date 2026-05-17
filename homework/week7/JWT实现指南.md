# 第7周作业：JWT安全机制实现指南

## 目录

1. [整体流程概览](#1-整体流程概览)
2. [Step 1：添加依赖与配置](#2-step-1添加依赖与配置)
3. [Step 2：JWT配置属性类](#3-step-2jwt配置属性类)
4. [Step 3：JWT令牌提供者](#4-step-3jwt令牌提供者)
5. [Step 4：JWT认证过滤器](#5-step-4jwt认证过滤器)
6. [Step 5：用户详情服务](#6-step-5用户详情服务)
7. [Step 6：异常处理器（401/403）](#7-step-6异常处理器401403)
8. [Step 7：安全配置](#8-step-7安全配置)
9. [Step 8：登录接口实现](#9-step-8登录接口实现)
10. [Step 9：现有接口添加Swagger注解与认证](#10-step-9现有接口添加swagger注解与认证)
11. [附录：注解速查表](#附录注解速查表)

---

## 1. 整体流程概览

### 1.1 登录流程

```
客户端                        服务端
  │                            │
  │──POST /api/auth/login─────>│
  │  {username, password}      │
  │                            ├──1. AuthenticationManager认证
  │                            ├──2. CustomUserDetailsService加载用户
  │                            ├──3. BCrypt验证密码
  │                            ├──4. JwtTokenProvider生成Token
  │                            │
  │<──200 OK + JWT Token───────│
  │  {token, type, username}   │
```

### 1.2 访问受保护资源流程

```
客户端                           服务端
  │                               │
  │──GET /api/users──────────────>│
  │  Header: Authorization:       │
  │  Bearer eyJhbG...             │
  │                               ├──1. JwtAuthenticationFilter拦截
  │                               ├──2. 提取并验证JWT
  │                               ├──3. 解析用户信息存入SecurityContext
  │                               ├──4. Spring Security检查权限
  │                               │
  │<──200 OK + 数据───────────────│
```

### 1.3 需要创建/修改的文件

| 文件 | 操作 | 说明 |
|------|------|------|
| `build.gradle` | 修改 | 添加JJWT依赖 |
| `application.yml` | 修改 | 添加JWT配置 |
| `JwtConfig.java` | 创建 | JWT配置属性类 |
| `JwtTokenProvider.java` | 创建 | JWT令牌生成/验证/解析 |
| `JwtAuthenticationFilter.java` | 创建 | JWT认证过滤器 |
| `CustomUserDetailsService.java` | 创建 | 用户详情服务 |
| `CustomUserDetails.java` | 创建 | 扩展UserDetails |
| `JwtAuthenticationEntryPoint.java` | 创建 | 401认证失败处理 |
| `JwtAccessDeniedHandler.java` | 创建 | 403权限不足处理 |
| `SecurityConfig.java` | 修改 | 添加JWT过滤器链配置 |
| `AuthController.java` | 修改 | 添加登录接口 |
| `AuthServiceImpl.java` | 修改 | 实现登录逻辑 |

---

## 2. Step 1：添加依赖与配置

### 2.1 build.gradle 添加JJWT依赖

在 `build.gradle` 的 `dependencies` 中添加：

```gradle
dependencies {
    // ... 其他现有依赖 ...

    // JJWT (Java JWT) 依赖 - 用于生成和解析JWT令牌
    implementation 'io.jsonwebtoken:jjwt-api:0.12.5'
    runtimeOnly 'io.jsonwebtoken:jjwt-impl:0.12.5'
    runtimeOnly 'io.jsonwebtoken:jjwt-jackson:0.12.5'
}
```

### 2.2 application.yml 添加JWT配置

在 `application.yml` 中添加：

```yaml
# JWT配置
jwt:
  # JWT密钥（至少256位，即32字节以上）
  secret: mySecretKeyForJWTTokenGenerationMustBeAtLeast256BitsLongForSecurity
  # JWT过期时间（毫秒）86400000 = 24小时
  expiration: 86400000
  # JWT请求头名称
  header: Authorization
  # JWT token前缀
  prefix: Bearer
```

---

## 3. Step 2：JWT配置属性类

> 将 `application.yml` 中的 `jwt` 配置映射为Java对象

**文件路径**：`cn.edu.swu.je.config.JwtConfig`

```java
package cn.edu.swu.je.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data                                    // Lombok: 自动生成getter/setter/toString等方法
@Component                               // Spring: 标记为Spring组件，自动注册为Bean
@ConfigurationProperties(prefix = "jwt") // Spring: 将yml中以"jwt"为前缀的配置绑定到此类的字段
public class JwtConfig {

    // JWT密钥，必须至少256位（32字节）
    private String secret;
    // JWT过期时间（毫秒）
    private Long expiration;
    // JWT请求头名称，如 "Authorization"
    private String header;
    // JWT token前缀，如 "Bearer"
    private String prefix;
}
```

**配置绑定原理**：

```
application.yml              JwtConfig 字段
jwt:                         ┌──────────────┐
  secret: xxx        ────>   │ secret       │
  expiration: 86400000 ───>  │ expiration   │
  header: Authorization ──>  │ header       │
  prefix: Bearer      ────>  │ prefix       │
                              └──────────────┘
```

---

## 4. Step 3：JWT令牌提供者

> 核心类，负责JWT令牌的生成、解析、验证

**文件路径**：`cn.edu.swu.je.security.jwt.JwtTokenProvider`

```java
package cn.edu.swu.je.security.jwt;

import cn.edu.swu.je.config.JwtConfig;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;  // Java标准注解：标记在依赖注入完成后自动执行的方法
import lombok.RequiredArgsConstructor;    // Lombok：为所有final字段自动生成构造方法
import lombok.extern.slf4j.Slf4j;         // Lombok：自动生成log日志对象
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;  // Spring：标记为Spring组件

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

// JWT令牌提供者，负责令牌的生成、验证、解析
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtConfig jwtConfig;
    private SecretKey secretKey;

    // 初始化签名密钥
    // @PostConstruct确保在Spring注入jwtConfig之后才执行此方法
    @PostConstruct
    public void init() {
        byte[] keyBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("Jwt密钥已初始化");
    }

    // ========== 生成JWT令牌 ==========
    public String generateToken(Authentication authentication) {
        // Authentication = 已认证的用户信息（包含用户名和权限）
        // authentication.getName() 获取用户名
        String username = authentication.getName();

        // 提取用户权限列表并转换为字符串列表
        // authentication.getAuthorities() 返回 Collection<GrantedAuthority>
        // :: 是方法引用，GrantedAuthority::getAuthority 等价于 authority -> authority.getAuthority()
        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        // 例如: ["ROLE_ADMIN", "user:read", "user:write"]

        // 计算过期时间
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtConfig.getExpiration());

        // 构建JWT令牌
        // builder() 创建建造者，开始构建
        // compact() 压缩并生成最终的JWT字符串
        String token = Jwts.builder()
                .subject(username)                        // sub(主题): 存储用户名
                .claim("authorities", authorities)        // 自定义声明: 存储权限列表
                .issuedAt(now)                            // iat(签发时间): 当前时间
                .expiration(expiryDate)                   // exp(过期时间): 过期时间
                .signWith(secretKey)                      // 使用密钥签名（sign=签名，With=使用）
                .compact();                               // compact(压缩): 生成最终字符串
        // 生成的JWT格式: Header.Payload.Signature（三部分用.分隔）

        log.debug("Generated JWT token for user: {}", username);
        return token;
    }

    // ========== 解析JWT令牌 ==========
    // Claims = 声明/声明内容，即JWT中存储的数据
    // JWT结构: Header(头部).Claims(数据).Signature(签名)
    private Claims parseToken(String token) {
        return Jwts.parser()                     // 1. 创建解析器(parser=解析器)
                .verifyWith(secretKey)            // 2. 设置验证密钥(verify=验证，With=使用)
                .build()                          // 3. 构建解析器(build=构建)
                .parseSignedClaims(token)         // 4. 解析已签名的JWT(parse=解析，Signed=已签名，Claims=声明)
                .getPayload();                    // 5. 获取载荷/数据(payload=载荷)
    }

    // ========== 从令牌获取用户名 ==========
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        // getSubject() 获取JWT中sub字段的值（即用户名）
        return claims.getSubject();
    }

    // ========== 从令牌获取认证信息 ==========
    public Authentication getAuthentication(String token) {
        Claims claims = parseToken(token);
        String username = claims.getSubject();

        // 从Claims中获取authorities自定义声明
        @SuppressWarnings("unchecked")
        List<String> authorities = (List<String>) claims.get("authorities", List.class);

        // 将字符串权限列表转换为GrantedAuthority对象列表
        // SimpleGrantedAuthority = 简单的权限实现类
        List<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        // 构建认证对象
        // 参数1: principal(主体) = 用户名
        // 参数2: credentials(凭证) = null（已验证过，不需要密码）
        // 参数3: authorities(权限) = 权限列表
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                username,
                null,
                grantedAuthorities
        );

        return authentication;
    }

    // ========== 验证令牌是否有效 ==========
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (SignatureException e) {
            // 签名不匹配，可能密钥错误或令牌被篡改
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            // 令牌格式错误
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            // 令牌已过期
            log.error("Expired JWT token: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            // 不支持的令牌格式
            log.error("Unsupported JWT token: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            // 参数不合法或令牌为空
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
}
```

---

## 5. Step 4：JWT认证过滤器

> 拦截每个请求，从请求头提取JWT并验证，将用户信息存入SecurityContext

**文件路径**：`cn.edu.swu.je.security.jwt.JwtAuthenticationFilter`

```java
package cn.edu.swu.je.security.jwt;

import cn.edu.swu.je.config.JwtConfig;
import jakarta.servlet.FilterChain;        // 过滤器链：决定是否继续执行后续过滤器
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;   // HTTP请求对象
import jakarta.servlet.http.HttpServletResponse;  // HTTP响应对象
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;  // Spring提供：确保每个请求只过滤一次

// JWT认证过滤器
// 继承OncePerRequestFilter，确保每个请求只执行一次过滤
@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtConfig jwtConfig;
    private final JwtTokenProvider jwtTokenProvider;

    // 重写父类的过滤方法
    // @Override表示重写父类OncePerRequestFilter的doFilterInternal方法
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // 1. 从HTTP请求头中提取JWT令牌
            String jwt = extractJwtFromRequest(request);

            // 2. 验证JWT令牌并获取认证信息
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                // 解析令牌获取认证对象
                Authentication authentication = jwtTokenProvider.getAuthentication(jwt);

                // 将认证信息设置到SecurityContext中
                // 后续的请求处理可以通过SecurityContextHolder获取当前用户信息
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("Set Authentication for user: {}", authentication.getName());
            }
        } catch (Exception e) {
            // 记录异常但不阻止请求继续处理
            // 认证失败时，请求仍会继续，但无法访问受保护资源
            log.error("Cannot set user authentication: {}", e.getMessage());
        }

        // 3. 继续执行过滤器链
        // 即使认证失败，请求仍会继续到达目标资源
        // Spring Security会根据SecurityContext中的认证信息决定是否允许访问
        filterChain.doFilter(request, response);
    }

    // 从请求头中提取JWT令牌
    private String extractJwtFromRequest(HttpServletRequest request) {
        // 从配置的请求头名称（如"Authorization"）获取值
        String bearerToken = request.getHeader(jwtConfig.getHeader());

        // 检查令牌是否存在并是否符合Bearer格式（如 "Bearer eyJhbG..."）
        if (StringUtils.hasText(bearerToken)
                && bearerToken.startsWith(jwtConfig.getPrefix() + " ")) {
            // 去掉"Bearer "前缀，返回真正的token
            // substring(7) 跳过 "Bearer " 这7个字符
            return bearerToken.substring(jwtConfig.getPrefix().length() + 1);
        }

        return null;
    }
}
```

---

## 6. Step 5：用户详情服务

> 从数据库加载用户信息和权限，供Spring Security认证使用

### 6.1 CustomUserDetails

**文件路径**：`cn.edu.swu.je.security.service.CustomUserDetails`

```java
package cn.edu.swu.je.security.service;

import cn.edu.swu.je.model.Permission;
import cn.edu.swu.je.model.Role;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;  // Spring Security：用户详情接口

import java.util.*;
import java.util.stream.Collectors;

// 自定义用户详情，扩展Spring Security的UserDetails接口
@Getter
@Builder
public class CustomUserDetails implements UserDetails {

    private Long id;
    private String username;
    private String password;
    private String email;
    private boolean enabled;
    private Set<Role> roles;
    private Set<Permission> permissions;

    // 获取用户权限列表
    // 将角色(ROLE_ADMIN)和权限(user:read)都转换为GrantedAuthority
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // 添加角色权限（格式: ROLE_XXX）
        authorities.addAll(roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toSet()));

        // 添加细粒度权限（格式: resource:action，如 user:read）
        authorities.addAll(permissions.stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getName()))
                .collect(Collectors.toSet()));

        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
```

### 6.2 CustomUserDetailsService

**文件路径**：`cn.edu.swu.je.security.service.CustomUserDetailsService`

```java
package cn.edu.swu.je.security.service;

import cn.edu.swu.je.mapper.PermissionMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.Permission;
import cn.edu.swu.je.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;         // Spring Security：用户详情接口
import org.springframework.security.core.userdetails.UserDetailsService;  // Spring Security：用户详情服务接口
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// 用户详情服务
// 实现UserDetailsService接口，供DaoAuthenticationProvider调用
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;

    // 根据用户名加载用户详情
    // Spring Security在认证时会自动调用此方法
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // 1. 从数据库查询用户（包含角色信息）
        User user = userMapper.selectByUsername(username);

        // 2. 检查用户是否存在
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 3. 加载用户的所有权限（通过角色关联）
        Set<Permission> permissions = new HashSet<>();
        // 获取用户直接关联的权限
        permissions.addAll(permissionMapper.selectByUser(user.getId()));

        // 获取用户通过角色关联的权限
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                List<Permission> rolePermissions = permissionMapper.selectByRole(role.getId());
                permissions.addAll(rolePermissions);
            }
        }

        // 4. 构建CustomUserDetails对象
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

## 7. Step 6：异常处理器（401/403）

> 统一认证失败的错误响应格式

### 7.1 JwtAuthenticationEntryPoint - 401认证失败

**文件路径**：`cn.edu.swu.je.security.jwt.JwtAuthenticationEntryPoint`

```java
package cn.edu.swu.je.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;   // Spring Security：认证异常
import org.springframework.security.web.AuthenticationEntryPoint;   // Spring Security：认证入口点接口
import org.springframework.stereotype.Component;

// 认证失败处理器（401 Unauthorized）
// 当未登录用户访问受保护资源时触发
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    // commence(开始/着手): 处理认证失败的情况
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException)
            throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        // 统一错误响应格式
        String jsonResponse = "{\"success\":false,\"code\":401,\"message\":\"未授权，请先登录\",\"data\":null}";
        response.getWriter().write(jsonResponse);
    }
}
```

### 7.2 JwtAccessDeniedHandler - 403权限不足

**文件路径**：`cn.edu.swu.je.security.jwt.JwtAccessDeniedHandler`

```java
package cn.edu.swu.je.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;  // Spring Security：访问拒绝异常
import org.springframework.security.web.access.AccessDeniedHandler; // Spring Security：访问拒绝处理器接口
import org.springframework.stereotype.Component;

// 权限不足处理器（403 Forbidden）
// 当已登录但权限不足的用户访问资源时触发
@Component
@RequiredArgsConstructor
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException)
            throws IOException {

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");

        // 统一错误响应格式
        String jsonResponse = "{\"success\":false,\"code\":403,\"message\":\"权限不足，无法访问\",\"data\":null}";
        response.getWriter().write(jsonResponse);
    }
}
```

**401 vs 403 区别**：

| 状态码 | 含义 | 触发场景 |
|--------|------|----------|
| 401 | 未认证 | 没有登录，没有提供有效的JWT |
| 403 | 未授权 | 已登录，但权限不够（如普通用户访问管理员接口） |

---

## 8. Step 7：安全配置

> Spring Security核心配置，整合所有JWT组件

**文件路径**：`cn.edu.swu.je.config.SecurityConfig`

```java
package cn.edu.swu.je.config;

import cn.edu.swu.je.security.jwt.*;
import cn.edu.swu.je.security.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;              // Spring：标记为配置类
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;  // 启用方法级安全（@PreAuthorize）
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;       // 启用Spring Security
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration       // Spring：标记为配置类
@EnableWebSecurity   // 启用Spring Security的Web安全功能
@EnableMethodSecurity // 启用方法级安全控制（使@PreAuthorize注解生效）
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;
    private final CustomUserDetailsService customUserDetailsService;

    // 密码编码器
    // BCrypt: 单向加密，每次加密结果不同（带随机盐），适合密码存储
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 认证提供者
    // DaoAuthenticationProvider: 基于数据库的认证
    // 关联CustomUserDetailsService和PasswordEncoder
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // 认证管理器
    // AuthenticationManager: 处理认证请求的核心接口
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig)
            throws Exception {
        return authConfig.getAuthenticationManager();
    }

    // 安全过滤器链配置
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF（跨站请求伪造防护）
                // 使用JWT不需要CSRF保护，因为JWT不依赖Cookie
                .csrf(csrf -> csrf.disable())

                // 配置会话管理为无状态(stateless=无状态)
                // 不使用HttpSession，完全依赖JWT进行认证
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 配置异常处理
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)  // 401: 未认证
                        .accessDeniedHandler(jwtAccessDeniedHandler)           // 403: 权限不足
                )

                // 配置授权规则
                .authorizeHttpRequests(auth -> auth
                        // 公开端点：注册和登录，无需认证
                        .requestMatchers("/api/auth/**").permitAll()
                        // H2控制台公开访问
                        .requestMatchers("/h2-console/**").permitAll()
                        // Swagger UI公开访问
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // 其他所有请求需要认证
                        .anyRequest().authenticated()
                )

                // 在UsernamePasswordAuthenticationFilter之前添加JWT过滤器
                // 这样JWT验证会在Spring Security默认的表单登录之前执行
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)

                // H2控制台需要同源策略
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                );

        return http.build();
    }
}
```

---

## 9. Step 8：登录接口实现

### 9.1 AuthService 接口添加login方法

**文件路径**：`cn.edu.swu.je.api.auth.service.AuthService`

```java
package cn.edu.swu.je.api.auth.service;

import cn.edu.swu.je.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.je.api.auth.dto.request.UserRegisterRequest;

public interface AuthService {

    Long register(UserRegisterRequest registerRequest);

    // 登录方法，返回JWT token
    String login(UserLoginRequest loginRequest);
}
```

### 9.2 AuthServiceImpl 实现登录逻辑

**文件路径**：`cn.edu.swu.je.api.auth.service.AuthServiceImpl`

在现有类中添加 `login` 方法，并注入 `AuthenticationManager` 和 `JwtTokenProvider`：

```java
package cn.edu.swu.je.api.auth.service;

import cn.edu.swu.je.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.je.api.auth.dto.request.UserRegisterRequest;
import cn.edu.swu.je.mapper.RoleMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.mapper.UserRoleMapper;
import cn.edu.swu.je.model.Role;
import cn.edu.swu.je.model.User;
import cn.edu.swu.je.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;  // Spring Security：认证管理器
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final RoleMapper roleMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;  // 认证管理器
    private final JwtTokenProvider jwtTokenProvider;            // JWT令牌提供者

    // ... register方法保持不变 ...

    @Override
    public String login(UserLoginRequest loginRequest) {
        log.info("User login attempt: {}", loginRequest.getUsername());

        // 1. 创建认证token（包含用户名和密码）
        // UsernamePasswordAuthenticationToken: Spring Security的认证令牌
        // 此时是未认证状态
        Authentication authenticationToken = new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(),
                loginRequest.getPassword()
        );

        // 2. 使用AuthenticationManager进行认证
        // 内部流程：
        //   a. 调用CustomUserDetailsService.loadUserByUsername()加载用户
        //   b. 使用BCryptPasswordEncoder验证密码
        //   c. 认证成功返回已认证的Authentication对象
        //   d. 认证失败抛出BadCredentialsException
        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        // 3. 将认证信息设置到SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 4. 生成JWT token
        String token = jwtTokenProvider.generateToken(authentication);

        log.info("User logged in successfully: {}", loginRequest.getUsername());
        return token;
    }
}
```

### 9.3 AuthController 添加登录接口

**文件路径**：`cn.edu.swu.je.api.auth.controller.AuthController`

在现有类中添加 `login` 方法：

```java
// ... 现有import ...

import cn.edu.swu.je.api.auth.dto.request.UserLoginRequest;
import cn.edu.swu.je.api.auth.dto.response.UserLoginResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponse;           // Swagger：响应描述
import io.swagger.v3.oas.annotations.security.SecurityRequirement;    // Swagger：安全需求

@Slf4j
@RestController
@RequestMapping("api/auth/")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户注册、登录等认证相关接口")
public class AuthController {
    private final AuthService authService;

    // ... register方法保持不变 ...

    // 登录接口
    @Operation(summary = "用户登录", description = "验证用户凭据并返回JWT token")
    @ApiResponse(responseCode = "200", description = "登录成功")
    @ApiResponse(responseCode = "401", description = "用户名或密码错误")
    @PostMapping("/login")
    public ApiResponse<UserLoginResponse> login(
            @Valid @RequestBody UserLoginRequest loginRequest) {

        String token = authService.login(loginRequest);

        // 构建登录响应
        UserLoginResponse response = UserLoginResponse.builder()
                .token(token)
                .type("Bearer")
                .username(loginRequest.getUsername())
                .build();

        return ApiResponse.success("登录成功", response);
    }
}
```

### 9.4 UserLoginResponse 添加Swagger注解

**文件路径**：`cn.edu.swu.je.api.auth.dto.response.UserLoginResponse`

```java
package cn.edu.swu.je.api.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;  // Swagger：数据模型描述
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录响应")
public class UserLoginResponse {

    @Schema(description = "JWT令牌", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "令牌类型", example = "Bearer")
    private String type;

    @Schema(description = "用户名", example = "admin")
    private String username;
}
```

---

## 10. Step 9：现有接口添加Swagger注解与认证

> 受保护的接口需要添加 `@SecurityRequirement` 注解，表明需要JWT认证

### 10.1 UserController

```java
package cn.edu.swu.je.api.users.controller;

import cn.edu.swu.je.api.users.dto.response.PageResult;
import cn.edu.swu.je.api.users.dto.response.UserResponse;
import cn.edu.swu.je.api.users.service.UserService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;       // Swagger：接口描述
import io.swagger.v3.oas.annotations.Parameter;        // Swagger：参数描述
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;  // Swagger：标记接口需要认证
import io.swagger.v3.oas.annotations.tags.Tag;         // Swagger：API分组标签
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/api/users")
@RestController
@Tag(name = "用户管理", description = "用户的增删改查操作")
@SecurityRequirement(name = "bearerAuth")  // 该控制器下所有接口都需要JWT认证
public class UserController {
    private final UserService userService;

    @Operation(summary = "获取用户列表", description = "分页查询用户，支持用户名、邮箱、状态筛选")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @GetMapping
    public ApiResponse<PageResult<UserResponse>> getUsers(
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "用户名筛选") @RequestParam(required = false) String username,
            @Parameter(description = "邮箱筛选") @RequestParam(required = false) String email,
            @Parameter(description = "启用状态筛选") @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.success("查询成功", userService.getUsers(page, size,
                username, email, enabled));
    }

    @Operation(summary = "获取用户详情", description = "根据ID查询用户详细信息，包含角色列表")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserById(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        try {
            return ApiResponse.success("查询成功", userService.getUserById(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }

    @Operation(summary = "删除用户", description = "根据ID删除用户")
    @ApiResponse(responseCode = "200", description = "删除成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ApiResponse.success("删除成功", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }

    @Operation(summary = "更新用户", description = "根据ID更新用户信息")
    @ApiResponse(responseCode = "200", description = "更新成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateUser(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "邮箱") @RequestParam(required = false) String email,
            @Parameter(description = "启用状态") @RequestParam(required = false) Boolean enabled) {
        try {
            userService.updateUser(id, username, email, enabled);
            return ApiResponse.success("更新成功", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}
```

### 10.2 RoleController

```java
package cn.edu.swu.je.api.roles.controller;

import cn.edu.swu.je.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.je.api.roles.dto.response.RoleResponse;
import cn.edu.swu.je.api.roles.service.RoleService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色的增删改查操作")
@SecurityRequirement(name = "bearerAuth")  // 需要JWT认证
public class RoleController {
    private final RoleService roleService;

    @Operation(summary = "获取角色列表", description = "查询所有角色信息")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @GetMapping
    public ApiResponse<List<RoleResponse>> getAllRoles() {
        return ApiResponse.success("查询成功", roleService.getAllRoles());
    }

    @Operation(summary = "获取角色详情", description = "根据ID查询角色详细信息，包含权限列表")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @GetMapping("/{id}")
    public ApiResponse<RoleResponse> getRoleById(
            @Parameter(description = "角色ID") @PathVariable Long id) {
        try {
            return ApiResponse.success("查询成功", roleService.getRoleById(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }

    @Operation(summary = "获取角色权限列表", description = "根据角色ID查询该角色的所有权限")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @GetMapping("/{id}/permissions")
    public ApiResponse<List<PermissionResponse>> getRolePermissions(
            @Parameter(description = "角色ID") @PathVariable Long id) {
        try {
            return ApiResponse.success("查询成功", roleService.getRolePermissions(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}
```

### 10.3 PermissionController

```java
package cn.edu.swu.je.api.permissions.controller;

import cn.edu.swu.je.api.permissions.dto.response.PermissionResponse;
import cn.edu.swu.je.api.permissions.service.PermissionService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@Tag(name = "权限管理", description = "权限的增删改查操作")
@SecurityRequirement(name = "bearerAuth")  // 需要JWT认证
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "获取权限列表", description = "查询所有权限信息")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @GetMapping
    public ApiResponse<List<PermissionResponse>> getAllPermissions() {
        return ApiResponse.success("查询成功", permissionService.getAllPermissions());
    }

    @Operation(summary = "获取权限详情", description = "根据ID查询权限详细信息")
    @ApiResponse(responseCode = "200", description = "查询成功")
    @ApiResponse(responseCode = "401", description = "未授权")
    @GetMapping("/{id}")
    public ApiResponse<PermissionResponse> getPermissionById(
            @Parameter(description = "权限ID") @PathVariable Long id) {
        try {
            return ApiResponse.success("查询成功", permissionService.getPermissionById(id));
        } catch (IllegalArgumentException e) {
            return ApiResponse.badRequest(e.getMessage());
        }
    }
}
```

### 10.4 Swagger配置类（使SecurityRequirement生效）

**文件路径**：`cn.edu.swu.je.config.SwaggerConfig`

```java
package cn.edu.swu.je.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;       // Swagger：OpenAPI定义
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;  // Swagger：安全方案定义
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(  // OpenAPI基本信息定义
        info = @Info(
                title = "RBAC管理系统API",
                version = "1.0",
                description = "基于JWT认证的RBAC权限管理系统"
        )
)
@SecurityScheme(  // 定义安全方案，与@SecurityRequirement(name="bearerAuth")对应
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public class SwaggerConfig {
}
```

---

## 附录：注解速查表

### Spring 注解

| 注解 | 中文意思 | 作用 |
|------|----------|------|
| `@Component` | 组件 | 标记为Spring组件，自动注册为Bean |
| `@Configuration` | 配置类 | 标记为Spring配置类 |
| `@Service` | 服务 | 标记为Spring服务组件 |
| `@RestController` | REST控制器 | 标记为REST控制器（=@Controller+@ResponseBody） |
| `@Bean` | Bean | 将方法返回值注册为Spring Bean |
| `@PostConstruct` | 构造后执行 | 依赖注入完成后自动执行的方法 |
| `@ConfigurationProperties` | 配置属性 | 将yml配置绑定到类字段 |
| `@EnableWebSecurity` | 启用Web安全 | 启用Spring Security的Web安全功能 |
| `@EnableMethodSecurity` | 启用方法安全 | 启用方法级安全控制（使@PreAuthorize生效） |
| `@PreAuthorize` | 预授权 | 方法执行前检查权限 |

### Lombok 注解

| 注解 | 中文意思 | 作用 |
|------|----------|------|
| `@RequiredArgsConstructor` | 必需参数构造器 | 为所有final字段生成构造方法 |
| `@Data` | 数据 | 生成getter/setter/toString/equals/hashCode |
| `@Slf4j` | Slf4j日志 | 自动生成log日志对象 |
| `@Builder` | 建造者 | 生成建造者模式代码 |
| `@Getter` / `@Setter` | 获取/设置 | 生成getter/setter方法 |
| `@NoArgsConstructor` | 无参构造器 | 生成无参构造方法 |
| `@AllArgsConstructor` | 全参构造器 | 生成全参构造方法 |

### Swagger 注解

| 注解 | 中文意思 | 作用 |
|------|----------|------|
| `@Tag` | 标签 | API分组标签 |
| `@Operation` | 操作 | 接口描述 |
| `@ApiResponse` | API响应 | 响应描述 |
| `@Schema` | 模式/架构 | 数据模型描述 |
| `@Parameter` | 参数 | 参数描述 |
| `@SecurityRequirement` | 安全需求 | 标记接口需要认证 |
| `@OpenAPIDefinition` | OpenAPI定义 | OpenAPI基本信息 |
| `@SecurityScheme` | 安全方案 | 定义认证方式（如Bearer JWT） |

### JJWT 关键方法

| 方法 | 中文意思 | 作用 |
|------|----------|------|
| `Jwts.builder()` | 创建建造者 | 开始构建JWT |
| `.compact()` | 压缩 | 生成最终的JWT字符串 |
| `Jwts.parser()` | 创建解析器 | 开始解析JWT |
| `.verifyWith(key)` | 使用密钥验证 | 设置验证签名用的密钥 |
| `.build()` | 构建 | 完成解析器构建 |
| `.parseSignedClaims()` | 解析已签名声明 | 解析并验证JWT |
| `.getPayload()` | 获取载荷 | 获取JWT中的数据（Claims） |
| `.getSubject()` | 获取主题 | 获取sub字段（用户名） |
