package cn.edu.swu.je.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import cn.edu.swu.je.api.order.service.OrderService;

@SpringBootTest
@Transactional

public class OrderServiceTest {
    @Autowired private OrderService orderService;

    @Test
    void testCreateOrder_Success() {
        // 需要预先准备一个 OPEN 状态的任务和一个 ACTIVE 的教练
        // 这里用 @Sql 或直接在测试内创建数据
        assertDoesNotThrow(() -> orderService.createOrder(3L, 2L));
    }

    @Test
    void testCreateOrder_TaskNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(9999L, 2L));
    }

    @Test
    void testCompleteOrder() {
        // 创建订单 → 完成订单
        assertDoesNotThrow(() -> orderService.completeOrder(1L));
    }

    @Test
    void testGetOrdersByCoach() {
        var orders = orderService.getOrdersByCoach(2L);
        assertNotNull(orders);
    }
}
