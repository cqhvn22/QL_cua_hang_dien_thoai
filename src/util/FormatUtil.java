package util;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatUtil {
    private static final NumberFormat DINH_DANG_TIEN =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN"));
    private static final DecimalFormat DINH_DANG_SO = new DecimalFormat(
            "#,###", java.text.DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN")));
    public static final DateTimeFormatter DINH_DANG_NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    public static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String dinhDangTien(double soTien) {
        return DINH_DANG_SO.format(soTien) + " đ";
    }

    public static String dinhDangSo(double giaTri) {
        return DINH_DANG_SO.format(giaTri);
    }

    public static String dinhDangNgayGio(LocalDateTime ngayGio) {
        if (ngayGio == null)
            return "";
        return ngayGio.format(DINH_DANG_NGAY_GIO);
    }

    public static String dinhDangNgay(LocalDateTime ngayGio) {
        if (ngayGio == null)
            return "";
        return ngayGio.format(DINH_DANG_NGAY);
    }

    public static double chuyenSangSoThuc(String chuoi, double giaTriMacDinh) {
        if (chuoi == null)
            return giaTriMacDinh;
        try {
            String chuoiDaLoc = chuoi.replace(".", "").replace(",", "").replace("đ", "").trim();
            return Double.parseDouble(chuoiDaLoc);
        } catch (NumberFormatException loi) {
            return giaTriMacDinh;
        }
    }

    public static int chuyenSangSoNguyen(String chuoi, int giaTriMacDinh) {
        if (chuoi == null)
            return giaTriMacDinh;
        try {
            String chuoiDaLoc = chuoi.replace(".", "").replace(",", "").trim();
            return Integer.parseInt(chuoiDaLoc);
        } catch (NumberFormatException loi) {
            return giaTriMacDinh;
        }
    }
}
