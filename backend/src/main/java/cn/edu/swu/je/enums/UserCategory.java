package cn.edu.swu.je.enums;
import lombok.Getter;

public enum UserCategory {
    COACH("教练"),
    TRAINEE("学员");

    private final String description;
    
    UserCategory(String description) {
        this.description = description;
    }
    //这里为什么要创建一个final的description，是因为枚举的值是固定的，不能被修改
    //而description是一个字符串，可以被修改，所以要创建一个final的description
    //那他有什么用呢？
    //他可以用来描述枚举的值，比如COACH可以用来描述教练，USER可以用来描述用户
    //主要还是为了增加代码可读性
        
}
