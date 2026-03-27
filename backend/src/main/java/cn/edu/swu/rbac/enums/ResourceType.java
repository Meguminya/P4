package cn.edu.swu.rbac.enums;

import lombok.Getter;

@Getter
public enum ResourceType {
    USER("user"),
    ROLE("role"),
    PERMISSION("permission"),
    SYSTEM("system");

    private final String value;

    ResourceType(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
