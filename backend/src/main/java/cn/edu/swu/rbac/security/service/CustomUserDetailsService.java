package cn.edu.swu.rbac.security.service;

import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService{
    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        log.debug("Loading user details from username: {}", username);
        //从数据库中查询用户(包括角色信息)
        User user = userMapper.selectByUsername(username);
        //检查用户是否存在
        if (user == null){
            log.error("user not found:{}", username);
            throw new UsernameNotFoundException("user not found:" + username);
        }
        //加载用户的所有权限
        Set<Permission> permissions = new HashSet<>();

        if (user.getRoles() != null && !user.getRoles().isEmpty()){
            //从DB中加载角色的所有权限
            permissions.addAll(permissionMapper.selectByUser(user.getId()));
            //为角色设置权限
            for (Role role : user.getRoles()){
                if (role.getPermissions() == null){
                    role.setPermissions(new HashSet<>());
                }
                //筛选出属于此角色的权限
                List<Permission> rolePermissions = permissionMapper.selectByRole(role.getId());
                role.getPermissions().addAll(rolePermissions);
            }
        }
        System.out.println("------------------------");
        System.out.println(user.getPassword());

        //构建UserDetails对象
        return CustomUserDetails.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .email(user.getEmail())
                .enabled(user.getEnabled())
                .roles(user.getRoles())
                .permissions(permissions)
                .build();
    }
}
