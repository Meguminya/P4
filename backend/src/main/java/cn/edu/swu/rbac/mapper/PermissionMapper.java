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

    List<Permission> selectByUser(@Param("userId") Long userId);

    List<Permission> selectByRole(@Param("roleId") Long roleId);
}
