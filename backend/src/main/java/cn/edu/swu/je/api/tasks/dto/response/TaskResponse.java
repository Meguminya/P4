package cn.edu.swu.je.api.tasks.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "任务响应")
public class TaskResponse {

    @Schema(description = "任务ID")
    private Long id;

    @Schema(description = "发布者用户ID")
    private Long publisherId;

    @Schema(description = "发布者用户名")
    private String publisherName;

    @Schema(description = "发布者头像URL")
    private String publisherAvatar;

    @Schema(description = "任务标题")
    private String title;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "运动分类")
    private String category;

    @Schema(description = "任务类型")
    private String type;

    @Schema(description = "预算金额")
    private BigDecimal budget;

    @Schema(description = "地点")
    private String location;

    @Schema(description = "预约日期")
    private LocalDate scheduledDate;

    @Schema(description = "任务状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
