package cn.edu.swu.je.api.tasks.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "任务创建请求")
public class TaskCreateRequest {

    @Schema(description = "任务标题", example = "跟教练学篮球")
    private String title;

    @Schema(description = "任务描述", example = "基础运球和投篮训练")
    private String description;

    @Schema(description = "运动分类", example = "BASKETBALL")
    private String category;

    @Schema(description = "任务类型", example = "FITNESS_GUIDE")
    private String type;

    @Schema(description = "预算金额", example = "150.00")
    private BigDecimal budget;

    @Schema(description = "地点", example = "静安体育中心")
    private String location;

    @Schema(description = "预约日期", example = "2025-06-15")
    private String scheduledDate;
}
