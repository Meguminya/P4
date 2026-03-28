package cn.edu.swu.rbac;

import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTests {

    private User user;
    private Role adminRole;
    private Role userRole;
    private Permission userCreatePerm;
    private Permission userReadPerm;
    private Permission userUpdatePerm;

    @BeforeEach
    void setUp() {
        adminRole = Role.builder()
                .name("ROLE_ADMIN")
                .description("管理员角色")
                .build();

        userRole = Role.builder()
                .name("ROLE_USER")
                .description("普通用户角色")
                .build();

        userCreatePerm = Permission.builder()
                .name("user:create")
                .description("创建用户")
                .resource("user")
                .action("create")
                .build();

        userReadPerm = Permission.builder()
                .name("user:read")
                .description("读取用户")
                .resource("user")
                .action("read")
                .build();

        userUpdatePerm = Permission.builder()
                .name("user:update")
                .description("更新用户")
                .resource("user")
                .action("update")
                .build();

        user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .enabled(true)
                .build();
    }

    @Test
    void testUserBuilder() {
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertEquals("test@example.com", user.getEmail());
        assertTrue(user.getEnabled());
        assertNotNull(user.getRoles());
        assertTrue(user.getRoles().isEmpty());
    }

    @Test
    void testUserRoleManagement() {
        assertTrue(user.getRoles().isEmpty());

        boolean added1 = user.addRole(adminRole);
        assertTrue(added1);
        assertEquals(1, user.getRoles().size());
        assertTrue(user.hasRole("ROLE_ADMIN"));

        boolean added2 = user.addRole(adminRole);
        assertFalse(added2);
        assertEquals(1, user.getRoles().size());

        boolean added3 = user.addRole(userRole);
        assertTrue(added3);
        assertEquals(2, user.getRoles().size());
        assertTrue(user.hasRole("ROLE_USER"));
        assertTrue(user.hasRole("ROLE_ADMIN"));
    }

    @Test
    void testGetPermissions() {
        adminRole.addPermission(userCreatePerm);
        adminRole.addPermission(userReadPerm);

        userRole.addPermission(userReadPerm);
        userRole.addPermission(userUpdatePerm);

        user.addRole(adminRole);
        user.addRole(userRole);

        Set<Permission> permissions = user.getPermissions();
        assertNotNull(permissions);
        assertEquals(3, permissions.size());

        assertTrue(user.hasPermission("user:create"));
        assertTrue(user.hasPermission("user:read"));
        assertTrue(user.hasPermission("user:update"));
        assertFalse(user.hasPermission("user:delete"));
    }
}
