package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void testSelectById() {
        User user = userMapper.selectById(1L);
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
    }

    @Test
    void testSelectByUsername() {
        User user = userMapper.selectByUsername("admin");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
    }

    @Test
    void testInsert() {
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .enabled(true)
                .build();

        int result = userMapper.insert(user);
        assertEquals(1, result);
        assertNotNull(user.getId());  // 自增ID已赋值
    }

    @Test
    void testSelectWithRoles() {
        User user = userMapper.selectWithRoles(1L);
        assertNotNull(user);
        assertNotNull(user.getRoles());
        assertFalse(user.getRoles().isEmpty());
    }

    @Test
    void testSelectByPage() {
        Map<String, Object> params = new HashMap<>();
        params.put("offset", 0);
        params.put("pageSize", 10);

        List<User> users = userMapper.selectByPage(params);
        assertNotNull(users);
        assertTrue(users.size() <= 10);
    }
}
