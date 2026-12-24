package model;

import java.io.Serializable;

public enum Role implements Serializable {
    ADMIN("Quản lý"),
    EMPLOYEE("Nhân viên");

    private static final long serialVersionUID = 1L;
    private final String tenHienThi;

    Role(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    public String layTenHienThi() {
        return tenHienThi;
    }

    public static Role tuChuoi(String noiDung) {
        for (Role vaiTro : Role.values()) {
            if (vaiTro.name().equalsIgnoreCase(noiDung) || vaiTro.layTenHienThi().equalsIgnoreCase(noiDung)) {
                return vaiTro;
            }
        }
        return EMPLOYEE;
    }
}
