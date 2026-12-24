package service;

import model.Invoice;
import model.InvoiceDetail;
import model.Product;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsService {
    private final java.util.function.BooleanSupplier laQuanLy;

    private void yeuCauQuyenQuanLy() {
        if (!laQuanLy.getAsBoolean())
            throw new SecurityException("Chỉ quản lý được xem thống kê doanh thu.");
    }

    private final ProductService xuLySanPham;
    private final SalesService xuLyBanHang;
    private final ImportService xuLyNhapHang;
    private final CustomerService xuLyKhachHang;

    public StatisticsService(ProductService xuLySanPham, SalesService xuLyBanHang, ImportService xuLyNhapHang,
            CustomerService xuLyKhachHang, java.util.function.BooleanSupplier laQuanLy) {
        this.laQuanLy = laQuanLy;
        this.xuLySanPham = xuLySanPham;
        this.xuLyBanHang = xuLyBanHang;
        this.xuLyNhapHang = xuLyNhapHang;
        this.xuLyKhachHang = xuLyKhachHang;
    }

    public double tinhTongDoanhThu() {
        yeuCauQuyenQuanLy();
        return xuLyBanHang.layDanhSachHoaDon().stream().mapToDouble(Invoice::layTienPhaiTra).sum();
    }

    public int demHoaDon() {
        yeuCauQuyenQuanLy();
        return xuLyBanHang.layDanhSachHoaDon().size();
    }

    public int demSanPham() {
        return xuLySanPham.layDanhSachSanPham().size();
    }

    public int demKhachHang() {
        return xuLyKhachHang.layDanhSachKhachHang().size();
    }

    public int demSanPhamSapHet(int nguong) {
        return xuLySanPham.laySanPhamSapHet(nguong).size();
    }

    public double tinhDoanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        yeuCauQuyenQuanLy();
        return xuLyBanHang.layDanhSachHoaDon()
                .stream()
                .filter(hoaDon -> {
                    LocalDate ngay = hoaDon.layNgayLap().toLocalDate();
                    boolean sauNgayBatDau = tuNgay == null || !ngay.isBefore(tuNgay);
                    boolean truocNgayKetThuc = denNgay == null || !ngay.isAfter(denNgay);
                    return sauNgayBatDau && truocNgayKetThuc;
                })
                .mapToDouble(Invoice::layTienPhaiTra)
                .sum();
    }

    public List<Invoice> layHoaDonTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        yeuCauQuyenQuanLy();
        return xuLyBanHang.layDanhSachHoaDon()
                .stream()
                .filter(hoaDon -> {
                    LocalDate ngay = hoaDon.layNgayLap().toLocalDate();
                    boolean sauNgayBatDau = tuNgay == null || !ngay.isBefore(tuNgay);
                    boolean truocNgayKetThuc = denNgay == null || !ngay.isAfter(denNgay);
                    return sauNgayBatDau && truocNgayKetThuc;
                })
                .sorted((hoaDon1, hoaDon2) -> hoaDon2.layNgayLap().compareTo(hoaDon1.layNgayLap()))
                .collect(Collectors.toList());
    }

    public static class TopProductItem {
        private final String maSanPham;
        private final String tenSanPham;
        private final int tongDaBan;
        private final double tongDoanhThu;

        public TopProductItem(String maSanPham, String tenSanPham, int tongDaBan, double tongDoanhThu) {
            this.maSanPham = maSanPham;
            this.tenSanPham = tenSanPham;
            this.tongDaBan = tongDaBan;
            this.tongDoanhThu = tongDoanhThu;
        }

        public String layMaSanPham() {
            return maSanPham;
        }

        public String layTenSanPham() {
            return tenSanPham;
        }

        public int layTongDaBan() {
            return tongDaBan;
        }

        public double layTongDoanhThu() {
            return tongDoanhThu;
        }
    }

    public List<TopProductItem> laySanPhamBanChay(int gioiHan) {
        yeuCauQuyenQuanLy();
        return laySanPhamBanChay(xuLyBanHang.layDanhSachHoaDon(), gioiHan);
    }

    public List<TopProductItem> laySanPhamBanChay(List<Invoice> dsHoaDon, int gioiHan) {
        yeuCauQuyenQuanLy();
        Map<String, TopProductItem> thongKeTheoMa = new HashMap<>();

        for (Invoice hoaDon : dsHoaDon) {
            for (InvoiceDetail dongHang : hoaDon.layChiTiet()) {
                thongKeTheoMa.compute(dongHang.layMaSanPham(), (maSanPham, daBan) -> {
                    if (daBan == null) {
                        return new TopProductItem(dongHang.layMaSanPham(), dongHang.layTenSanPham(),
                                dongHang.laySoLuong(), dongHang.layThanhTien());
                    } else {
                        return new TopProductItem(dongHang.layMaSanPham(), dongHang.layTenSanPham(),
                                daBan.layTongDaBan() + dongHang.laySoLuong(),
                                daBan.layTongDoanhThu() + dongHang.layThanhTien());
                    }
                });
            }
        }

        return thongKeTheoMa.values()
                .stream()
                .sorted((hangBanChay1, hangBanChay2)
                                -> Integer.compare(hangBanChay2.layTongDaBan(), hangBanChay1.layTongDaBan()))
                .limit(gioiHan)
                .collect(Collectors.toList());
    }
}
