package cn.edu.swu.je.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import cn.edu.swu.je.enums.OrderStatus;
import cn.edu.swu.je.enums.TaskStatus;
import cn.edu.swu.je.enums.TaskType;
import cn.edu.swu.je.model.CoachProfile;
import cn.edu.swu.je.model.Order;
import cn.edu.swu.je.model.Task;
import cn.edu.swu.je.model.User;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class OrderMapperTest {
    
    @Autowired private OrderMapper orderMapper;
    @Autowired private TaskMapper taskMapper;
    @Autowired private CoachMapper coachMapper;
    @Autowired private UserMapper userMapper;

    private Task createOpenTask() {
        Task task = Task.builder()
                .publisher(userMapper.selectById(1L))
                .title("测试任务")
                .type(TaskType.FITNESS_GUIDE)
                .budget(new BigDecimal("100"))
                .status(TaskStatus.OPEN)
                .build();
        taskMapper.insert(task);
        return task;
    }

    private CoachProfile createCoach() {
        User user = userMapper.selectById(2L);
        CoachProfile coach = CoachProfile.builder()
                .user(user)
                .expertise("YOGA")
                .status(cn.edu.swu.je.enums.CoachStatus.ACTIVE)
                .build();
        coachMapper.insert(coach);
        return coach;
    }

    @Test
    void testInsert() {
        Task task = createOpenTask();
        CoachProfile coach = createCoach();

        Order order = Order.builder()
                .task(task)
                .coach(coach)
                .status(OrderStatus.UNPAID)
                .amount(task.getBudget())
                .build();
        int result = orderMapper.insert(order);
        assertEquals(1, result);
        assertNotNull(order.getId());
    }

    @Test
    void testSelectByTaskId() {
        Task task = createOpenTask();
        CoachProfile coach = createCoach();

        Order order = Order.builder()
                .task(task).coach(coach)
                .status(OrderStatus.UNPAID)
                .amount(new BigDecimal("100"))
                .build();
        orderMapper.insert(order);

        Order found = orderMapper.selectByTaskId(task.getId());
        assertNotNull(found);
        assertEquals(OrderStatus.UNPAID, found.getStatus());
    }

    @Test
    void testSelectByCoachId() {
        Task task1 = createOpenTask();
        Task task2 = createOpenTask();
        CoachProfile coach = createCoach();

        orderMapper.insert(Order.builder().task(task1).coach(coach).status(OrderStatus.UNPAID).amount(new BigDecimal("100")).build());
        orderMapper.insert(Order.builder().task(task2).coach(coach).status(OrderStatus.UNPAID).amount(new BigDecimal("200")).build());

        var orders = orderMapper.selectByCoachId(coach.getId());
        assertEquals(2, orders.size());
    }

    @Test
    void testUpdateStatus() {
        Task task = createOpenTask();
        CoachProfile coach = createCoach();

        Order order = Order.builder()
                .task(task).coach(coach)
                .status(OrderStatus.UNPAID)
                .amount(new BigDecimal("100"))
                .build();
        orderMapper.insert(order);

        orderMapper.updateStatus(order.getId(), OrderStatus.COMPLETED.name());

        Order found = orderMapper.selectById(order.getId());
        assertEquals("COMPLETED", found.getStatus().name());
    }

}
