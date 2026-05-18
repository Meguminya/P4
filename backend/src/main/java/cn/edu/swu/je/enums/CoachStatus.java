package cn.edu.swu.je.enums;

public enum CoachStatus {
    PENDING("待审核"),
    APPROVED("审核通过"),
    REJECTED("审核拒绝"),
    ACTIVE("正常"),
    SUSPENDED("已封禁");

    private final String description;
    CoachStatus(String description){
        this.description = description;
    }
    
}
