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
| **报告周次** | 第 5 周                                        |
| **报告日期** | 2026 年 4 月 7 日                                |
| **团队名称** | 健行无忧团队                                       |
| **项目主题** | 健行无忧 - 科学运动服务平台                              |
| **报告人姓名** | 姬子鹏                                          |
| **报告人学号** | 222022320082002                              |
| **报告人角色** | 组长                                           |
| **本周 Git 提交次数** | 12 次                                          |
| **本周代码行数** | 约 1600 行（可使用 Git 统计：`git diff --stat HEAD~1`） |

---

## 一、本周工作总结

### 1.1 完成的功能/任务

请列出本周完成的主要功能模块或任务，建议使用表格形式：

| 任务编号  | 任务描述      | 完成度  | 负责人 | 备注                         |
|-------|-----------|------|-----|----------------------------|
| T-5-1 | MyBatis 数据访问层实现 | 100% | 姬子鹏 | RoleMapper、PermissionMapper、UserMapper、UserRoleMapper |
| T-5-2 | MyBatis 注解与 XML 映射冲突修复 | 100% | 姬子鹏 | 解决了注解与 XML 同时存在导致的启动失败问题 |
| T-5-3 | 测试数据补充与修复 | 100% | 姬子鹏 | 补充 data.sql 中的权限数据到 13 个 |
| T-5-4 | 数据库初始化配置优化 | 100% | 姬子鹏 | 完善 application.yml 中的 schema/data 配置 |
| T-5-5 | 单元测试编写与调试 | 100%  | 姬子鹏 | 4 个 Mapper 测试类，覆盖所有功能 |
| T-5-6 | IDEA 项目配置修复 | 100% | 姬子鹏 | 解决 .idea 目录被 Git 追踪的问题 |

**完成度说明**：
- `100%`：已完成并测试通过
- `80%`：基本完成，有细节待优化
- `50%`：完成一半，仍在开发中
- `20%`：刚起步，遇到问题较多

---

### 1.2 技术实现要点

#### 功能 1：[MyBatis 数据访问层实现]

**实现思路**：
- 使用 MyBatis 注解实现简单 CRUD（Insert、Update、Delete、SelectById 等）
- 使用 XML 映射文件处理复杂查询和动态 SQL
- 实现多表关联查询（用户-角色-权限）
- 实现分页查询和批量操作

**关键代码片段**：
```java
// RoleMapper.java - 使用注解实现简单 CRUD
@Insert("INSERT INTO roles (name, description) VALUES (#{name}, #{description})")
@Options(useGeneratedKeys = true, keyProperty = "id")
int insert(Role role);

@Select("SELECT r.id, r.name, r.description, r.created_at, r.updated_at FROM roles r INNER JOIN user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId}")
List<Role> selectByUser(@Param("userId") Long userId);
```

```xml
<!-- UserMapper.xml - 使用 XML 实现动态 SQL -->
<select id="selectByCondition" resultMap="BaseResultMap" parameterType="map">
    SELECT * FROM users
    <where>
        <if test="username != null and username != ''">
            AND username LIKE CONCAT('%', #{username}, '%')
        </if>
        <if test="email != null and email != ''">
            AND email LIKE CONCAT('%', #{email}, '%')
        </if>
        <if test="enabled != null">
            AND enabled = #{enabled}
        </if>
    </where>
    ORDER BY created_at DESC
</select>
```

**遇到的难点及解决**：
- 难点：MyBatis 注解 SQL 和 XML SQL 同时存在导致启动失败，报错 "Failed to parse mapping resource"
- 解决方案：统一规范，简单 CRUD 用注解，复杂查询用 XML，删除 XML 中与注解冲突的定义

---

#### 功能 2：[动态 SQL 与分页查询]

**实现思路**：
- 使用 `<where>` 和 `<if>` 标签实现动态条件查询
- 使用 `<choose>`、`<when>`、`<otherwise>` 实现动态排序
- 使用 `<foreach>` 实现批量插入和 IN 查询
- 使用 LIMIT + OFFSET 实现分页

**关键代码片段**：
```xml
<!-- 分页查询 -->
<select id="selectByPage" resultMap="BaseResultMap" parameterType="map">
    SELECT * FROM users
    <where>
        <if test="username != null and username != ''">
            AND username LIKE CONCAT('%', #{username}, '%')
        </if>
        <if test="email != null and email != ''">
            AND email LIKE CONCAT('%', #{email}, '%')
        </if>
        <if test="enabled != null">
            AND enabled = #{enabled}
        </if>
    </where>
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
    <if test="pageSize != null and offset != null">
        LIMIT #{pageSize} OFFSET #{offset}
    </if>
</select>
```

**遇到的难点及解决**：
- 难点：排序字段使用 `#{}` 无法生效，必须使用 `${}`，但要注意 SQL 注入风险
- 解决方案：排序字段从白名单中选择，业务层校验，数据层使用 `${}`

---

#### 功能 3：[单元测试编写与调试]

**实现思路**：
- 使用 `@SpringBootTest` 集成测试
- 使用 `@Transactional` 测试后自动回滚
- 覆盖所有 Mapper 方法的测试用例
- 验证多表关联查询、动态 SQL、分页等功能

**关键代码片段**：
```java
@SpringBootTest
@Transactional
class PermissionMapperTest {

    @Autowired
    private PermissionMapper permissionMapper;

    @Test
    void testSelectByRole() {
        // 测试：查询角色ID=1（ROLE_ADMIN）的所有权限
        List<Permission> permissions = permissionMapper.selectByRole(1L);
        assertNotNull(permissions, "权限列表不能为null");
        assertTrue(permissions.size() >= 13, "ROLE_ADMIN应该有至少13个权限");
        
        // 验证权限覆盖范围
        boolean hasUserCreate = permissions.stream()
                .anyMatch(p -> "user:create".equals(p.getName()));
        assertTrue(hasUserCreate, "应该有user:create权限");
    }
}
```

**遇到的难点及解决**：
- 难点：测试时 data.sql 没有被加载，所有查询返回 0 条记录
- 解决方案：在 application.yml 中明确指定 schema-locations 和 data-locations，并清理 build 缓存

---

## 二、技术收获与学习心得

### 2.1 本周学到的技术知识点

1. **[MyBatis 注解与 XML]**：
   - 学习场景：RBAC 数据访问层实现
   - 掌握程度：☑️ 基本掌握
   - 学习心得：MyBatis 既可以用注解，也可以用 XML。简单 CRUD 用注解很方便，复杂查询和动态 SQL 还是用 XML 更灵活。关键是不能同时用注解和 XML 定义同一个方法，否则会冲突。

2. **[MyBatis 动态 SQL]**：
   - 学习场景：用户条件查询、分页查询
   - 掌握程度：☑️ 基本掌握
   - 学习心得：`<where>`、`<if>`、`<choose>`、`<foreach>` 这些标签真的很强大。特别是 `<where>` 可以自动处理多余的 AND/OR，不用写 WHERE 1=1 了。

3. **[数据库初始化]**：
   - 学习场景：H2 内存数据库 schema.sql 和 data.sql
   - 掌握程度：☑️ 了解
   - 学习心得：Spring Boot 的 sql.init 配置很重要，需要明确指定 schema-locations 和 data-locations，否则测试时数据可能不会被加载。

4. **[Git 项目配置管理]**：
   - 学习场景：解决 .idea 目录被 Git 追踪的问题
   - 掌握程度：☑️ 了解
   - 学习心得：.gitignore 只对从未被追踪过的文件生效。如果文件已经被 Git 追踪了，需要用 git rm --cached 从缓存中移除。

---

### 2.2 代码质量改进

本周在代码规范、重构、优化方面做了哪些工作？

- [编码规范] 统一 MyBatis 映射规则：简单 CRUD 用注解，复杂查询用 XML
- [文件规范] 删除 XML 中与注解冲突的 SQL 定义
- [.gitignore] 完善 .gitignore，确保 .idea、build/ 等目录不被追踪
- [代码重构] 补充 data.sql 中的测试数据，从 8 个权限扩展到 13 个
- [测试覆盖] 编写 4 个 Mapper 测试类，覆盖所有核心功能

**具体说明**：
- 解决了 MyBatis 映射冲突问题，避免了启动失败
- 完善了测试数据，确保单元测试能正常运行
- 优化了数据库初始化配置，确保 schema.sql 和 data.sql 被正确加载

---

## 三、遇到的问题与解决方案

### 3.1 技术问题记录

| 问题编号  | 问题描述         | 影响范围   | 解决状态 | 解决方案                         | 参考链接 |
|-------|--------------|--------|---|------------------------------|--|
| P-5-1 | MyBatis 注解与 XML 同时存在导致启动失败 | 整个项目启动 | ✅ 已解决 | 删除 XML 中与注解冲突的定义 |  |
| P-5-2 | 测试时 data.sql 未被加载，所有查询返回 0 | 单元测试 | ✅ 已解决 | 在 application.yml 中明确指定 schema/data 位置 |  |
| P-5-3 | .idea 目录被 Git 追踪 | 仓库管理 | ✅ 已解决 | 使用 git rm --cached 从缓存移除 |  |
| P-5-4 | build 目录有旧缓存导致测试数据不更新 | 测试结果 | ✅ 已解决 | 使用 ./gradlew clean 清理缓存 |  |
| P-5-5 | 权限测试数据不足（只有 8 个） | 单元测试失败 | ✅ 已解决 | 补充 data.sql 到 13 个权限 |  |

**解决状态说明**：
- ✅ 已解决：问题已完全解决
- ⏳ 进行中：正在解决，尚未完成
- ❌ 未解决：暂时搁置，需要后续处理
- ❓ 待确认：**需要请教老师或查阅资料

---

### 3.2 典型问题深度分析

**问题描述**：MyBatis 注解 SQL 和 XML SQL 同时存在导致启动失败

**问题分析**：
- Mapper 接口中的方法同时使用了 `@Select`/`@Insert` 等注解，又在 XML 中定义了同名的 SQL
- MyBatis 解析时不知道应该使用哪一个，导致报错 "Failed to parse mapping resource"
- 所有 4 个 Mapper 都存在这个问题

**解决过程**：
1. 尝试 1：删除 XML 文件（结果：不行，因为动态 SQL 必须用 XML）
2. 尝试 2：删除接口注解（结果：简单 CRUD 用 XML 太繁琐）
3. 最终方案：统一规范，简单 CRUD 用注解，复杂查询用 XML，删除 XML 中与注解冲突的定义

**经验总结**：
- MyBatis 中一个方法只能有一种 SQL 来源，不能同时用注解和 XML
- 简单的单表 CRUD 适合用注解，代码简洁
- 多表关联、动态 SQL 适合用 XML，更灵活易维护
- 统一规范很重要，避免后期维护混乱

---

## 四、下周工作计划

### 4.1 计划完成的任务

| 任务编号  | 任务描述           | 预计完成度 | 负责人 | 优先级 |
|-------|----------------|-------|-----|-----|
| T-6-1 | Service 业务层设计 | 100%  | 姬子鹏 | 高   |
| T-6-2 | RESTful API 接口开发 | 100%   | 姬子鹏 | 高   |
| T-6-3 | 用户认证与授权功能 | 80%   | 姬子鹏 | 高   |
| T-6-4 | 完善 Docker 挂载卷配置 | 100%  | 姬子鹏 | 中   |
| T-6-5 | 编写 README.md 项目文档 | 100%  | 姬子鹏 | 中   |

**优先级说明**：
- 高：核心功能，必须完成
- 中：重要功能，尽量完成
- 低：锦上添花，可适当延后

---

### 4.2 需要提前准备的知识/技术

为了完成下周的任务，需要学习哪些内容？

1. **[Service 业务层设计]**：
   - 学习资源：https://gitee.com/huluspace/javaweb4learning
   - 学习重点：Service 层职责、事务管理、依赖注入

2. **[RESTful API 接口开发]**：
   - 学习资源：[RESTful API 设计最佳实践](https://zhuanlan.zhihu.com/p/61829312)
   - 学习重点：HTTP 方法、状态码、资源命名规范

3. **[Spring Security 基础]**：
   - 学习资源：[Spring Security 官方文档](https://spring.io/projects/spring-security)
   - 学习重点：认证、授权、JWT 令牌

4. **[Docker 挂载卷高级用法]**：
   - 学习资源：[Docker 官方文档](https://docs.docker.com/)
   - 学习重点：volumes 配置、热更新、网络

---

## 五、个人贡献声明（重要）

### 5.1 本周个人工作量统计

| 工作类型 | 具体内容                 | 工作量估计（小时）   |
|---------|----------------------|-------------|
| 需求分析 | 分析 MyBatis 数据访问层需求 | 1.0h        |
| 数据层开发 | RoleMapper、PermissionMapper、UserMapper、UserRoleMapper | 5.0h        |
| 动态 SQL 实现 | selectByCondition、selectByPage、countUsers、selectByIds | 3.0h        |
| 问题调试 | 解决 MyBatis 映射冲突、数据加载失败等问题 | 4.0h        |
| 单元测试 | 4 个 Mapper 测试类编写与调试 | 3.5h        |
| 文档编写 | 周报编写 | 1.5h        |
| Git 管理 | 12 次规范提交、分支管理 | 1.0h        |
| 其他 | 查阅文档、AI 辅助学习 | 3.0h        |
| **合计** |                      | **20.0 小时** |

---

### 5.2 本周个人贡献亮点

请列出 1-3 个你认为自己本周做得最好的地方：

1. **问题定位能力强**：遇到 MyBatis 启动失败时，能快速定位到是注解与 XML 冲突的问题，并且通过规范划分（简单用注解，复杂用 XML）彻底解决了问题。

2. **测试覆盖全面**：编写了 4 个完整的 Mapper 测试类，覆盖了所有核心功能，包括多表关联查询、动态 SQL、分页查询等。

3. **数据准备充分**：发现 data.sql 中权限数据不足（只有 8 个），及时补充到 13 个，确保了测试能正常通过。

---

### 5.3 本周自我评价

| 评价维度 | 自我评分（1-5 分） | 说明                    |
|---------|------------|-----------------------|
| 代码质量 | 4.5 分        | 所有测试通过，代码规范，MyBatis 映射统一 |
| 工作效率 | 4.0 分        | 调试问题花了不少时间，但最终都解决了 |
| 团队协作 | 5.0 分        | 单人开发，进度可控 |
| 学习能力 | 5.0 分        | 快速掌握 MyBatis 注解和动态 SQL 的用法 |
| 文档规范 | 4.0 分        | Git 提交规范，周报及时完成 |
| **综合评分** | **4.5 分**  | 整体表现良好，有进步空间 |

**改进计划**：
1. 下周尽快完善 README.md 文档，添加项目说明和运行指南
2. 保持每天写代码的手感，不能三天打鱼两天晒网
3. 继续深入学习 Spring Security，掌握用户认证和授权
4. 尽快完成 Service 层和 RESTful API 的开发

---

## 六、团队协作评价（仅组长填写）

### 6.1 本周团队整体进展

**团队目标完成情况**：目前单人开发
- 本周计划完成任务数：6 个
- 实际完成任务数：6 个
- 完成率：100%

**团队协作状态**：
- 个人独立开发，进度可控

**存在问题与改进措施**：
- 问题：
- 改进：

---

### 6.2 团队成员贡献评价

| 成员姓名 | 本周贡献 | 主要工作内容 | 协作态度 | 评分（1-5 分） |
|------|-----|--------|----|----------|
| 姬子鹏  | 高 | 完成 MyBatis 数据访问层全部功能 | 优秀 | 4.5      |

**本周最佳贡献者**：姬子鹏

**需要改进的成员**：姬子鹏（保持开发手感，持续学习）

---

## 七、对课程/老师的建议

### 7.1 本周课程内容反馈

| 评价维度 | 评分（1-5 分） | 说明 |
|---------|----------|------|
| 课程内容难度 | 4 分     | 难度适中，需要花时间理解动态 SQL |
| 课程内容实用性 | 5 分    | 非常实用，直接应用到项目中 |
| 课堂教学效果 | 5 分    | 讲解清晰，案例丰富 |
| 作业设计要求 | 5 分    | 填空式作业设计很好，循序渐进 |

**建议**：
课程非常实用，这种填空式的作业设计真的很棒！保留框架，只填核心部分，既能快速上手，又能学到东西。希望能继续保持这种项目驱动的教学方式。

---

### 7.2 需要老师帮助的问题

1. **Spring Security 最佳实践**：下周要开始用户认证和授权了，想知道 RBAC 权限系统和 Spring Security 结合的最佳实践是什么？

2. **Service 层设计规范**：Service 层应该承担哪些职责？和 Mapper 层、Controller 层的边界怎么划分？有没有推荐的设计模式？

---

## 附录：参考资料

列出本周参考的重要技术文档、教程、博客等：

1. [MyBatis 官方文档](https://mybatis.org/mybatis-3/zh/index.html)
2. [Spring Boot 官方文档 - 数据访问](https://spring.io/guides/gs/accessing-data-mysql/)
3. [MyBatis 动态 SQL 指南](https://mybatis.org/mybatis-3/zh/dynamic-sql.html)
4. [JUnit 5 用户指南](https://junit.org/junit5/docs/current/user-guide/)
5. [H2 数据库官方文档](https://www.h2database.com/html/main.html)
6. [Docker 官方文档](https://docs.docker.com/)
7. [阿里巴巴 Java 开发手册](https://github.com/alibaba/p3c)
8. [AI 辅助编程工具](https://www.doubao.com/chat/)
9. [DeepSeek AI](https://chat.deepseek.com/)
10. [Trae IDE](https://trae.ai/)

---

**报告人签名**：姬子鹏

**提交日期**：2026 年 4 月 7 日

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

**评定日期**：YYYY 年 MM 月 DD 日