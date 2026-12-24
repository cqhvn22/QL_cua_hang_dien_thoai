package controller;

import model.Role;
import model.User;
import repository.*;
import service.*;
import util.DataInitializer;
import view.MainFrame;

public class AppController {
    // Kho dữ liệu
    private final UserRepository khoTaiKhoan;
    private final ProductRepository khoSanPham;
    private final CustomerRepository khoKhachHang;
    private final ImportReceiptRepository khoPhieuNhap;
    private final InvoiceRepository khoHoaDon;

    // Xử lý nghiệp vụ
    private final UserService xuLyTaiKhoan;
    private final ProductService xuLySanPham;
    private final CustomerService xuLyKhachHang;
    private final ImportService xuLyNhapHang;
    private final SalesService xuLyBanHang;
    private final StatisticsService xuLyThongKe;

    // Phiên đăng nhập
    private User nguoiDangNhap;
    private MainFrame cuaSoChinh;

    public AppController() {
        util.FileIOUtil.phucHoiDuLieu();
        boolean lanChayDau = util.DataInitializer.laCuaHangMoi();
        this.khoTaiKhoan = new UserRepository();
        this.khoSanPham = new ProductRepository();
        this.khoKhachHang = new CustomerRepository();
        this.khoPhieuNhap = new ImportReceiptRepository();
        this.khoHoaDon = new InvoiceRepository();

        if (lanChayDau)
            DataInitializer.taoDuLieuMau(khoTaiKhoan, khoSanPham, khoKhachHang, khoPhieuNhap, khoHoaDon);

        this.xuLyTaiKhoan = new UserService(khoTaiKhoan, this::layNguoiDangNhap, this::daLapChungTu);
        this.xuLySanPham = new ProductService(khoSanPham, this::laQuanLy,
                ma
                -> khoHoaDon.layTatCa()
                                .stream()
                                .flatMap(hoaDon -> hoaDon.layChiTiet().stream())
                                .anyMatch(dongBan -> ma.equalsIgnoreCase(dongBan.layMaSanPham()))
                        || khoPhieuNhap.layTatCa()
                                .stream()
                                .flatMap(phieuNhap -> phieuNhap.layChiTiet().stream())
                                .anyMatch(dongNhap -> ma.equalsIgnoreCase(dongNhap.layMaSanPham())));
        this.xuLyKhachHang = new CustomerService(khoKhachHang, this::laQuanLy,
                ma
                -> khoHoaDon.layTatCa().stream().anyMatch(
                        hoaDon -> ma.equalsIgnoreCase(hoaDon.layMaKhachHang())));
        this.xuLyNhapHang = new ImportService(khoPhieuNhap, xuLySanPham);
        this.xuLyBanHang = new SalesService(khoHoaDon, xuLySanPham);
        this.xuLyThongKe =
                new StatisticsService(xuLySanPham, xuLyBanHang, xuLyNhapHang, xuLyKhachHang, this::laQuanLy);
    }

    public void datCuaSoChinh(MainFrame cuaSoChinh) {
        this.cuaSoChinh = cuaSoChinh;
    }

    public MainFrame layCuaSoChinh() {
        return cuaSoChinh;
    }

    public User layNguoiDangNhap() {
        return nguoiDangNhap;
    }

    public void datNguoiDangNhap(User nguoiDangNhap) {
        this.nguoiDangNhap = nguoiDangNhap;
    }

    public boolean laQuanLy() {
        return nguoiDangNhap != null && nguoiDangNhap.layVaiTro() == Role.ADMIN;
    }

    public void khiDangNhapThanhCong(User nguoiDung) {
        this.nguoiDangNhap = nguoiDung;
        if (cuaSoChinh != null) {
            cuaSoChinh.khiDangNhapThanhCong(nguoiDung);
        }
    }

    public void dangXuat() {
        this.nguoiDangNhap = null;
        if (cuaSoChinh != null) {
            cuaSoChinh.hienManHinh("LOGIN");
        }
    }

    private boolean daLapChungTu(String tenDangNhap) {
        return khoHoaDon.layTatCa().stream().anyMatch(
                       hoaDon -> tenDangNhap.equalsIgnoreCase(hoaDon.layTenDangNhapThuNgan()))
                || khoPhieuNhap.layTatCa().stream().anyMatch(
                        phieuNhap -> tenDangNhap.equalsIgnoreCase(phieuNhap.layNguoiLap()));
    }

    public UserService layDichVuTaiKhoan() {
        return xuLyTaiKhoan;
    }

    public ProductService layDichVuSanPham() {
        return xuLySanPham;
    }

    public CustomerService layDichVuKhachHang() {
        return xuLyKhachHang;
    }

    public ImportService layDichVuNhapHang() {
        return xuLyNhapHang;
    }

    public SalesService layDichVuBanHang() {
        return xuLyBanHang;
    }

    public StatisticsService layDichVuThongKe() {
        return xuLyThongKe;
    }
}
