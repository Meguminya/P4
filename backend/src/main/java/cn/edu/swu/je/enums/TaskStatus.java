package cn.edu.swu.je.enums;
import lombok.Getter;

@Getter
public enum TaskStatus {
    PENDING("待接单"),
    IN_PROGRESS("进行中"),
    CANCELLED("已取消"),
    COMPLETED("已完成");
    
    private final String description;
    
    TaskStatus(String description) {
        this.description = description;
    }

    
}
