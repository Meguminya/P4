package cn.edu.swu.rbac.mapper;

import cn.edu.swu.rbac.model.Role;

import org.junit.jupiter.api.Test;

import static org.springframework.test.util.AssertionErrors.assertEquals;
import static org.springframework.test.util.AssertionErrors.assertNotNull;

public class RoleMapperTest {
    @Test
    void testInsert(){
        Role role = Role.builder()
                .name("TEST_ROLE")
                .description("测试角色")
                .build();
        int result = roleMapper.insert(role);
        assertEquals(1,result,"插入应该返回1");
        assertNotNull(role.getId(), "自增ID应该被赋值");
    }
}
