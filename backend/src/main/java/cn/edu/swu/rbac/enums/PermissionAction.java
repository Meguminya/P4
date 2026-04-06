package cn.edu.swu.rbac.enums;

import lombok.Getter;

@Getter
public enum PermissionAction {
    CREATE("create"),
    READ("read"),
    UPDATE("update"),
    DELETE("delete"),
    CONFIG("config");

    private final String value;

    PermissionAction(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
