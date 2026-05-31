package cn.edu.swu.je.api.coach.controller;

import cn.edu.swu.je.api.coach.service.RevenueService;
import cn.edu.swu.je.common.ApiResponse;
import cn.edu.swu.je.model.RevenueRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coach/revenue")
@RequiredArgsConstructor
@Tag(name = "教练收益管理", description = "收益统计、结算记录查询")
public class RevenueController {

    private final RevenueService revenueService;

    @Operation(summary = "收益总览")
    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> getSummary(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success("查询成功", revenueService.getRevenueSummary(userId));
    }

    @Operation(summary = "收益记录")
    @GetMapping("/records")
    public ApiResponse<List<RevenueRecord>> getRecords(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success("查询成功", revenueService.getRecords(userId));
    }
}