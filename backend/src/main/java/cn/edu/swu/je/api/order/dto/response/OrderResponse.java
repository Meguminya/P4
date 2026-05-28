package cn.edu.swu.je.api.order.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class OrderResponse {
    private Long id;
    private Long taskId;
    private String taskTitle;
    private Long coachId;
    private String coachName;
    private String status;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}
