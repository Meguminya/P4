package cn.edu.swu.rbac.security;


import cn.edu.swu.rbac.mapper.PermissionMapper;
import cn.edu.swu.rbac.mapper.UserMapper;
import cn.edu.swu.rbac.model.Permission;
import cn.edu.swu.rbac.model.Role;
import cn.edu.swu.rbac.model.User;
import cn.edu.swu.rbac.security.service.CustomUserDetails;
import cn.edu.swu.rbac.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PermissionMapper permissionMapper;

    private CustomUserDetailsService customUserDetailsService;

    @BeforeEach
    void setUp() {
        customUserDetailsService = new CustomUserDetailsService(userMapper, permissionMapper);
    }

    private User createMockUser(Long id, String username, String password, String... roleNames) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setEnabled(true);
        
        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            Role role = new Role();
            role.setId((long) roleName.hashCode());
            role.setName(roleName);
            role.setPermissions(new HashSet<>());
            roles.add(role);
        }
        user.setRoles(roles);
        return user;
    }

    @Test
    void testLoadUserByUsername_WithExistingUser_Success() {
        // Given
        User mockUser = createMockUser(1L, "admin", "encodedPassword", "ROLE_ADMIN", "ROLE_USER");
        when(userMapper.selectByUsername("admin")).thenReturn(mockUser);
        when(permissionMapper.selectByUser(1L)).thenReturn(Collections.emptyList());
        
        for (Role role : mockUser.getRoles()) {
            when(permissionMapper.selectByRole(role.getId())).thenReturn(Collections.emptyList());
        }

        // When
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("admin");

        // Then
        assertNotNull(userDetails);
        assertEquals("admin", userDetails.getUsername());
        assertEquals("encodedPassword", userDetails.getPassword());
        assertTrue(userDetails.isEnabled());

        Set<String> authorities = new HashSet<>();
        userDetails.getAuthorities().forEach(auth ->
                authorities.add(auth.getAuthority())
        );
        assertTrue(authorities.contains("ROLE_ADMIN"));
        assertTrue(authorities.contains("ROLE_USER"));
    }

    @Test
    void testLoadUserByUsername_WithNonExistingUser_ThrowsException() {
        // Given
        when(userMapper.selectByUsername("nonexistent")).thenReturn(null);

        // When & Then
        assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("nonexistent");
        });
    }

    @Test
    void testLoadUserByUsername_WithDisabledUser_ReturnsDisabledUser() {
        // Given
        User mockUser = createMockUser(1L, "disabledUser", "password", "ROLE_USER");
        mockUser.setEnabled(false);
        when(userMapper.selectByUsername("disabledUser")).thenReturn(mockUser);
        when(permissionMapper.selectByUser(1L)).thenReturn(Collections.emptyList());
        
        for (Role role : mockUser.getRoles()) {
            when(permissionMapper.selectByRole(role.getId())).thenReturn(Collections.emptyList());
        }

        // When
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("disabledUser");

        // Then
        assertNotNull(userDetails);
        assertFalse(userDetails.isEnabled());
    }

    @Test
    void testLoadUserByUsername_WithSingleRole_Success() {
        // Given
        User mockUser = createMockUser(1L, "regularUser", "password", "ROLE_USER");
        when(userMapper.selectByUsername("regularUser")).thenReturn(mockUser);
        when(permissionMapper.selectByUser(1L)).thenReturn(Collections.emptyList());
        
        for (Role role : mockUser.getRoles()) {
            when(permissionMapper.selectByRole(role.getId())).thenReturn(Collections.emptyList());
        }

        // When
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("regularUser");

        // Then
        assertNotNull(userDetails);
        assertEquals(1, userDetails.getAuthorities().size());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void testCustomUserDetails_GetAuthorities() {
        // Given
        User mockUser = createMockUser(1L, "admin", "password", "ROLE_ADMIN");
        when(userMapper.selectByUsername("admin")).thenReturn(mockUser);
        when(permissionMapper.selectByUser(1L)).thenReturn(Collections.emptyList());
        
        for (Role role : mockUser.getRoles()) {
            when(permissionMapper.selectByRole(role.getId())).thenReturn(Collections.emptyList());
        }

        // When
        CustomUserDetails userDetails = (CustomUserDetails) customUserDetailsService.loadUserByUsername("admin");

        // Then
        assertNotNull(userDetails);
        for (GrantedAuthority authority : userDetails.getAuthorities()) {
            assertNotNull(authority.getAuthority());
            assertTrue(authority.getAuthority().startsWith("ROLE_"));
        }
    }
}