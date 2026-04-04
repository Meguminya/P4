package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.*;


@Mapper
public class UserMapper {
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
    @Insert("INSERT INTO user (username, password, eamil, enabled)" + "VALUES (#{username}, #{password}, #{email}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

//    根据ID更新用户
    @Update("UPDATE user SET" +
            "username = #{username}, " +
            "eamil = #{email}, " +
            "update_at = CURRENT_TIMESTAMP" +
            "WHEER id = #{id}")
    int updateById(User user);

//    根据ID删除用户
    @Delete("DELETE FROM user WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
