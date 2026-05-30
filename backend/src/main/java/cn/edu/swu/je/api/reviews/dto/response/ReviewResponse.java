package cn.edu.swu.je.api.reviews.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "评价响应")
public class ReviewResponse {
    private Long id;
    private Long orderId;
    private String taskTitle;
    private String reviewerName;
    private Integer rating;
    private String content;
    private LocalDateTime createdAt;
}
