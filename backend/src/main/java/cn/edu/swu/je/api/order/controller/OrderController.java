package cn.edu.swu.je.api.order.controller;

import java.util.List;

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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "教练接单、完成订单、查询订单等操作")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "教练接单", description = "教练接取一个OPEN状态的任务，生成订单")
    @PostMapping
    public ApiResponse<OrderResponse> createOrder(
            @Parameter(description = "任务ID") @RequestParam Long taskId,
            @Parameter(description = "当前登录教练用户ID") @RequestHeader("X-User-Id") Long coachUserId) {
        try {
            return ApiResponse.success("接单成功", orderService.createOrder(taskId, coachUserId));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(409, e.getMessage());
        }
    }

    @Operation(summary = "完成订单", description = "教练标记订单为已完成，同步更新任务状态")
    @PutMapping("/{id}/complete")
    public ApiResponse<OrderResponse> completeOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @Parameter(description = "当前登录教练用户ID") @RequestHeader("X-User-Id") Long coachUserId) {
        try {
            return ApiResponse.success("订单已完成", orderService.completeOrder(id, coachUserId));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalStateException e) {
            return ApiResponse.error(409, e.getMessage());
        }
    }

    @Operation(summary = "获取我的订单", description = "查询当前教练的所有订单")
    @GetMapping("/my")
    public ApiResponse<List<OrderResponse>> getMyOrders(
            @Parameter(description = "当前登录教练用户ID") @RequestHeader("X-User-Id") Long coachUserId) {
        return ApiResponse.success("查询成功", orderService.getOrdersByCoach(coachUserId));
    }

    @Operation(summary = "获取我发布的订单", description = "查询当前用户作为发布者的所有订单")
    @GetMapping("/published")
    public ApiResponse<List<OrderResponse>> getPublishedOrders(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success("查询成功", orderService.getOrdersByPublisher(userId));
    }
}
