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

    List<Role> selectByUser(@Param("userId") Long userId);

    List<Role> selectWithPermissions();
}
