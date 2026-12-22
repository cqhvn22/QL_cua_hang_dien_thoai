package model;

import java.io.Serializable;

public enum Role implements Serializable {
    ADMIN("Quản lý"),
    EMPLOYEE("Nhân viên");

    private static final long serialVersionUID = 1L;
    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String text) {
        for (Role r : Role.values()) {
            if (r.name().equalsIgnoreCase(text) || r.getDisplayName().equalsIgnoreCase(text)) {
                return r;
            }
        }
        return EMPLOYEE;
    }
}
