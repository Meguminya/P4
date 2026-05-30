package cn.edu.swu.je.api.order.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.edu.swu.je.api.order.dto.response.OrderResponse;
import cn.edu.swu.je.api.order.service.OrderService;
import cn.edu.swu.je.common.ApiResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ApiResponse<OrderResponse> createOrder(@RequestParam Long taskId,
                                                   @RequestHeader("X-User-Id") Long coachUserId) {
        try {
            return ApiResponse.success("接单成功", orderService.createOrder(taskId, coachUserId));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(409, e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<OrderResponse> completeOrder(@PathVariable Long id,
                                                     @RequestHeader("X-User-Id") Long coachUserId) {
        try {
            return ApiResponse.success("订单已完成", orderService.completeOrder(id, coachUserId));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(409, e.getMessage());
        }
    }

    @GetMapping("/my")
    public ApiResponse<List<OrderResponse>> getMyOrders(@RequestHeader("X-User-Id") Long coachUserId) {
        return ApiResponse.success("Orders retrieved successfully", orderService.getOrdersByCoach(coachUserId));
    }

}
