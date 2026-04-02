package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public class UserMapper {
    @Insert("INSERT INTO user (username, password, eamil, enabled)" + "VALUES (#{username}, #{password}, #{email}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}
