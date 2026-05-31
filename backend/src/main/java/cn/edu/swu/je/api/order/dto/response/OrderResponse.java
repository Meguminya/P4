package cn.edu.swu.je.api.order.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
@Schema(description = "订单响应")
public class OrderResponse {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "关联任务ID")
    private Long taskId;

    @Schema(description = "任务标题")
    private String taskTitle;

    @Schema(description = "发布者用户ID")
    private Long publisherId;

    @Schema(description = "发布者用户名")
    private String publisherName;

    @Schema(description = "教练ID")
    private Long coachId;

    @Schema(description = "教练名")
    private String coachName;

    @Schema(description = "订单状态")
    private String status;

    @Schema(description = "订单金额")
    private BigDecimal amount;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "当前用户是否已评价")
    private Boolean reviewed;
}