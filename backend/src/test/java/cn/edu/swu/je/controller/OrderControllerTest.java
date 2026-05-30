package cn.edu.swu.je.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import cn.edu.swu.je.api.order.controller.OrderController;
import cn.edu.swu.je.api.order.dto.response.OrderResponse;
import cn.edu.swu.je.common.ApiResponse;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class OrderControllerTest {
    @Autowired private OrderController orderController;
    
    @Test
    void testCreateOrder_TaskNotOpen() {
        ApiResponse<OrderResponse> resp = orderController.createOrder(9999L, 2L);
        assertFalse(resp.getSuccess());
        assertEquals(400, resp.getCode());
    }

}
