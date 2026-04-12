package cn.edu.swu.rbac.api.users.service;

import cn.edu.swu.rbac.api.roles.dto.response.RoleResponse;
import cn.edu.swu.rbac.api.users.dto.response.PageResult;
import cn.edu.swu.rbac.api.users.dto.response.UserResponse;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
    private final UserMapper userMapper;

    @Override
    public PageResult<UserResponse> getUsers(int page, int size,
            String username, String email, Boolean enable) {

        if (size > 100) size = 100;
        if (size< 1) size = 10;
        /**
         * 【构建查询参数】
         * 将前端传来的参数转换为 MyBatis 能识别的 Map 格式
         * 为什么用 Map？
         * - UserMapper.selectByPage() 方法接收 Map<String, Object> 参数
         * - Map 可以动态添加条件（可选参数）
         */
        Map<String, Object> params = new HashMap<>();

        params.put("offset", page * size);
        params.put("pageSize", size);

        if (username != null && !username.isEmpty()) params.put("username", username);
        if (email != null && !email.isEmpty()) params.put("email", email);
        if (enable != null) params.put("enabled", enable);
        /**
         * 【执行数据库查询】
         *
         * selectByPage(params) 会执行类似这样的 SQL：
         * SELECT * FROM users
         * WHERE username LIKE '%admin%'  -- 如果传了 username 参数
         *   AND email LIKE '%@swu.edu.cn' -- 如果传了 email 参数
         *   AND enable = true            -- 如果传了 enable 参数
         * ORDER BY created_at DESC
         * LIMIT 10 OFFSET 0               -- 分页
         */
        List<User> users = userMapper.selectByPage(params);
        /**
         * 【查询总记录数】
         *
         * countUsers(params) 会执行类似这样的 SQL：
         * SELECT COUNT(*) FROM users
         * WHERE username LIKE '%admin%'  -- 条件和上面一致
         *   AND email LIKE '%@swu.edu.cn'
         *   AND enabled = true
         *
         * 为什么要查总数？
         * - 前端需要知道总共有多少条数据，才能显示分页控件
         * - 例如：共 100 条，每页 10 条 → 共 10 页
         */
        int total = userMapper.countUsers(params);


        return PageResult.<UserResponse>builder()
                .content(users.stream().map(this::converBasic).collect(Collectors.toList()))
                .totalElements(total)
                .totalPages((int) Math.ceil((double) total/size))
                .currentPages(page)
                .pageSize(size)
                .build();
    }

    @Override
    public UserResponse getUserById(Long id){
        User user = userMapper.selectWithRoles(id);
        if (user == null){
            throw new IllegalArgumentException("用户不存在");
        }
        return convertWithRoles(user);
    }

    @Override
    public void deleteUser(Long id){
        if (userMapper.selectById(id) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        userMapper.deleteById(id);
    }

    private UserResponse converBasic(User u){
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .enabled(u.getEnabled())
                .createdAt(u.getCreatedAt())
                .build();
    }
    private UserResponse convertWithRoles(User user){
        UserResponse response = converBasic(user);
        // 判断 user.getRoles() 是否为 null
        // - 如果不为 null：使用 Stream 将每个 Role 转换为 RoleResponse
        // - 如果为 null：返回空列表（避免前端收到 null 导致错误）
        List<RoleResponse> roles = user.getRoles() != null
                ? user.getRoles().stream()
                .map(r -> RoleResponse.builder()
                        .id(r.getId())
                        .name(r.getName())
                        .description(r.getDescription())
                        .build())
                .collect(Collectors.toList())
                : Collections.emptyList();
        response.setRoles(roles);
        return response;
    }
    @Override
public void updateUser(Long id, String username, String email, Boolean enabled){
    // 检查用户是否存在
    User existingUser = userMapper.selectById(id);
    if (existingUser == null){
        throw new IllegalArgumentException("用户不存在");
    }
    
    // 检查用户名是否被其他用户占用
    if (username != null && !username.isEmpty()){
        User userByName = userMapper.selectByUsername(username);
        if (userByName != null && !userByName.getId().equals(id)){
            throw new IllegalArgumentException("用户名已存在");
        }
        existingUser.setUsername(username);
    }
    
    // 检查邮箱是否被其他用户占用
    if (email != null && !email.isEmpty()){
        // 需要添加 selectByEmail 方法，暂时跳过邮箱唯一性检查
        existingUser.setEmail(email);
    }
    
    // 更新启用状态
    if (enabled != null){
        existingUser.setEnabled(enabled);
    }
    
    // 执行更新
    userMapper.updateById(existingUser);
}

}