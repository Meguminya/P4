# 第4周作业 - RBAC权限系统基础实现

## 📋 作业概述

本周作业要求你在自己的Gitee仓库中实现一个基于RBAC模型的用户-角色-权限管理系统的**基础数据层**。这是整个项目的"统一底盘"，后续所有组的项目都将在此基础上进行个性化扩展。

**作业截止时间**：下周上课前

**作业提交位置**：你的Gitee仓库的 `/backend` 目录下

---

## 🎯 作业目标

通过本周作业，你将：
- ✅ 掌握Spring Boot项目的基础配置
- ✅ 理解并实现RBAC权限模型
- ✅ 掌握H2内存数据库的使用
- ✅ 熟练使用Lombok简化代码
- ✅ 编写规范的单元测试

---

## 📝 作业任务清单

### 任务1：项目初始化（10分）

在你的Gitee仓库中创建 `/backend` 目录，并完成以下配置：

1. **项目结构要求**：
   ```
   backend/
   ├── src/
   │   ├── main/
   │   │   ├── java/cn/edu/swu/rbac/
   │   │   │   ├── Application.java      # 主启动类
   │   │   │   ├── model/                 # 实体类包
   │   │   │   │   ├── User.java
   │   │   │   │   ├── Role.java
   │   │   │   │   └── Permission.java
   │   │   │   └── enums/                 # 枚举类包
   │   │   │       ├── PermissionAction.java
   │   │   │       └── ResourceType.java
   │   │   └── resources/
   │   │       ├── application.yaml      # 配置文件
   │   │       ├── schema.sql            # 表结构脚本
   │   │       └── data.sql              # 初始化数据脚本
   │   └── test/
   │       └── java/cn/edu/swu/rbac/
   │           └── model/
   │               └── UserTests.java    # 测试类
   └── build.gradle                       # 构建配置
   ```

2. **Gradle配置**：
    - Spring Boot版本：3.4.3
    - 依赖项：Spring Web、H2 Database、Lombok、Validation、MyBatis Framework、JUnit

3. **主启动类**：
    - 类名：`Application`（不要使用`BookstoreApplication`）
    - 包名：`cn.edu.swu.rbac`
    - 添加`@SpringBootApplication`注解

### 任务2：数据库设计与配置（25分）

1. **创建schema.sql**（10分）：
    - `users`表：id、username、password、email、enabled、created_at、updated_at
    - `roles`表：id、name、description、created_at、updated_at
    - `permissions`表：id、name、description、resource、action、created_at、updated_at
    - `user_role`关联表：user_id、role_id（联合主键+外键约束）
    - `role_permission`关联表：role_id、permission_id（联合主键+外键约束）
    - 所有表都需要创建合适的索引

2. **创建data.sql**（10分）：
    - 至少插入5个权限（user:create、user:read、user:update、user:delete等）
    - 至少插入3个角色（ROLE_ADMIN、ROLE_USER、ROLE_GUEST）
    - 为每个角色分配合适的权限
    - 至少插入4个测试用户（admin、user、guest、disabled）
    - 为用户分配角色

3. **配置application.yaml**（5分）：
    - 配置H2数据库（内存模式）
    - 启用H2控制台
    - 配置SQL自动初始化
    - 配置MyBatis（驼峰命名转换、日志）

### 任务3：实体类设计（35分）

1. **User实体类**（15分）：
    - 使用Lombok注解：`@Data`、`@Builder`、`@NoArgsConstructor`、`@AllArgsConstructor`
    - 添加验证注解：`@NotBlank`、`@Email`、`@Size`
    - 密码字段使用`@JsonIgnore`
    - 实现`Set<Role> roles`多对多关系
    - 实现业务方法：
        - `addRole(Role role)` - 添加角色
        - `removeRole(Role role)` - 移除角色
        - `hasRole(String roleName)` - 检查是否拥有角色
        - `getPermissions()` - 获取用户的所有权限（通过角色）
        - `hasPermission(String permissionName)` - 检查是否拥有权限

2. **Role实体类**（10分）：
    - 使用Lombok注解
    - 实现`Set<User> users`和`Set<Permission> permissions`多对多关系
    - 实现业务方法：
        - `addPermission(Permission permission)` - 添加权限
        - `hasPermission(String permissionName)` - 检查是否拥有权限

3. **Permission实体类**（10分）：
    - 字段：id、name、description、resource、action
    - 实现静态方法：`buildPermissionName(String resource, String action)`

### 任务4：枚举类设计（10分）

1. **PermissionAction枚举**：
    - CREATE("create")
    - READ("read")
    - UPDATE("update")
    - DELETE("delete")
    - CONFIG("config")

2. **ResourceType枚举**：
    - USER("user")
    - ROLE("role")
    - PERMISSION("permission")
    - SYSTEM("system")

### 任务5：单元测试（20分）

创建`UserTests.java`测试类，包含以下测试用例：

1. **testUserBuilder**（5分）：
    - 测试Lombok @Builder功能
    - 验证对象创建是否正确

2. **testUserRoleManagement**（10分）：
    - 测试添加角色
    - 测试重复添加同一角色（应该返回false）
    - 测试`hasRole`方法

3. **testGetPermissions**（5分）：
    - 创建用户、角色、权限的关联关系
    - 测试`getPermissions`方法是否正确获取所有权限
    - 测试`hasPermission`方法

**要求**：
- 所有测试必须通过
- 使用JUnit 5断言方法（`assertEquals`、`assertTrue`、`assertNotNull`等）

---

## ✅ 验收标准

### 必须满足（90分以上）

- [ ] 项目目录结构符合要求，位于`/backend`目录下
- [ ] application.yaml配置正确，应用可以正常启动
- [ ] H2控制台可以访问（http://localhost:8080/h2-console）
- [ ] 数据库表创建成功，所有表结构和索引正确
- [ ] 初始化数据插入成功
- [ ] 三个实体类设计完整，包含所有必填字段和业务方法
- [ ] 两个枚举类设计正确
- [ ] 所有单元测试通过
- [ ] Git提交规范，提交信息清晰（至少3次提交）

### 加分项（+10分）

- [ ] 使用`@Builder.Default`为字段设置默认值
- [ ] 为实体类添加详细的JavaDoc注释
- [ ] 测试类中包含边界条件测试
- [ ] 在H2控制台中执行多表关联查询（如：查询用户及其角色和权限）

---

## 📦 提交要求

### 1. Git提交规范

每次提交必须遵循以下格式：
```
[type] brief description

示例：
[feat] 创建User实体类和Role实体类
[feat] 配置H2数据库和初始化脚本
[feat] 添加User实体类的单元测试
[fix] 修复Role实体类的addPermission方法逻辑
```

**提交类型**：
- `[feat]` - 新功能
- `[fix]` - Bug修复
- `[refactor]` - 重构
- `[test]` - 测试
- `[docs]` - 文档

### 2. 提交检查清单

- [ ] 代码已推送到Gitee远程仓库的`/backend`目录
- [ ] 至少有3次符合规范的Git提交
- [ ] 所有测试用例通过
- [ ] README.md中添加了项目说明和运行指南

### 3. README.md要求

在`/backend/README.md`中包含：
- 项目简介
- 技术栈（Spring Boot版本、依赖）
- 运行步骤
- H2控制台访问信息
- 测试账户信息（用户名/密码）

---

## 🧪 测试验证步骤

### 1. 启动应用

```bash
cd backend
./gradlew bootRun
```

**预期结果**：
- 控制台显示"Executed SQL script from class path resource [schema.sql]"
- 控制台显示"Executed SQL script from class path resource [data.sql]"
- 应用成功启动，监听8080端口

### 2. 访问H2控制台

1. 浏览器打开：http://localhost:8080/h2-console
2. 连接信息：
    - JDBC URL: `jdbc:h2:mem:rbacdb`
    - User Name: `sa`
    - Password: `123456`
3. 执行测试查询：

```sql
-- 查看所有用户
SELECT * FROM users;

-- 查看用户及其角色
SELECT u.username, r.name as role_name
FROM users u
LEFT JOIN user_role ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id;

-- 查看admin用户的所有权限
SELECT u.username, p.name as permission
FROM users u
JOIN user_role ur ON u.id = ur.user_id
JOIN role_permission rp ON ur.role_id = rp.role_id
JOIN permissions p ON rp.permission_id = p.id
WHERE u.username = 'admin';
```

### 3. 运行测试

```bash
./gradlew test
```

**预期结果**：所有测试通过

---

## 🐛 常见问题

### Q1: 应用启动失败，提示"找不到表"

**A**: 检查`application.yaml`中的配置：
```yaml
spring:
  sql:
    init:
      mode: always  # 必须设置为always
```

### Q2: Lombok注解不生效

**A**:
1. 确认IDE中安装了Lombok插件
2. 确认`build.gradle`中添加了注解处理器：
```gradle
annotationProcessor 'org.projectlombok:lombok'
```

### Q3: 密码字段序列化到JSON

**A**: 确保在password字段上添加了`@JsonIgnore`：
```java
@JsonIgnore
private String password;
```

---

## 📚 参考资源

- 本周课程文档：
    - [第2章：数据模型设计](./02-数据模型设计.md)
    - [第3章：数据库设计与配置](./03-数据库设计与配置.md)
    - [第4章：实体类设计](./04-实体类设计.md)
- [H2数据库官方文档](https://www.h2database.com/html/main.html)
- [Lombok特性指南](https://projectlombok.org/features/all)
- [Spring Boot官方文档](https://spring.io/projects/spring-boot)

---

## 🎯 评分标准

| 任务项 | 分值 | 评分细则 |
|--------|------|----------|
| 任务1：项目初始化 | 10分 | 结构规范(5分) + 配置正确(5分) |
| 任务2：数据库设计与配置 | 25分 | 表结构(10分) + 初始数据(10分) + 配置(5分) |
| 任务3：实体类设计 | 35分 | User类(15分) + Role类(10分) + Permission类(10分) |
| 任务4：枚举类设计 | 10分 | 两个枚举类各5分 |
| 任务5：单元测试 | 20分 | 测试覆盖全面(15分) + 测试通过(5分) |
| 加分项 | +10分 | 代码质量、注释、边界测试 |
| **总计** | **100+10分** | |

---

## 💡 学习建议

1. **循序渐进**：按照任务顺序逐步完成，不要跳步
2. **边做边测**：每完成一个任务就运行测试验证
3. **善用H2控制台**：通过控制台查看数据是否正确插入
4. **理解原理**：不仅要写出代码，还要理解RBAC模型的设计思想
5. **多看文档**：遇到问题先查看本周的三个课程文档

---

## 📌 下周预告

完成本周作业后，下周我们将学习：
- MyBatis数据访问层（Mapper接口和XML映射）
- Service业务层设计
- RESTful API接口开发

确保本周的基础打牢固，下周的学习会更顺利！

---

**祝学习顺利！有问题及时在课程群中提问。** 🎉
