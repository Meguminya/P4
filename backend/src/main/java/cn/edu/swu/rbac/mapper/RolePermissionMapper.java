package cn.edu.swu.rbac.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface RolePermissionMapper {

    @Insert("INSERT INTO role_permission (role_id, permission_id) VALUES (#{roleId}, #{permissionId})")
    int insert(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    @Delete("DELETE FROM role_permission WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);

    @Delete("DELETE FROM role_permission WHERE permission_id = #{permissionId}")
    int deleteByPermissionId(@Param("permissionId") Long permissionId);

    @Delete("DELETE FROM role_permission WHERE role_id = #{roleId} AND permission_id = #{permissionId}")
    int deleteByRoleAndPermission(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    int batchInsert(@Param("roleId") Long roleId, @Param("permissionIds") java.util.List<Long> permissionIds);
}
