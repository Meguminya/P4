package cn.edu.swu.rbac.security.service;

import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {
    private Long id;
    private String username;
    private String password;
    private String email;
    private boolean enabled;
    private Set<Role> roles;
    private Set<Permission> permissions;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        Set<GrantedAuthority> authorities = new HashSet<>();
        //添加角色权限
        if (roles != null){
            Set<GrantedAuthority> roleAuthorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().replace("ROLE_", "")))
                    .collect(Collectors.toSet());
                    authorities.addAll(roleAuthorities);
        }
        //添加操作权限
        if (permissions != null){
            Set<GrantedAuthority> permissionAuthorities = permissions.stream()
                    .map(permission -> new SimpleGrantedAuthority(permission.getResource() + ":" + permission.getAction()))
                    .collect(Collectors.toSet());
                    authorities.addAll(permissionAuthorities);
        }
        return authorities;
    }

    /**
     * 获取密码
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * 获取用户名
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * 账户是否启用
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 静态工厂方法：从User实体构建CustomUserDetails
     *
     * 教学点：
     * - 从User实体转换为UserDetails
     * - 收集用户的所有权限
     */
    public static CustomUserDetails create(User user){
        //收集所有权限
        Set<Permission> allPermissions = new HashSet<>();
        if (user.getRoles() != null){
            user.getRoles().forEach(role -> {
                if (role.getPermissions() != null){
                    allPermissions.addAll(role.getPermissions());
                }
            });
        }

        return new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                user.getEnabled(),
                user.getRoles()
                ,allPermissions
        );
    }
}
