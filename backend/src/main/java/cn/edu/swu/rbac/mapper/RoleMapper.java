package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Role;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoleMapper {

    @Insert("INSERT INTO roles (name, description) VALUES (#{name}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Role role);

    @Update("UPDATE roles SET name = #{name}, description = #{description} WHERE id = #{id}")
    int updateById(Role role);

    @Delete("DELETE FROM roles WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT id, name, description, created_at, updated_at FROM roles WHERE id = #{id}")
    Role selectById(@Param("id") Long id);

    @Select("SELECT id, name, description, created_at, updated_at FROM roles WHERE name = #{name}")
    Role selectByName(@Param("name") String name);

    @Select("SELECT id, name, description, created_at, updated_at FROM roles")
    List<Role> selectAll();
    
    @Select("SELECT r.id, r.name, r.description, r.created_at, r.updated_at FROM roles r INNER JOIN user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId}")
    List<Role> selectByUser(@Param("userId") Long userId);

    @Select("SELECT r.id, r.name, r.description, r.created_at, r.updated_at FROM roles r LEFT JOIN role_permission rp ON r.id = rp.role_id LEFT JOIN permissions p ON rp.permission_id = p.id WHERE r.id = #{id}")
    @Results({
        @Result(property = "permissions", column = "id",
            many = @Many(select = "cn.edu.swu.rbac.mapper.PermissionMapper.selectByRoleId"))
    })
    List<Role> selectWithPermissions(@Param("id") Long id);
}
