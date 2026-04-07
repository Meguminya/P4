package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Permission;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PermissionMapper {

    @Insert("INSERT INTO permissions (name, resource, action, description) VALUES (#{name}, #{resource}, #{action}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Permission permission);

    @Select("SELECT * FROM permissions WHERE id = #{id}")
    Permission selectById(@Param("id") Long id);

    @Select("SELECT * FROM permissions ORDER BY resource, action")
    List<Permission> selectAll();

    @Select("SELECT p.id, p.name, p.description, p.resource, p.action, p.created_at, p.updated_at FROM permissions p INNER JOIN role_permission rp ON p.id = rp.permission_id INNER JOIN roles r ON rp.role_id = r.id INNER JOIN user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId}")
    List<Permission> selectByUser(@Param("userId") Long userId);

    @Select("SELECT p.id, p.name, p.description, p.resource, p.action, p.created_at, p.updated_at FROM permissions p INNER JOIN role_permission rp ON p.id = rp.permission_id WHERE rp.role_id = #{roleId}")
    List<Permission> selectByRole(@Param("roleId") Long roleId);

    @Select("SELECT p.id, p.name, p.description, p.resource, p.action, p.created_at, p.updated_at FROM permissions p INNER JOIN role_permission rp ON p.id = rp.permission_id WHERE rp.role_id = #{roleId}")
    List<Permission> selectByRoleId(@Param("roleId") Long roleId);
}
