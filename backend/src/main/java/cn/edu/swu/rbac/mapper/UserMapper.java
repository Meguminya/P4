package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO users (username, password, email, enabled) VALUES (#{username}, #{password}, #{email}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE users SET username = #{username}, email = #{email}, enabled = #{enabled}, updated_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateById(User user);

    @Delete("DELETE FROM users WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    @Select("SELECT * FROM users WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    @Select("SELECT * FROM users ORDER BY created_at DESC")
    List<User> selectAll();
    
    @Select("SELECT * FROM users WHERE email = #{email}")
    User selectByEmail(@Param("email") String email);

    @Select("SELECT u.id, u.username, u.password, u.email, u.enabled, u.created_at, u.updated_at, r.id AS role_id, r.name AS role_name, r.description AS role_description, r.created_at AS role_created_at, r.updated_at AS role_updated_at FROM users u LEFT JOIN user_role ur ON u.id = ur.user_id LEFT JOIN roles r ON ur.role_id = r.id WHERE u.id = #{id}")
    User selectWithRoles(@Param("id") Long id);

    List<User> selectByCondition(Map<String, Object> params);

    List<User> selectByPage(Map<String, Object> params);

    int countUsers(Map<String, Object> params);

    List<User> selectByIds(@Param("ids") List<Long> ids);
}