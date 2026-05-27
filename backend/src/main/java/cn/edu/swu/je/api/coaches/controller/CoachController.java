package cn.edu.swu.je.api.coaches.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.edu.swu.je.api.coaches.dto.request.CoachApplyRequest;
import cn.edu.swu.je.api.coaches.dto.response.CoachResponse;
import cn.edu.swu.je.api.coaches.service.CoachService;
import cn.edu.swu.je.common.ApiResponse;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RequestMapping("/api/coaches")
@RestController
@RequiredArgsConstructor
public class CoachController {

    private final CoachService coachService;

    @PostMapping("/apply")
    public ApiResponse<CoachResponse> apply(@RequestBody CoachApplyRequest request,
                                             @RequestHeader("X-User-Id") Long userId) {
        try {
            return ApiResponse.success("Apply successful", coachService.applyCoach(userId, request));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @GetMapping("/profile")
    public ApiResponse<CoachResponse> getProfile(@RequestHeader("X-User-Id") Long userId) {
        try {
            return ApiResponse.success("Profile retrieved successfully", coachService.getProfile(userId));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

}
