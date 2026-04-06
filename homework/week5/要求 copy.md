# 第5周作业：MyBatis数据访问层实现（填空式）

## 📌 作业说明

这是一个**测试驱动学习（TDD）**的填空式作业。代码框架已经搭建完成，但核心的 SQL 语句和 XML 配置被替换成了 `TODO` 注释。你需要：

1. 阅读 Mapper 接口中的 TODO 提示
2. 根据提示补充缺失的注解和 SQL 语句
3. 在 XML 文件中填写查询配置
4. 运行单元测试验证你的实现

**作业截止时间**：下周上课前（具体时间由教师确定）

**提交要求**：
1. 将完成的代码提交到 Git 仓库的 `feature/mybatis-mapper` 分支
2. 运行 `./gradlew test` 确保所有测试通过
3. 创建 Merge Request 到 `dev` 分支

---

## 🎯 作业特点

### ✨ 什么是填空式作业？

与传统的"从零开始编写"不同，本作业采用**填空式**设计：

- ✅ **保留框架**：所有的接口定义、方法签名、resultMap 都已写好
- ✅ **TODO 提示**：每个需要填写的位置都有详细的提示和参考示例
- ✅ **测试验证**：通过运行测试可以立即知道你的实现是否正确
- ✅ **渐进学习**：从简单到复杂，循序渐进地完成

### 🧪 如何使用测试驱动学习？

1. **先看测试**：阅读测试用例，了解期望的行为
2. **填写代码**：根据 TODO 提示填写 SQL 语句
3. **运行测试**：`./gradlew test` 验证实现
4. **修正错误**：如果测试失败，根据错误信息修正代码
5. **重复以上步骤**：直到所有测试通过

---

## 📝 任务清单

### 阶段一：完成 RoleMapper（20分）

**文件位置**：
- `src/main/java/cn/edu/swu/bookstore/mapper/RoleMapper.java`
- `src/main/resources/mapper/RoleMapper.xml`

**任务内容**：

#### 1.1 填写注解（10分）

在 `RoleMapper.java` 中，找到所有 `// TODO` 注释，添加对应的注解：

```java
// TODO: 添加 @Insert 注解
// TODO: 添加 @Options 注解
int insert(Role role);

// TODO: 添加 @Update 注解
int updateById(Role role);

// TODO: 添加 @Delete 注解
int deleteById(@Param("id") Long id);

// TODO: 添加 @Select 注解
Role selectById(@Param("id") Long id);

// TODO: 添加 @Select 注解
Role selectByName(@Param("name") String name);

// TODO: 添加 @Select 注解
List<Role> selectAll();
```

**提示**：
- 每个方法上方都有详细的注释说明应该写什么 SQL
- `insert` 方法需要 `@Options(useGeneratedKeys = true, keyProperty = "id")`
- SQL 语句使用 `#{参数名}` 占位符

#### 1.2 填写 XML 查询（10分）

在 `RoleMapper.xml` 中，找到 `<!-- TODO: 编写 SQL 查询语句 -->`，填写查询内容：

```xml
<select id="selectByUser" resultMap="BaseResultMap">
    <!-- TODO: 编写 SQL 查询语句 -->
</select>

<select id="selectWithPermissions" resultMap="RoleWithPermissionsResultMap">
    <!-- TODO: 编写 SQL 查询语句 -->
</select>
```

**提示**：
- 每个 TODO 上方都有详细的要求说明
- resultMap 已经定义好，直接使用即可
- 注意使用 `LEFT JOIN` 和列别名

---

### 阶段二：完成 PermissionMapper（15分）

**文件位置**：
- `src/main/java/cn/edu/swu/bookstore/mapper/PermissionMapper.java`
- `src/main/resources/mapper/PermissionMapper.xml`

**任务内容**：

#### 2.1 填写注解（5分）

在 `PermissionMapper.java` 中填写 `@Insert` 和 `@Select` 注解。

#### 2.2 填写 XML 查询（10分）

在 `PermissionMapper.xml` 中填写：
- `selectByUser`：三表关联查询（permissions → role_permission → roles → user_role）
- `selectByRole`：两表关联查询（permissions → role_permission）

---

### 阶段三：完成 UserMapper 动态SQL（30分）

**文件位置**：
- `src/main/java/cn/edu/swu/bookstore/mapper/UserMapper.java`
- `src/main/resources/mapper/UserMapper.xml`

**任务内容**：

#### 3.1 填写注解（5分）

在 `UserMapper.java` 中填写 `@Select` 注解。

#### 3.2 填写 XML 动态SQL（25分）

在 `UserMapper.xml` 中填写：

1. **selectWithRoles**（5分）
   - LEFT JOIN user_role 和 roles 表
   - 使用 `UserWithRolesResultMap` 映射结果

2. **selectByCondition**（8分）
   - 使用 `<where>` 和 `<if>` 标签
   - 支持动态条件：username、email、enabled
   - **不要使用 WHERE 1=1**

3. **selectByPage**（8分）
   - 结合 selectByCondition 的条件
   - 使用 `<choose>` 标签实现动态排序
   - 使用 LIMIT + OFFSET 实现分页

4. **countUsers**（2分）
   - 与 selectByPage 使用相同的 WHERE 条件

5. **selectByIds**（2分）
   - 使用 `<foreach>` 标签实现 IN 查询

---

### 阶段四：完成 UserRoleMapper（15分）

**文件位置**：
- `src/main/java/cn/edu/swu/bookstore/mapper/UserRoleMapper.java`
- `src/main/resources/mapper/UserRoleMapper.xml`

**任务内容**：

#### 4.1 填写注解（10分）

在 `UserRoleMapper.java` 中填写 `@Insert` 和 `@Delete` 注解。

#### 4.2 填写 XML 操作（5分）

在 `UserRoleMapper.xml` 中填写：
- `batchInsert`：使用 `<foreach>` 批量插入
- `deleteByUserAndRole`：删除特定关联

---

### 阶段五：验证测试（20分）

**运行测试**：

```bash
cd week_05/demo
./gradlew test --tests "*MapperTest"
```

**测试文件**：
- `src/test/java/cn/edu/swu/bookstore/mapper/RoleMapperTest.java`
- `src/test/java/cn/edu/swu/bookstore/mapper/PermissionMapperTest.java`
- `src/test/java/cn/edu/swu/bookstore/mapper/UserMapperDynamicTest.java`
- `src/test/java/cn/edu/swu/bookstore/mapper/UserRoleMapperTest.java`

**评分标准**：
- ✅ 所有测试通过：20分
- ⚠️ 部分测试失败：10-15分
- ❌ 大部分测试失败：0-5分

---

## 🚀 快速开始

### Step 1: 启动项目

```bash
cd week_05/demo
./gradlew bootRun
```

### Step 2: 查看测试

打开一个测试文件，例如 `RoleMapperTest.java`：

```java
@Test
void testInsert() {
    Role role = Role.builder()
            .name("TEST_ROLE")
            .description("测试角色")
            .build();
    int result = roleMapper.insert(role);
    assertEquals(1, result, "插入应该返回1");
    assertNotNull(role.getId(), "自增ID应该被赋值");
}
```

这个测试告诉我们：
- `insert` 方法应该返回 1（影响1行）
- 插入后，role 对象的 id 应该被赋值（自增主键）

### Step 3: 填写代码

根据测试要求，填写 `RoleMapper.java` 中的 insert 方法：

```java
@Insert("INSERT INTO roles (name, description) VALUES (#{name}, #{description})")
@Options(useGeneratedKeys = true, keyProperty = "id")
int insert(Role role);
```

### Step 4: 运行测试

```bash
./gradlew test --tests RoleMapperTest.testInsert
```

如果测试通过，继续下一个；如果失败，查看错误信息并修正。

---

## 📚 学习资源

### 教材章节

- **第5章：MyBatis数据访问层**（`05-MyBatis数据访问层.md`）
  - 5.3 创建Mapper接口
  - 5.4 XML映射文件
  - 5.5 动态SQL
  - 5.6 分页查询
  - 5.7 多表关联查询

### 关键知识点

#### 1. MyBatis 注解

| 注解 | 说明 | 示例 |
|------|------|------|
| `@Select` | 查询 | `@Select("SELECT * FROM users WHERE id = #{id}")` |
| `@Insert` | 插入 | `@Insert("INSERT INTO users (name) VALUES (#{name})")` |
| `@Update` | 更新 | `@Update("UPDATE users SET name = #{name} WHERE id = #{id}")` |
| `@Delete` | 删除 | `@Delete("DELETE FROM users WHERE id = #{id}")` |
| `@Options` | 选项 | `@Options(useGeneratedKeys = true, keyProperty = "id")` |
| `@Param` | 参数命名 | `@Param("userId") Long id` |

#### 2. 动态SQL标签

| 标签 | 说明 | 使用场景 |
|------|------|----------|
| `<if>` | 条件判断 | 动态 WHERE 条件 |
| `<where>` | 自动处理WHERE | 避免WHERE 1=1 |
| `<choose>` | 多选一 | 动态排序字段 |
| `<foreach>` | 循环 | IN 查询、批量插入 |
| `<collection>` | 集合映射 | 一对多关系 |

#### 3. #{} vs ${}

```java
// ✅ 推荐：#{} - 预编译参数，防SQL注入
@Select("SELECT * FROM users WHERE username = #{username}")
User select(String username);

// ⚠️ 谨慎：${} - 字符串替换，用于排序字段
@Select("SELECT * FROM users ORDER BY ${orderBy}")
List<User> selectAll(String orderBy);
```

---

## ✅ 提交检查清单

### 代码完成度（80分）

- [ ] **RoleMapper**（20分）
  - [ ] 所有注解填写完成（10分）
  - [ ] XML 查询填写完成（10分）

- [ ] **PermissionMapper**（15分）
  - [ ] 所有注解填写完成（5分）
  - [ ] XML 查询填写完成（10分）

- [ ] **UserMapper**（30分）
  - [ ] 注解填写完成（5分）
  - [ ] 动态SQL实现完成（25分）

- [ ] **UserRoleMapper**（15分）
  - [ ] 注解填写完成（10分）
  - [ ] XML 操作填写完成（5分）

### 测试验证（20分）

- [ ] RoleMapperTest 所有测试通过
- [ ] PermissionMapperTest 所有测试通过
- [ ] UserMapperDynamicTest 所有测试通过
- [ ] UserRoleMapperTest 所有测试通过

### Git 提交规范

- [ ] 创建了 `feature/mybatis-mapper` 分支
- [ ] 提交信息格式：`[feat] 完成MyBatis Mapper填空作业 - 姓名`
- [ ] 推送到远程仓库
- [ ] 创建了 Merge Request 到 `dev` 分支

---

## 📊 评分标准

| 评分项 | 分值 | 评分细则 |
|--------|------|----------|
| **RoleMapper** | 20分 | 注解10分 + XML查询10分 |
| **PermissionMapper** | 15分 | 注解5分 + XML查询10分 |
| **UserMapper** | 30分 | 注解5分 + 动态SQL25分 |
| **UserRoleMapper** | 15分 | 注解10分 + XML操作5分 |
| **测试验证** | 20分 | 全部通过20分，部分通过10-15分 |

**总分**：100分

**加分项**（可选，最多加10分）：
- 提前完成且代码质量高（+5分）
- 添加了额外的测试用例（+3分）
- 编写了详细的学习笔记（+2分）

---

## ❓ 常见问题

### Q1: 测试时报错 "Invalid bound statement"

**A**: 这表示 MyBatis 找不到对应的 SQL 映射。检查：
1. XML 文件中的 `id` 是否与接口方法名一致
2. XML 文件的 `namespace` 是否正确
3. XML 文件路径是否在 `resources/mapper/` 目录下

### Q2: 参数绑定错误 "Parameter 'xxx' not found"

**A**: 检查：
1. 参数名是否使用 `#{}` 包裹
2. 是否使用了 `@Param` 注解指定参数名
3. XML 中的参数名是否与接口定义一致

### Q3: 动态SQL不生效

**A**:
1. 检查 OGNL 表达式是否正确（`test="username != null"`）
2. 检查是否使用了 `<where>` 标签
3. 查看控制台的 SQL 日志，确认生成的 SQL 是否正确

### Q4: 测试数据库没有数据

**A**:
1. 确认 `src/main/resources/db/data.sql` 被执行
2. 查看测试类是否有 `@Transactional` 注解（测试后回滚）
3. 可以在测试中手动插入测试数据

### Q5: 如何查看生成的SQL？

**A**: 在 `application.yaml` 中配置：

```yaml
mybatis:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

---

## 🎯 学习目标检查

完成本作业后，你应该能够：

- [ ] ✅ 理解 MyBatis 的核心概念和工作原理
- [ ] ✅ 熟练使用 MyBatis 注解实现简单 CRUD
- [ ] ✅ 编写 XML 映射文件处理复杂查询
- [ ] ✅ 掌握动态 SQL 的使用（`<if>`, `<where>`, `<choose>`, `<foreach>`）
- [ ] ✅ 处理一对多和多对多关系映射
- [ ] ✅ 实现分页查询
- [ ] ✅ 通过单元测试验证代码正确性

---

## 💡 学习建议

1. **循序渐进**：按阶段一→阶段二→阶段三→阶段四的顺序完成
2. **边做边测**：每完成一个方法，立即运行对应的测试
3. **阅读教材**：遇到不懂的地方，查看第5章的相关内容
4. **查看日志**：观察控制台的 SQL 日志，理解 MyBatis 的工作原理
5. **结对编程**：可以和同学一起完成，互相讨论和学习
6. **及时提问**：遇到问题先查看"常见问题"，再向老师求助

---

## 🌟 作业模板

代码模板已经包含在你的项目仓库中：

```
week_05/demo/
├── src/main/java/cn/edu/swu/bookstore/mapper/
│   ├── RoleMapper.java          (包含TODO)
│   ├── PermissionMapper.java    (包含TODO)
│   ├── UserMapper.java          (包含TODO)
│   └── UserRoleMapper.java      (包含TODO)
├── src/main/resources/mapper/
│   ├── RoleMapper.xml           (包含TODO)
│   ├── PermissionMapper.xml     (包含TODO)
│   ├── UserMapper.xml           (包含TODO)
│   └── UserRoleMapper.xml       (包含TODO)
└── src/test/java/cn/edu/swu/bookstore/mapper/
    ├── RoleMapperTest.java      (完整)
    ├── PermissionMapperTest.java(完整)
    ├── UserMapperDynamicTest.java (完整)
    └── UserRoleMapperTest.java  (完整)
```

---

**祝你学习愉快！** 🎓

**记住**：这不仅仅是一个作业，更是你掌握 MyBatis 数据访问层的必经之路。认真完成每一项任务，你将收获满满！
