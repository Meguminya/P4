package cn.edu.swu.je.api.coaches.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.edu.swu.je.api.coaches.dto.request.CoachApplyRequest;
import cn.edu.swu.je.api.coaches.dto.response.CoachResponse;
import cn.edu.swu.je.api.coaches.service.CoachService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RequestMapping("/api/coaches")
@RestController
@RequiredArgsConstructor
@Tag(name = "教练管理", description = "教练入驻申请、档案查询等操作")
public class CoachController {

    private final CoachService coachService;

    @Operation(summary = "教练入驻申请", description = "用户提交教练资质申请，进入待审核状态")
    @PostMapping("/apply")
    public ApiResponse<CoachResponse> apply(
            @RequestBody CoachApplyRequest request,
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        try {
            return ApiResponse.success("申请已提交", coachService.applyCoach(userId, request));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @Operation(summary = "获取教练档案", description = "查询当前用户的教练档案信息")
    @GetMapping("/profile")
    public ApiResponse<CoachResponse> getProfile(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        try {
            return ApiResponse.success("查询成功", coachService.getProfile(userId));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }
}
