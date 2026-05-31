package cn.edu.swu.je.api.reviews.controller;

import cn.edu.swu.je.api.reviews.dto.request.ReviewCreateRequest;
import cn.edu.swu.je.api.reviews.dto.response.ReviewResponse;
import cn.edu.swu.je.api.reviews.service.ReviewService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "评价管理", description = "完成订单后对教练进行评价")
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "创建评价", description = "对已完成订单的教练进行评分和评论")
    @PostMapping
    public ApiResponse<ReviewResponse> createReview(
            @RequestBody ReviewCreateRequest request,
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        if (request.getOrderId() == null) {
            return ApiResponse.error(400, "订单ID不能为空");
        }
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            return ApiResponse.error(400, "评分必须在1到5之间");
        }
        try {
            ReviewResponse response = reviewService.createReview(userId, request);
            return ApiResponse.success("评价成功", response);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @Operation(summary = "查询订单评价", description = "根据订单ID查询该订单的所有评价")
    @GetMapping("/order/{orderId}")
    public ApiResponse<List<ReviewResponse>> getReviewsByOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        List<ReviewResponse> reviews = reviewService.getReviewsByOrder(orderId);
        return ApiResponse.success("查询成功", reviews);
    }

    @Operation(summary = "我的评价", description = "查询当前用户发出的所有评价")
    @GetMapping("/my")
    public ApiResponse<List<ReviewResponse>> getMyReviews(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        List<ReviewResponse> reviews = reviewService.getMyReviews(userId);
        return ApiResponse.success("查询成功", reviews);
    }
}