package util;

import exception.ValidationException;

import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern MAU_SO_DIEN_THOAI = Pattern.compile("^0\\d{9,10}$");
    private static final Pattern MAU_EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public static void kiemTraBatBuoc(String giaTri, String tenTruong) throws ValidationException {
        if (giaTri == null || giaTri.trim().isEmpty()) {
            throw new ValidationException(tenTruong + " không được để trống!");
        }
    }

    public static void kiemTraSoDienThoai(String soDienThoai) throws ValidationException {
        if (soDienThoai != null && !soDienThoai.trim().isEmpty()) {
            if (!MAU_SO_DIEN_THOAI.matcher(soDienThoai.trim()).matches()) {
                throw new ValidationException(
                        "Số điện thoại không hợp lệ! (Phải bắt đầu bằng số 0 và có 10-11 chữ số)");
            }
        }
    }

    public static void kiemTraEmail(String diaChiEmail) throws ValidationException {
        if (diaChiEmail != null && !diaChiEmail.trim().isEmpty()) {
            if (!MAU_EMAIL.matcher(diaChiEmail.trim()).matches()) {
                throw new ValidationException("Email không đúng định dạng!");
            }
        }
    }

    public static boolean tienHopLe(double giaTri) {
        return Double.isFinite(giaTri) && giaTri >= 0 && giaTri <= 9_000_000_000_000_000L
                && giaTri == Math.rint(giaTri);
    }

    public static double kiemTraSoKhongAm(String giaTri, String tenTruong) throws ValidationException {
        kiemTraBatBuoc(giaTri, tenTruong);
        try {
            String chuoiDaLoc = giaTri.replace(".", "").replace(",", "").trim();
            if (!giaTri.trim().matches("[0-9]+|[0-9]{1,3}([.,][0-9]{3})+"))
                throw new NumberFormatException();
            double so = Double.parseDouble(chuoiDaLoc);
            if (!tienHopLe(so)) {
                throw new ValidationException(tenTruong + " phải là số không âm (>= 0)!");
            }
            return so;
        } catch (NumberFormatException loi) {
            throw new ValidationException(tenTruong + " phải là một số hợp lệ!");
        }
    }

    public static int kiemTraSoNguyenKhongAm(String giaTri, String tenTruong) throws ValidationException {
        kiemTraBatBuoc(giaTri, tenTruong);
        try {
            String chuoiDaLoc = giaTri.replace(".", "").replace(",", "").trim();
            if (!giaTri.trim().matches("[0-9]+"))
                throw new NumberFormatException();
            int so = Integer.parseInt(chuoiDaLoc);
            if (so < 0) {
                throw new ValidationException(tenTruong + " phải là số nguyên không âm (>= 0)!");
            }
            return so;
        } catch (NumberFormatException loi) {
            throw new ValidationException(tenTruong + " phải là một số nguyên hợp lệ!");
        }
    }

    public static int kiemTraSoNguyenDuong(String giaTri, String tenTruong) throws ValidationException {
        int so = kiemTraSoNguyenKhongAm(giaTri, tenTruong);
        if (so <= 0) {
            throw new ValidationException(tenTruong + " phải lớn hơn 0!");
        }
        return so;
    }
}
