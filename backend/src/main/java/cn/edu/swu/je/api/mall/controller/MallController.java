package cn.edu.swu.je.api.mall.controller;

import cn.edu.swu.je.api.mall.service.MallService;
import cn.edu.swu.je.common.ApiResponse;
import cn.edu.swu.je.model.ExchangeRecord;
import cn.edu.swu.je.model.MallItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mall")
@RequiredArgsConstructor
@Tag(name = "积分商城", description = "商品浏览、积分兑换及兑换记录")
public class MallController {

    private final MallService mallService;

    @Operation(summary = "获取商品列表")
    @GetMapping("/items")
    public ApiResponse<List<MallItem>> getItems() {
        return ApiResponse.success("查询成功", mallService.getItems());
    }

    @Operation(summary = "兑换商品")
    @PostMapping("/exchange")
    public ApiResponse<ExchangeRecord> exchange(
            @RequestParam Long itemId,
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        try {
            ExchangeRecord record = mallService.exchange(userId, itemId);
            return ApiResponse.success("兑换成功", record);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @Operation(summary = "兑换记录")
    @GetMapping("/records")
    public ApiResponse<List<ExchangeRecord>> getRecords(
            @Parameter(description = "当前登录用户ID") @RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success("查询成功", mallService.getExchangeRecords(userId));
    }
}