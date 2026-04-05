# 第5章：MyBatis数据访问层

## 📚 学习目标

完成本章学习后，你将能够：

- ✅ 理解MyBatis的核心概念和工作原理
- ✅ 创建Mapper接口并使用注解实现CRUD
- ✅ 编写XML映射文件处理复杂查询
- ✅ 掌握动态SQL的使用
- ✅ 处理一对多和多对多关系映射
- ✅ 实现分页查询

## 🎯 5.1 MyBatis简介

### 5.1.1 什么是MyBatis？

**MyBatis**是一款优秀的**持久层框架**，它支持定制化SQL、存储过程以及高级映射。

```
┌────────────────────────────────────────────────────┐
│                Application Layer                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐ │
│  │ Controller  │→ │   Service   │→ │    Mapper   │ │
│  └─────────────┘  └─────────────┘  └─────────────┘ │
└────────────────────────────────────────────────────┘
                                                     ↓
┌────────────────────────────────────────────────────┐
│                  MyBatis Layer                     │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐ │
│  │   Mapper    │→ │     XML     │ →│    SQL      │ │
│  └─────────────┘  └─────────────┘  └─────────────┘ │
└────────────────────────────────────────────────────┘
                                                     ↓
┌─────────────────────────────────────────────────────┐
│                   Database Layer                    │
│              MySQL / H2 / PostgreSQL                │
└─────────────────────────────────────────────────────┘
```

### 5.1.2 MyBatis vs MyBatis-Plus

| 特性         | MyBatis | MyBatis-Plus |
| ---------- | ------- | ------------ |
| **基础CRUD** | 需要手写SQL | 自动提供         |
| **代码量**    | 较多      | 较少           |
| **灵活性**    | 完全控制SQL | 支持自定义SQL     |
| **学习曲线**   | 适中      | 较平缓          |
| **适用场景**   | 复杂查询为主  | 快速开发         |

**本项目选择**：使用原生MyBatis，便于学习SQL映射原理。

## 💻 5.2 项目配置

### 5.2.1 MyBatis配置

`src/main/resources/application.yaml`:

```yaml
# MyBatis配置
mybatis:
  # Mapper XML文件位置
  mapper-locations: classpath:mapper/*.xml
  # 实体类别名包路径
  type-aliases-package: cn.edu.swu.rbac.model
  configuration:
    # 驼峰命名转换（下划线转驼峰）
    map-underscore-to-camel-case: true
    # 启用MyBatis日志（SQL执行日志）
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

**配置说明**：

- `mapper-locations`: XML映射文件的位置
- `type-aliases-package`: 实体类包路径，XML中可以使用简单类名
- `map-underscore-to-camel-case`: 自动将数据库下划线命名转为驼峰命名

### 5.2.2 目录结构

```
src/main/
├── java/cn/edu/swu/rbac/
│   └── mapper/
│       ├── UserMapper.java          # Mapper接口
│       ├── RoleMapper.java
│       ├── PermissionMapper.java
│       ├── UserRoleMapper.java
│       └── RolePermissionMapper.java
└── resources/
    └── mapper/
        ├── UserMapper.xml           # XML映射文件
        ├── RoleMapper.xml
        ├── PermissionMapper.xml
        ├── UserRoleMapper.xml
        └── RolePermissionMapper.xml
```

## 📝 5.3 创建Mapper接口

### 5.3.1 UserMapper基础结构

创建 `src/main/java/cn/edu/swu/rbac/mapper/UserMapper.java`:

```java
package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 *
 * 教学点：
 * 1. @Mapper注解：标记为MyBatis Mapper接口
 * 2. 注解方式：简单CRUD使用注解
 * 3. XML方式：复杂查询使用XML
 */
@Mapper
public interface UserMapper {

    /**
     * 插入用户
     *
     * 教学点：
     * - @Insert: 插入注解
     * - #{属性名}: 参数占位符（预编译，防SQL注入）
     * - @Options: 配置选项
     *   - useGeneratedKeys: 使用数据库自动生成的主键
     *   - keyProperty: 主键属性名
     */
    @Insert("INSERT INTO users (username, password, email, enabled) " +
            "VALUES (#{username}, #{password}, #{email}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 根据ID更新用户
     */
    @Update("UPDATE users SET " +
            "username = #{username}, " +
            "email = #{email}, " +
            "enabled = #{enabled}, " +
            "updated_at = CURRENT_TIMESTAMP " +
            "WHERE id = #{id}")
    int updateById(User user);

    /**
     * 根据ID删除用户
     */
    @Delete("DELETE FROM users WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID查询用户
     */
    @Select("SELECT * FROM users WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    /**
     * 根据用户名查询用户（用于登录）
     */
    @Select("SELECT * FROM users WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    /**
     * 查询所有用户
     */
    @Select("SELECT * FROM users ORDER BY created_at DESC")
    List<User> selectAll();

    /**
     * 根据ID查询用户及其角色信息
     * 使用XML方式实现
     */
    User selectWithRoles(@Param("id") Long id);

    /**
     * 动态查询用户（带条件过滤）
     * 使用XML方式实现
     */
    List<User> selectByCondition(Map<String, Object> params);

    /**
     * 分页查询用户
     * 使用XML方式实现
     */
    List<User> selectByPage(Map<String, Object> params);

    /**
     * 统计用户数量（用于分页）
     */
    int countUsers(Map<String, Object> params);
}
```

### 5.3.2 注解说明

| 注解         | 说明           | 示例                                  |
| ---------- | ------------ | ----------------------------------- |
| `@Mapper`  | 标记为MyBatis接口 | `@Mapper`                           |
| `@Select`  | 查询注解         | `@Select("SELECT * FROM users")`    |
| `@Insert`  | 插入注解         | `@Insert("INSERT INTO users...")`   |
| `@Update`  | 更新注解         | `@Update("UPDATE users...")`        |
| `@Delete`  | 删除注解         | `@Delete("DELETE FROM users...")`   |
| `@Param`   | 参数命名         | `@Param("id") Long id`              |
| `@Options` | 配置选项         | `@Options(useGeneratedKeys = true)` |

### 5.3.3 #{} vs ${}

```java
// ✅ 推荐：#{} - 预编译参数，防SQL注入
@Select("SELECT * FROM users WHERE username = #{username}")
User selectByUsername(String username);

// ⚠️ 谨慎：${} - 直接字符串替换，有SQL注入风险
@Select("SELECT * FROM users ORDER BY ${orderBy}")
List<User> selectUsers(String orderBy);
```

**使用场景**：

- `#{}`: 99%的情况，WHERE条件、参数值
- `${}`: 动态表名、动态列名、ORDER BY子句

## 🗂️ 5.4 XML映射文件

### 5.4.1 UserMapper.xml基础结构

创建 `src/main/resources/mapper/UserMapper.xml`:

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">

<!--
namespace: 对应的Mapper接口全限定名
-->
<mapper namespace="cn.edu.swu.rbac.mapper.UserMapper">

    <!--
    resultMap: 结果映射
    教学点：定义数据库列到Java属性的映射关系
    -->
    <resultMap id="BaseResultMap" type="cn.edu.swu.rbac.model.User">
        <!-- id: 主键映射 -->
        <id column="id" property="id"/>
        <!-- result: 普通列映射 -->
        <result column="username" property="username"/>
        <result column="password" property="password"/>
        <result column="email" property="email"/>
        <result column="enabled" property="enabled"/>
        <result column="created_at" property="createdAt"/>
        <result column="updated_at" property="updatedAt"/>
    </resultMap>

    <!--
    UserWithRolesResultMap - 包含角色信息
    教学点：处理一对多关系（用户有多个角色）
    -->
    <resultMap id="UserWithRolesResultMap" type="cn.edu.swu.rbac.model.User"
               extends="BaseResultMap">
        <!--
        collection: 映射集合属性
        - property: Java实体类中的属性名
        - ofType: 集合元素的类型
        -->
        <collection property="roles" ofType="cn.edu.swu.rbac.model.Role">
            <id column="role_id" property="id"/>
            <result column="role_name" property="name"/>
            <result column="role_description" property="description"/>
            <result column="role_created_at" property="createdAt"/>
            <result column="role_updated_at" property="updatedAt"/>
        </collection>
    </resultMap>

    <!--
    查询用户及其角色信息
    教学点：
    1. LEFT JOIN处理多对多关系
    2. 列别名避免冲突
    3. resultMap自动映射对象关系
    -->
    <select id="selectWithRoles" resultMap="UserWithRolesResultMap">
        SELECT
            u.id,
            u.username,
            u.password,
            u.email,
            u.enabled,
            u.created_at,
            u.updated_at,
            r.id AS role_id,
            r.name AS role_name,
            r.description AS role_description,
            r.created_at AS role_created_at,
            r.updated_at AS role_updated_at
        FROM users u
        LEFT JOIN user_role ur ON u.id = ur.user_id
        LEFT JOIN roles r ON ur.role_id = r.id
        WHERE u.id = #{id}
    </select>

</mapper>
```

### 5.4.2 resultMap详解

**基础映射**：

```xml
<resultMap id="BaseResultMap" type="User">
    <id column="id" property="id"/>
    <result column="username" property="username"/>
    <result column="email" property="email"/>
</resultMap>
```

**关联映射（一对一）**：

```xml
<resultMap id="UserWithProfile" type="User">
    <!-- 基础属性 -->
    <id column="id" property="id"/>
    <result column="username" property="username"/>
    <!-- 一对一关联 -->
    <association property="profile" javaType="Profile">
        <id column="profile_id" property="id"/>
        <result column="avatar" property="avatar"/>
    </association>
</resultMap>
```

**关联映射（一对多）**：

```xml
<resultMap id="UserWithRoles" type="User">
    <id column="id" property="id"/>
    <result column="username" property="username"/>
    <!-- 一对多关联 -->
    <collection property="roles" ofType="Role">
        <id column="role_id" property="id"/>
        <result column="role_name" property="name"/>
    </collection>
</resultMap>
```

## 🔧 5.5 动态SQL

### 5.5.1 <if> 条件判断

```xml
<select id="selectByCondition" resultMap="BaseResultMap">
    SELECT * FROM users
    <where>
        <!-- 用户名模糊查询 -->
        <if test="username != null and username != ''">
            AND username LIKE CONCAT('%', #{username}, '%')
        </if>
        <!-- 邮箱模糊查询 -->
        <if test="email != null and email != ''">
            AND email LIKE CONCAT('%', #{email}, '%')
        </if>
        <!-- 账户状态 -->
        <if test="enabled != null">
            AND enabled = #{enabled}
        </if>
    </where>
    ORDER BY created_at DESC
</select>
```

**调用示例**：

```java
// 只传username
Map<String, Object> params = Map.of("username", "admin");
List<User> users = userMapper.selectByCondition(params);
// SQL: SELECT * FROM users WHERE username LIKE '%admin%'

// 传username和enabled
params = Map.of("username", "admin", "enabled", true);
// SQL: SELECT * FROM users WHERE username LIKE '%admin%' AND enabled = true
```

### 5.5.2 <where> 自动处理WHERE

```xml
<!-- ✅ 推荐：使用<where>自动处理 -->
<select id="selectByCondition" resultMap="BaseResultMap">
    SELECT * FROM users
    <where>
        <if test="username != null">
            AND username = #{username}
        </if>
        <if test="enabled != null">
            AND enabled = #{enabled}
        </if>
    </where>
</select>

<!-- ❌ 不推荐：手动写WHERE -->
<select id="selectByCondition" resultMap="BaseResultMap">
    SELECT * FROM users
    WHERE 1=1
    <if test="username != null">
        AND username = #{username}
    </if>
</select>
```

**<where>的优点**：

- 自动添加WHERE关键字
- 自动去除第一个AND/OR

### 5.5.3 <choose> 多条件选择

```xml
<select id="selectByCondition" resultMap="BaseResultMap">
    SELECT * FROM users
    <where>
        <!-- 按用户名或邮箱查询（二选一） -->
        <choose>
            <when test="username != null and username != ''">
                username = #{username}
            </when>
            <when test="email != null and email != ''">
                email = #{email}
            </when>
            <otherwise>
                1=1  <!-- 都不传则查询所有 -->
            </otherwise>
        </choose>
    </where>
</select>
```

### 5.5.4 <foreach> 循环

```xml
<!-- 批量插入 -->
<insert id="batchInsert">
    INSERT INTO user_role (user_id, role_id)
    VALUES
    <foreach collection="roleIds" item="roleId" separator=",">
        (#{userId}, #{roleId})
    </foreach>
</insert>

<!-- IN查询 -->
<select id="selectByIds" resultMap="BaseResultMap">
    SELECT * FROM users
    WHERE id IN
    <foreach collection="ids" item="id" open="(" separator="," close=")">
        #{id}
    </foreach>
</select>
```

**调用示例**：

```java
// IN查询
List<Long> ids = Arrays.asList(1L, 2L, 3L);
List<User> users = userMapper.selectByIds(ids);
// SQL: SELECT * FROM users WHERE id IN (1, 2, 3)
```

### 5.5.5 <set> 动态更新

```xml
<update id="updateByIdSelective">
    UPDATE users
    <set>
        <if test="username != null">
            username = #{username},
        </if>
        <if test="email != null">
            email = #{email},
        </if>
        <if test="enabled != null">
            enabled = #{enabled},
        </if>
        updated_at = CURRENT_TIMESTAMP
    </set>
    WHERE id = #{id}
</update>
```

## 📄 5.6 分页查询

### 5.6.1 基础分页实现

```xml
<select id="selectByPage" resultMap="BaseResultMap" parameterType="map">
    SELECT * FROM users
    <where>
        <if test="username != null and username != ''">
            AND username LIKE CONCAT('%', #{username}, '%')
        </if>
        <if test="enabled != null">
            AND enabled = #{enabled}
        </if>
    </where>

    <!-- 动态排序 -->
    <choose>
        <when test="orderBy != null and orderBy != ''">
            ORDER BY ${orderBy}
            <if test="orderDirection != null and orderDirection != ''">
                ${orderDirection}
            </if>
        </when>
        <otherwise>
            ORDER BY created_at DESC
        </otherwise>
    </choose>

    <!-- 分页 -->
    <if test="pageSize != null and offset != null">
        LIMIT #{pageSize} OFFSET #{offset}
    </if>
</select>

<!-- 统计总数 -->
<select id="countUsers" resultType="int" parameterType="map">
    SELECT COUNT(*) FROM users
    <where>
        <if test="username != null and username != ''">
            AND username LIKE CONCAT('%', #{username}, '%')
        </if>
        <if test="enabled != null">
            AND enabled = #{enabled}
        </if>
    </where>
</select>
```

### 5.6.2 分页查询调用

```java
@GetMapping
public ApiResponse<Map<String, Object>> getUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {
    // 构建分页参数
    Map<String, Object> params = new HashMap<>();
    params.put("offset", page * size);  // OFFSET从0开始
    params.put("pageSize", size);

    // 查询数据
    List<User> users = userMapper.selectByPage(params);

    // 查询总数
    int total = userMapper.countUsers(params);

    // 返回结果
    Map<String, Object> response = new HashMap<>();
    response.put("users", users);
    response.put("total", total);
    response.put("page", page);
    response.put("size", size);

    return ApiResponse.success(response);
}
```

**请求示例**：

```http
GET /api/users?page=0&size=10

响应：
{
  "success": true,
  "code": 200,
  "data": {
    "users": [...],
    "total": 50,
    "page": 0,
    "size": 10
  }
}
```

## 🔄 5.7 多表关联查询

### 5.7.1 多对多关系查询

**需求**：查询用户及其角色和权限

```xml
<!-- UserMapper.xml -->
<select id="selectWithRolesAndPermissions" resultMap="UserWithRolesAndPermissions">
    SELECT
        u.id,
        u.username,
        u.email,
        u.enabled,
        u.created_at,
        r.id AS role_id,
        r.name AS role_name,
        r.description AS role_description,
        p.id AS permission_id,
        p.name AS permission_name,
        p.resource AS permission_resource,
        p.action AS permission_action
    FROM users u
    LEFT JOIN user_role ur ON u.id = ur.user_id
    LEFT JOIN roles r ON ur.role_id = r.id
    LEFT JOIN role_permission rp ON r.id = rp.role_id
    LEFT JOIN permissions p ON rp.permission_id = p.id
    WHERE u.id = #{id}
</select>

<resultMap id="UserWithRolesAndPermissions" type="User" extends="BaseResultMap">
    <collection property="roles" ofType="Role">
        <id column="role_id" property="id"/>
        <result column="role_name" property="name"/>
        <result column="role_description" property="description"/>
        <collection property="permissions" ofType="Permission">
            <id column="permission_id" property="id"/>
            <result column="permission_name" property="name"/>
            <result column="permission_resource" property="resource"/>
            <result column="permission_action" property="action"/>
        </collection>
    </collection>
</resultMap>
```

### 5.7.2 N+1查询问题

**问题示例**：

```java
// ❌ N+1问题
List<User> users = userMapper.selectAll();
for (User user : users) {
    // 每个用户都会执行一次SQL查询角色
    List<Role> roles = roleMapper.selectByUser(user.getId());
    user.setRoles(roles);
}
// 总SQL数：1 + N次查询
```

**解决方案1：使用JOIN一次查询**（推荐）

```xml
<select id="selectAllWithRoles" resultMap="UserWithRolesResultMap">
    SELECT
        u.*,
        r.id AS role_id,
        r.name AS role_name
    FROM users u
    LEFT JOIN user_role ur ON u.id = ur.user_id
    LEFT JOIN roles r ON ur.role_id = r.id
</select>
```

**解决方案2：使用嵌套查询**

```xml
<resultMap id="UserWithRoles" type="User">
    <id column="id" property="id"/>
    <result column="username" property="username"/>
    <!--
    select: 触发另一次查询
    column: 传递给子查询的列
    -->
    <collection property="roles"
                column="id"
                select="cn.edu.swu.rbac.mapper.RoleMapper.selectByUser"/>
</resultMap>
```

## 📊 5.8 其他Mapper实现

### 5.8.1 RoleMapper

`src/main/java/cn/edu/swu/rbac/mapper/RoleMapper.java`:

```java
package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Role;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoleMapper {

    @Insert("INSERT INTO roles (name, description) VALUES (#{name}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Role role);

    @Update("UPDATE roles SET name = #{name}, description = #{description}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateById(Role role);

    @Delete("DELETE FROM roles WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT * FROM roles WHERE id = #{id}")
    Role selectById(@Param("id") Long id);

    @Select("SELECT * FROM roles WHERE name = #{name}")
    Role selectByName(@Param("name") String name);

    @Select("SELECT * FROM roles ORDER BY id")
    List<Role> selectAll();

    /**
     * 根据用户ID查询角色（XML实现）
     */
    List<Role> selectByUser(@Param("userId") Long userId);

    /**
     * 根据ID查询角色及其权限（XML实现）
     */
    Role selectWithPermissions(@Param("id") Long id);
}
```

### 5.8.2 PermissionMapper

`src/main/java/cn/edu/swu/rbac/mapper/PermissionMapper.java`:

```java
package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Permission;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PermissionMapper {

    @Insert("INSERT INTO permissions (name, resource, action, description) " +
            "VALUES (#{name}, #{resource}, #{action}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Permission permission);

    @Select("SELECT * FROM permissions WHERE id = #{id}")
    Permission selectById(@Param("id") Long id);

    @Select("SELECT * FROM permissions ORDER BY resource, action")
    List<Permission> selectAll();

    /**
     * 根据用户ID查询所有权限（通过角色）
     */
    List<Permission> selectByUser(@Param("userId") Long userId);

    /**
     * 根据角色ID查询权限
     */
    List<Permission> selectByRole(@Param("roleId") Long roleId);
}
```

### 5.8.3 UserRoleMapper（关联表）

`src/main/java/cn/edu/swu/rbac/mapper/UserRoleMapper.java`:

```java
package cn.edu.swu.rbac.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface UserRoleMapper {

    /**
     * 为用户分配角色
     */
    @Insert("INSERT INTO user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    int insert(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 删除用户的所有角色
     */
    @Delete("DELETE FROM user_role WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);

    /**
     * 删除角色的所有用户
     */
    @Delete("DELETE FROM user_role WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量插入（XML实现）
     */
    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);
}
```

## 🧪 5.9 测试Mapper

### 5.9.1 单元测试

`src/test/java/cn/edu/swu/rbac/mapper/UserMapperTest.java`:

```java
@SpringBootTest
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void testSelectById() {
        User user = userMapper.selectById(1L);
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
    }

    @Test
    void testSelectByUsername() {
        User user = userMapper.selectByUsername("admin");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
    }

    @Test
    void testInsert() {
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .enabled(true)
                .build();

        int result = userMapper.insert(user);
        assertEquals(1, result);
        assertNotNull(user.getId());  // 自增ID已赋值
    }

    @Test
    void testSelectWithRoles() {
        User user = userMapper.selectWithRoles(1L);
        assertNotNull(user);
        assertNotNull(user.getRoles());
        assertFalse(user.getRoles().isEmpty());
    }

    @Test
    void testSelectByPage() {
        Map<String, Object> params = new HashMap<>();
        params.put("offset", 0);
        params.put("pageSize", 10);

        List<User> users = userMapper.selectByPage(params);
        assertNotNull(users);
        assertTrue(users.size() <= 10);
    }
}
```

### 5.9.2 查看SQL日志

启动应用后，可以在控制台看到SQL执行日志：

```
==>  Preparing: SELECT * FROM users WHERE id = ?
==> Parameters: 1(Long)
<==    Columns: ID, USERNAME, PASSWORD, EMAIL, ENABLED, CREATED_AT, UPDATED_AT
<==        Row: 1, admin, $2a$10$..., admin@example.com, true, 2024-01-01, 2024-01-01
<==      Total: 1
```

## 🐛 5.10 常见问题

### Q1: Mapper接口找不到？

**A**: 检查以下几点：

1. **@Mapper注解**

```java
@Mapper  // 必须添加
public interface UserMapper { }
```

1. **包扫描配置**

```java
@SpringBootApplication
@MapperScan("cn.edu.swu.rbac.mapper")  // 添加Mapper扫描
public class Application { }
```

1. **XML文件namespace**

```xml
<!-- 必须与接口全限定名一致 -->
<mapper namespace="cn.edu.swu.rbac.mapper.UserMapper">
```

### Q2: 列名与属性名不匹配？

**A**: 使用resultMap或开启驼峰转换

**方案1：resultMap**

```xml
<resultMap id="BaseResultMap" type="User">
    <result column="user_name" property="username"/>
    <result column="email_address" property="email"/>
</resultMap>
```

**方案2：开启驼峰转换**

```yaml
mybatis:
  configuration:
    map-underscore-to-camel-case: true  # user_name → userName
```

### Q3: #{param} vs ${param} ？

**A**:

| 特性 | #{param} | ${param} |
| -- | -------- | -------- |
| 类型 | 预编译参数    | 字符串替换    |
| 安全 | ✅ 防SQL注入 | ❌ 有风险    |
| 使用 | 99%场景    | 动态表名/列名  |

```java
// ✅ 使用#{}（推荐）
@Select("SELECT * FROM users WHERE username = #{username}")
User select(String username);

// ⚠️ 使用${}（谨慎）
@Select("SELECT * FROM users ORDER BY ${orderBy}")
List<User> selectAll(String orderBy);
```

### Q4: 分页查询效率低？

**A**: 使用分页插件（PageHelper）

```gradle
implementation 'com.github.pagehelper:pagehelper-spring-boot-starter:2.1.0'
```

```java
PageHelper.startPage(pageNum, pageSize);
List<User> users = userMapper.selectAll();
PageInfo<User> pageInfo = new PageInfo<>(users);
```

## ✅ 5.11 验证清单

完成本章后，你应该能够：

- [ ] 创建Mapper接口并使用@Mapper注解
- [ ] 使用注解方式实现简单CRUD
- [ ] 编写XML映射文件处理复杂查询
- [ ] 使用resultMap映射对象关系
- [ ] 编写动态SQL（<if>, <where>, <choose>）
- [ ] 实现分页查询
- [ ] 处理一对多和多对多关系
- [ ] 编写Mapper单元测试

## 📚 5.12 扩展阅读

- [MyBatis官方文档](https://mybatis.org/mybatis-3/zh/sqlmap-xml.html)
- [MyBatis-Plus官方文档](https://baomidou.com/)
- [MyBatis最佳实践](https://github.com/mybatis)

## 🎯 5.13 小结

本章我们学习了：

1. ✅ MyBatis的核心概念
2. ✅ Mapper接口的创建和注解使用
3. ✅ XML映射文件的编写
4. ✅ 动态SQL的各种标签
5. ✅ 分页查询的实现
6. ✅ 多表关联查询

**下一步**: 学习 [第6章：Spring Security基础配置](./06-SpringSecurity基础配置.md)（待编写）
