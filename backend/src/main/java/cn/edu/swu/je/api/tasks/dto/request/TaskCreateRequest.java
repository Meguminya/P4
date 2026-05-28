package cn.edu.swu.je.api.tasks.dto.request;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class TaskCreateRequest {
    private String title;
    private String description;
    private String category;
    private String type;
    private BigDecimal budget;
    private String location;
    private String scheduledDate;

}
