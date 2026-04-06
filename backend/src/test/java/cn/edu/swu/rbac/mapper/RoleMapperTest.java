package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.util.AssertionErrors.assertEquals;
import static org.springframework.test.util.AssertionErrors.assertNotNull;

@SpringBootTest
public class RoleMapperTest {
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Test
    void testInsert(){
        Role role = Role.builder()
                .name("TEST_ROLE")
                .description("测试角色")
                .build();
        int result = roleMapper.insert(role);
        assertEquals("插入应该返回 1", 1, result);
        assertNotNull("自增 ID 应该被赋值", role.getId());
    }
}
