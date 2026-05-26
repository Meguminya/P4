package cn.edu.swu.je.api.tasks.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaskResponse {
    private Long id;
    private Long publisherId;
    private String publisherName;
    private String publisherAvatar;
    private String title;
    private String description;
    private String category;
    private String type;
    private BigDecimal budget;
    private String location;
    private LocalDate scheduledDate;
    private String status;
    private LocalDateTime createdAt;
}
