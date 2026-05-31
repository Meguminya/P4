package cn.edu.swu.je.api.points.controller;

import cn.edu.swu.je.api.points.service.PointsService;
import cn.edu.swu.je.common.ApiResponse;
import cn.edu.swu.je.model.PointsRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
@Tag(name = "积分管理", description = "查看积分余额、等级和积分变动记录")
public class PointsController {

    private final PointsService pointsService;

    @Operation(summary = "获取积分信息", description = "返回当前用户积分余额、等级和等级名称")
    @GetMapping
    public ApiResponse<Map<String, Object>> getPoints(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success("查询成功", pointsService.getPointsInfo(userId));
    }

    @Operation(summary = "获取积分记录", description = "返回当前用户的积分变动记录列表")
    @GetMapping("/records")
    public ApiResponse<List<PointsRecord>> getRecords(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success("查询成功", pointsService.getRecords(userId));
    }
}