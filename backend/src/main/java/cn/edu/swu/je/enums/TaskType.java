package cn.edu.swu.je.enums;

import lombok.Getter;

@Getter
public enum TaskType {
    FITNESS_GUIDE("健身指导"),
    CHARITY_WORK("公益健身"),
    NUTRITION_PLAN("营养计划");
    
    private final String description;
    
    TaskType(String description) {
        this.description = description;
    }
    
}
