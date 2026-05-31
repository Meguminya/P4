package cn.edu.swu.je.controller;

import cn.edu.swu.je.api.admin.service.AdminService;
import cn.edu.swu.je.mapper.OrderMapper;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("管理后台服务单元测试")
class AdminServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private TaskMapper taskMapper;
    @Mock
    private OrderMapper orderMapper;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(userMapper, taskMapper, orderMapper);
    }

    @Test
    @DisplayName("统计应返回用户、任务、订单数量")
    void shouldReturnStats() {
        when(userMapper.selectAll()).thenReturn(List.of(new User(), new User()));
        when(taskMapper.selectAll(null, 0, 1000)).thenReturn(List.of());
        when(orderMapper.selectAll()).thenReturn(List.of());
        var stats = adminService.getStats();
        assertThat(stats.get("userCount")).isEqualTo(2);
        assertThat(stats.get("taskCount")).isEqualTo(0);
        assertThat(stats.get("orderCount")).isEqualTo(0);
    }
}