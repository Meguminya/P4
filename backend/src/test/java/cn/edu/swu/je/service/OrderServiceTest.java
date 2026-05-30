package cn.edu.swu.je.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import cn.edu.swu.je.api.order.service.OrderService;
import cn.edu.swu.je.api.order.dto.response.OrderResponse;
import cn.edu.swu.je.enums.CoachStatus;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.mapper.CoachMapper;
import cn.edu.swu.je.mapper.TaskMapper;
import cn.edu.swu.je.mapper.UserMapper;
import cn.edu.swu.je.model.CoachProfile;
import cn.edu.swu.je.model.Task;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class OrderServiceTest {

    @Autowired private OrderService orderService;
    @Autowired private TaskMapper taskMapper;
    @Autowired private CoachMapper coachMapper;
    @Autowired private UserMapper userMapper;

    private Task createOpenTask() {
        Task task = Task.builder()
                .publisher(userMapper.selectById(1L))
                .title("测试任务").type(TaskType.FITNESS_GUIDE)
                .budget(new BigDecimal("100")).status(TaskStatus.OPEN).build();
        taskMapper.insert(task);
        return task;
    }

    private CoachProfile createCoach(Long userId) {
        CoachProfile coach = CoachProfile.builder()
                .user(userMapper.selectById(userId))
                .expertise("YOGA").status(CoachStatus.ACTIVE).build();
        coachMapper.insert(coach);
        return coach;
    }

    @Test
    void testCreateOrder_Success() {
        Task task = createOpenTask();
        createCoach(3L);
        OrderResponse response = orderService.createOrder(task.getId(), 3L);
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
        Task task = createOpenTask();
        createCoach(4L);
        OrderResponse created = orderService.createOrder(task.getId(), 4L);
        OrderResponse completed = orderService.completeOrder(created.getId(), 4L);
        assertNotNull(completed);
        assertEquals("COMPLETED", completed.getStatus());
    }

    @Test
    void testGetOrdersByCoach() {
        Task task = createOpenTask();
        createCoach(3L);
        orderService.createOrder(task.getId(), 3L);
        var orders = orderService.getOrdersByCoach(3L);
        assertNotNull(orders);
        assertFalse(orders.isEmpty());
    }
}
