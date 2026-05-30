package cn.edu.swu.je.api.reviews.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.edu.swu.je.api.reviews.dto.request.ReviewCreateRequest;
import cn.edu.swu.je.api.reviews.dto.response.ReviewResponse;
import cn.edu.swu.je.api.reviews.service.ReviewService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "评价管理", description = "订单评价的创建与查询")
public class ReviewController {
    private final ReviewService reviewService;

    @Operation(summary = "创建评价", description = "对已完成的订单进行评分")
    @PostMapping
    public ApiResponse<ReviewResponse> createReview(
            @RequestBody ReviewCreateRequest request,
            @Parameter(description = "用户ID") @RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success("评价成功", reviewService.createReview(userId, request));
    }

    @Operation(summary = "获取教练评价列表", description = "查询教练收到的所有评价")
    @GetMapping("/coach/{coachId}")
    public ApiResponse<List<ReviewResponse>> getCoachReviews(
            @Parameter(description = "教练ID") @PathVariable Long coachId) {
        return ApiResponse.success("查询成功", reviewService.getReviewsByCoachId(coachId));
    }

    @Operation(summary = "获取教练平均评分", description = "查询教练的综合评分")
    @GetMapping("/coach/{coachId}/rating")
    public ApiResponse<Double> getCoachRating(
            @Parameter(description = "教练ID") @PathVariable Long coachId) {
        return ApiResponse.success("查询成功", reviewService.getCoachAverageRating(coachId));
    }
}
