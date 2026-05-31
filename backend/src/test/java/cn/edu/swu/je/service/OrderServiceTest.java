package cn.edu.swu.je.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.order.dto.response.OrderResponse;
import cn.edu.swu.je.api.order.service.OrderService;
import cn.edu.swu.je.enums.CoachStatus;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.mapper.CoachMapper;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.CoachLevel;
import cn.edu.swu.je.model.CoachProfile;
import cn.edu.swu.je.model.Task;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private CoachMapper coachMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void testCreateOrder_Success() {
        Task task = Task.builder()
                .publisher(userMapper.selectById(1L))
                .title("测试任务")
                .type(TaskType.FITNESS_GUIDE)
                .budget(new BigDecimal("100"))
                .status(TaskStatus.OPEN)
                .build();
        taskMapper.insert(task);

        CoachProfile coach = CoachProfile.builder()
                .user(userMapper.selectById(2L))
                .expertise("YOGA")
                .status(CoachStatus.ACTIVE)
                .build();
        coachMapper.insert(coach);

        OrderResponse response = orderService.createOrder(task.getId(), 2L);
        assertNotNull(response);
        assertEquals("测试任务", response.getTaskTitle());
        assertNotNull(response.getId());
    }

    @Test
    void testCreateOrder_TaskNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(9999L, 2L));
    }

    @Test
    void testCompleteOrder() {
        Task task = Task.builder()
                .publisher(userMapper.selectById(1L))
                .title("完成任务测试")
                .type(TaskType.FITNESS_GUIDE)
                .budget(new BigDecimal("200"))
                .status(TaskStatus.OPEN)
                .build();
        taskMapper.insert(task);

        CoachProfile coach = CoachProfile.builder()
                .user(userMapper.selectById(2L))
                .expertise("RUNNING")
                .status(CoachStatus.ACTIVE)
                .build();
        coachMapper.insert(coach);

        OrderResponse created = orderService.createOrder(task.getId(), 2L);
        OrderResponse completed = orderService.completeOrder(created.getId(), 2L);
        assertNotNull(completed);
        assertEquals("COMPLETED", completed.getStatus());
    }

    @Test
    void testGetOrdersByCoach() {
        Task task = Task.builder()
                .publisher(userMapper.selectById(1L))
                .title("订单查询测试")
                .type(TaskType.FITNESS_GUIDE)
                .budget(new BigDecimal("150"))
                .status(TaskStatus.OPEN)
                .build();
        taskMapper.insert(task);

        CoachProfile coach = CoachProfile.builder()
                .user(userMapper.selectById(2L))
                .expertise("BASKETBALL")
                .status(CoachStatus.ACTIVE)
                .build();
        coachMapper.insert(coach);

        orderService.createOrder(task.getId(), 2L);
        var orders = orderService.getOrdersByCoach(2L);
        assertNotNull(orders);
        assertFalse(orders.isEmpty());
    }

    @Test
    void testCompleteCharityOrderRewardsPointsWithoutRevenue() {
        Long bronzeId = jdbcTemplate.queryForObject("SELECT id FROM coach_levels WHERE points_threshold = ?", Long.class, 0);
        Long silverId = jdbcTemplate.queryForObject("SELECT id FROM coach_levels WHERE points_threshold = ?", Long.class, 100);
        Task task = Task.builder().publisher(userMapper.selectById(1L)).title("公益任务测试").type(TaskType.CHARITY_WORK).status(TaskStatus.OPEN).build();
        taskMapper.insert(task);
        coachMapper.insert(CoachProfile.builder().user(userMapper.selectById(2L)).level(CoachLevel.builder().id(bronzeId).build()).expertise("CHARITY").status(CoachStatus.ACTIVE).totalPoints(60).build());

        OrderResponse created = orderService.createOrder(task.getId(), 2L);
        orderService.completeOrder(created.getId(), 2L);

        assertEquals(50, jdbcTemplate.queryForObject("SELECT COALESCE(SUM(points), 0) FROM points_records WHERE user_id = ?", Integer.class, 2L));
        assertEquals(110, jdbcTemplate.queryForObject("SELECT total_points FROM coach_profiles WHERE user_id = ?", Integer.class, 2L));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM revenue_records WHERE coach_user_id = ?", Integer.class, 2L));
        assertEquals(silverId, jdbcTemplate.queryForObject("SELECT level_id FROM coach_profiles WHERE user_id = ?", Long.class, 2L));
    }

    @Test
    void testCompletePaidOrderCreatesRevenueAndRecomputesLevel() {
        Long bronzeId = jdbcTemplate.queryForObject("SELECT id FROM coach_levels WHERE points_threshold = ?", Long.class, 0);
        Long silverId = jdbcTemplate.queryForObject("SELECT id FROM coach_levels WHERE points_threshold = ?", Long.class, 100);
        Task task = Task.builder().publisher(userMapper.selectById(1L)).title("有偿任务测试").type(TaskType.FITNESS_GUIDE).budget(new BigDecimal("200.00")).status(TaskStatus.OPEN).build();
        taskMapper.insert(task);
        coachMapper.insert(CoachProfile.builder().user(userMapper.selectById(2L)).level(CoachLevel.builder().id(bronzeId).build()).expertise("RUNNING").status(CoachStatus.ACTIVE).totalPoints(95).build());

        OrderResponse created = orderService.createOrder(task.getId(), 2L);
        orderService.completeOrder(created.getId(), 2L);

        assertEquals(10, jdbcTemplate.queryForObject("SELECT COALESCE(SUM(points), 0) FROM points_records WHERE user_id = ?", Integer.class, 2L));
        assertEquals(105, jdbcTemplate.queryForObject("SELECT total_points FROM coach_profiles WHERE user_id = ?", Integer.class, 2L));
        assertEquals(silverId, jdbcTemplate.queryForObject("SELECT level_id FROM coach_profiles WHERE user_id = ?", Long.class, 2L));
        assertEquals(new BigDecimal("160.00"), jdbcTemplate.queryForObject("SELECT amount FROM revenue_records WHERE coach_user_id = ?", BigDecimal.class, 2L));
    }
}
