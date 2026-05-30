package cn.edu.swu.je.api.reviews.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
@Schema(description = "评价请求")
public class ReviewCreateRequest {
    @NotNull private Long orderId;
    @NotNull @Min(1) @Max(5) @Schema(description = "评分1-5", example = "5") private Integer rating;
    @Schema(description = "评价内容", example = "教练很专业") private String content;
}