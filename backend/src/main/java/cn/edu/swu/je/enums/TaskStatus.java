package cn.edu.swu.je.enums;
import lombok.Getter;

@Getter
public enum TaskStatus {
    PENDING("待审核"),
    OPEN("已开放"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String description;

    TaskStatus(String description) {
        this.description = description;
    }

}
