import controller.AppController;
import exception.*;
import model.*;
import service.*;
import repository.*;
import view.*;
import java.nio.file.*;
import java.util.*;
import java.time.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.*;
import java.io.File;

class Check {
    static AppController dieuKhien;
    static ProductService xuLySanPham;
    static SalesService xuLyBanHang;
    static ImportService xuLyNhapHang;
    static StatisticsService xuLyThongKe;

    static void khoiTao() {
        dieuKhien = new AppController();
        xuLySanPham = dieuKhien.layDichVuSanPham();
        xuLyBanHang = dieuKhien.layDichVuBanHang();
        xuLyNhapHang = dieuKhien.layDichVuNhapHang();
        xuLyThongKe = dieuKhien.layDichVuThongKe();
    }

    static void ghiNhatKy(Object noiDung) {
        System.out.println(noiDung);
    }

    static void kiemTra(String ma, boolean hopLe, Object thongBao) {
        ghiNhatKy(ma + " " + (hopLe ? "PASS" : "FAIL") + " | " + thongBao);
        if (!hopLe)
            throw new AssertionError(ma);
    }

    interface Op {
        void thucHien() throws Exception;
    }

    static boolean biTuChoi(Class<?> loaiLoi, Op thaoTac) throws Exception {
        try {
            thaoTac.thucHien();
            return false;
        } catch (Exception loi) {
            if (!loaiLoi.isInstance(loi))
                throw loi;
            return true;
        }
    }

    static Product taoSanPhamThu(String ma) {
        return new Product(ma, "Demo X", "Test", 10000000, 7000000, 5, "");
    }

    static Invoice taoHoaDonThu(String ma, int soLuong, int giamGia) {
        Invoice hoaDon = new Invoice(ma, "KH01", "Demo", "0900000000", "admin");
        if (soLuong != 0)
            hoaDon.themChiTiet(new InvoiceDetail("TEST01", "Demo X", soLuong, 10000000));
        hoaDon.datGiamGia(giamGia);
        return hoaDon;
    }

    static ImportReceipt taoPhieuNhapThu(String ma, int soLuong, int giaNhap) {
        ImportReceipt phieuNhap = new ImportReceipt(ma, "Demo", "admin");
        phieuNhap.themChiTiet(new ImportDetail("TEST01", "Demo X", soLuong, giaNhap));
        return phieuNhap;
    }

    static int layTonKho() throws Exception {
        return xuLySanPham.timSanPhamTheoMa("TEST01").laySoLuongTon();
    }

    static int docTonKhoTuTep() {
        return new ProductRepository().timTheoMa("TEST01").get().laySoLuongTon();
    }

    static void kiemTraCoBan() throws Exception {
        khoiTao();
        var xuLyTaiKhoan = dieuKhien.layDichVuTaiKhoan();
        var xuLyKhachHang = dieuKhien.layDichVuKhachHang();
        dieuKhien.khiDangNhapThanhCong(xuLyTaiKhoan.dangNhap("admin", "admin123"));
        ghiNhatKy("Seed | products=" + xuLyThongKe.demSanPham() + " customers=" + xuLyThongKe.demKhachHang()
                + " receipts=" + xuLyNhapHang.layDanhSachPhieuNhap().size() + " invoices="
                + xuLyThongKe.demHoaDon() + " revenue=" + (long) xuLyThongKe.tinhTongDoanhThu());
        kiemTra("TC02",
                biTuChoi(DuplicateIdException.class, () -> xuLySanPham.themSanPham(taoSanPhamThu("DT01")))
                        && xuLyThongKe.demSanPham() == 7,
                "DT01; size=" + xuLyThongKe.demSanPham());
        var sanPhamLoi = taoSanPhamThu("EMPTY");
        sanPhamLoi.datTen("");
        var sanPhamGiaAm = taoSanPhamThu("NEG");
        sanPhamGiaAm.datGiaBan(-1);
        kiemTra("TC10",
                biTuChoi(ValidationException.class, () -> xuLySanPham.themSanPham(sanPhamLoi))
                        && biTuChoi(ValidationException.class, () -> xuLySanPham.themSanPham(sanPhamGiaAm))
                        && xuLyThongKe.demSanPham() == 7,
                "empty name and negative price");
        var sanPhamThu = taoSanPhamThu("TEST01");
        sanPhamThu.datGiaBan(11000000);
        xuLySanPham.themSanPham(sanPhamThu);
        xuLySanPham.suaSanPham(taoSanPhamThu("TEST01"));
        kiemTra("TC11",
                xuLySanPham.timSanPham("test01").get(0).layGiaBan() == 10000000
                        && xuLySanPham.timSanPham("Demo X").get(0).layMa().equals("TEST01"),
                "11000000 -> 10000000, id/name");
        kiemTra("TC12",
                biTuChoi(ValidationException.class,
                        () -> xuLyKhachHang.themKhachHang(new Customer("C1", "Demo", "123", "", ""))),
                "phone 123");
        xuLyKhachHang.themKhachHang(new Customer("C1", "Demo", "0900000000", "", ""));
        xuLyKhachHang.suaKhachHang(new Customer("C1", "Changed", "0900000000", "", ""));
        boolean daTimThay = xuLyKhachHang.timKhachHang("0900000000").get(0).layTen().equals("Changed");
        xuLyKhachHang.xoaKhachHang("C1");
        kiemTra("TC13", dieuKhien.laQuanLy() && daTimThay && xuLyKhachHang.timKhachHang("0900000000").isEmpty(),
                "add, edit, phone search, delete as admin");
        kiemTra("TC14",
                biTuChoi(ValidationException.class,
                        () -> xuLyNhapHang.lapPhieuNhap(taoPhieuNhapThu("BAD", 0, 10)))
                        && biTuChoi(ValidationException.class,
                                () -> xuLyNhapHang.lapPhieuNhap(taoPhieuNhapThu("BAD", 1, -1)))
                        && layTonKho() == 5 && docTonKhoTuTep() == 5,
                "qty 0 / negative cost, stock=" + docTonKhoTuTep());
        int tonTruocNhap = layTonKho();
        xuLyNhapHang.lapPhieuNhap(taoPhieuNhapThu("PN_TEST", 3, 7200000));
        kiemTra("TC03",
                tonTruocNhap == 5 && docTonKhoTuTep() == 8
                        && xuLyNhapHang.timPhieuNhapTheoMa("PN_TEST").layTongTien() == 21600000
                        && xuLySanPham.timSanPhamTheoMa("TEST01").layGiaVon() == 7200000,
                "5 + 3 = " + docTonKhoTuTep() + ", import total="
                        + (long) xuLyNhapHang.timPhieuNhapTheoMa("PN_TEST").layTongTien());
        kiemTra("TC04",
                biTuChoi(InsufficientStockException.class,
                        () -> xuLyBanHang.lapHoaDon(taoHoaDonThu("NOS", 9, 0)))
                        && layTonKho() == 8 && docTonKhoTuTep() == 8,
                "sell 9, stock=" + docTonKhoTuTep());
        kiemTra("TC17",
                biTuChoi(ValidationException.class, () -> xuLyBanHang.lapHoaDon(taoHoaDonThu("EMPTY", 0, 0)))
                        && biTuChoi(DuplicateIdException.class,
                                () -> xuLyBanHang.lapHoaDon(taoHoaDonThu("HD001", 1, 0)))
                        && docTonKhoTuTep() == 8 && layTonKho() == 8,
                "empty cart and duplicate id, stock=" + docTonKhoTuTep());
        Invoice hoaDon = xuLyBanHang.lapHoaDon(taoHoaDonThu("HD_TEST", 2, 500000));
        var noiDungTep = Files.readString(Path.of("data/invoices/HD_TEST.txt")).replaceAll("[.,]", "");
        kiemTra("TC16",
                docTonKhoTuTep() == 6 && hoaDon.layTienPhaiTra() == 19500000 && noiDungTep.contains("19500000")
                        && noiDungTep.contains("500000") && noiDungTep.contains("Demo X")
                        && noiDungTep.contains("HD_TEST"),
                "8 - 2 = " + docTonKhoTuTep() + ", amount=" + (long) hoaDon.layTienPhaiTra() + ", TXT");
    }

    static void kiemTraSauKhiMoLai() throws Exception {
        khoiTao();
        dieuKhien.khiDangNhapThanhCong(dieuKhien.layDichVuTaiKhoan().dangNhap("admin", "admin123"));
        kiemTra("3.3 restart",
                layTonKho() == 6 && xuLyNhapHang.timPhieuNhapTheoMa("PN_TEST").layTongTien() == 21600000
                        && xuLyBanHang.timHoaDonTheoMa("HD_TEST").layTienPhaiTra() == 19500000
                        && xuLyThongKe.tinhTongDoanhThu() == 93470000 && xuLyThongKe.demHoaDon() == 3,
                "stock=" + layTonKho() + " revenue=" + (long) xuLyThongKe.tinhTongDoanhThu()
                        + " invoices=" + xuLyThongKe.demHoaDon());
        kiemTra("Linked product", biTuChoi(ValidationException.class, () -> xuLySanPham.xoaSanPham("TEST01")),
                "cannot delete referenced product");
        var hoaDonLoi = taoHoaDonThu("NAN", 1, 0);
        hoaDonLoi.datGiamGia(Double.NaN);
        kiemTra("Bad sales",
                biTuChoi(ValidationException.class,
                        () -> xuLyBanHang.lapHoaDon(taoHoaDonThu("HIGH", 1, 10000001)))
                        && biTuChoi(ValidationException.class,
                                () -> xuLyBanHang.lapHoaDon(taoHoaDonThu("QTY", -1, 0)))
                        && biTuChoi(ValidationException.class, () -> xuLyBanHang.lapHoaDon(hoaDonLoi))
                        && docTonKhoTuTep() == 6,
                "excessive discount, negative quantity, NaN discount");
        var phieuNhap = taoPhieuNhapThu("PART", 3, 7200000);
        phieuNhap.themChiTiet(new ImportDetail("DT02", "Test", 0, 2000000));
        boolean daTuChoi = biTuChoi(ValidationException.class, () -> xuLyNhapHang.lapPhieuNhap(phieuNhap));
        kiemTra("TC15",
                daTuChoi && docTonKhoTuTep() == 6 && layTonKho() == 6
                        && !new ImportReceiptRepository().tonTaiMa("PART"),
                "rejected=" + daTuChoi + " receipt saved=" + new ImportReceiptRepository().tonTaiMa("PART")
                        + " before=6 after=" + docTonKhoTuTep());
        var hoaDon = taoHoaDonThu("DUP", 5, 0);
        hoaDon.themChiTiet(new InvoiceDetail("TEST01", "Demo X", 5, 10000000));
        int tonBanDau = layTonKho();
        try {
            xuLyBanHang.lapHoaDon(hoaDon);
            ghiNhatKy("duplicate lines accepted");
        } catch (AppException loi) {
            ghiNhatKy("duplicate lines " + loi);
        }
        kiemTra("TC18a",
                layTonKho() == tonBanDau && docTonKhoTuTep() == tonBanDau
                        && !new InvoiceRepository().tonTaiMa("DUP"),
                "5+5 before=" + tonBanDau + " after(memory)=" + layTonKho() + " disk=" + docTonKhoTuTep());
        khoiTao();
        var hoaDonGiamAm = taoHoaDonThu("NEG", 1, -500000);
        boolean biTuChoi = biTuChoi(ValidationException.class, () -> xuLyBanHang.lapHoaDon(hoaDonGiamAm));
        kiemTra("TC18b", biTuChoi && docTonKhoTuTep() == 6, "discount=-500000 rejected, stock unchanged");
    }

    static void thuLoiTep(String cheDo) throws Exception {
        khoiTao();
        xuLySanPham.themSanPham(taoSanPhamThu("TEST01"));
        if (cheDo.equals("broken")) {
            var tep = Path.of("data/products.dat");
            Files.writeString(tep, "invalid-test");
            boolean daBatLoi = biTuChoi(util.FileIOUtil.StorageException.class, Check::khoiTao);
            kiemTra("TC06", daBatLoi && Files.readString(tep).equals("invalid-test"),
                    "corrupt file left intact, error reported");
            return;
        }
        Path thuMucHoaDon = Path.of("data/invoices/FAILTXT.txt");
        Files.createDirectories(thuMucHoaDon);
        boolean loiXuatTep = biTuChoi(
                SalesService.ExportFailed.class, () -> xuLyBanHang.lapHoaDon(taoHoaDonThu("FAILTXT", 1, 0)));
        kiemTra("TC20-TXT",
                loiXuatTep && !Files.isRegularFile(thuMucHoaDon) && docTonKhoTuTep() == 4
                        && new InvoiceRepository().tonTaiMa("FAILTXT"),
                "saved bill, export failure reported");
        Files.move(thuMucHoaDon, thuMucHoaDon.resolveSibling("blocked"));
        xuLyBanHang.xuatHoaDonTxt(xuLyBanHang.timHoaDonTheoMa("FAILTXT"));
        kiemTra("TXT retry", Files.isRegularFile(thuMucHoaDon) && docTonKhoTuTep() == 4,
                "re-export without stock changes");
        var tep = Path.of("data/invoices.dat");
        Files.move(tep, tep.resolveSibling("invoices-backup.dat"));
        Files.createDirectory(tep);
        boolean loiDuLieu = biTuChoi(util.FileIOUtil.StorageException.class,
                () -> xuLyBanHang.lapHoaDon(taoHoaDonThu("FAILDAT", 1, 0)));
        kiemTra("TC20-DAT",
                loiDuLieu && !Files.isRegularFile(tep) && layTonKho() == 4 && docTonKhoTuTep() == 4
                        && !Files.exists(Path.of("data/invoices/FAILDAT.txt"))
                        && xuLyBanHang.layDanhSachHoaDon().size() == 3,
                "DAT error, stock and invoice count unchanged");
        Files.move(tep, tep.resolveSibling("blocked-dat"));
        Files.move(tep.resolveSibling("invoices-backup.dat"), tep);
        var tepSanPham = Path.of("data/products.dat");
        Files.copy(tepSanPham, Path.of("data/products.dat.bak"), StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(tepSanPham, "interrupted");
        Files.writeString(Path.of("data/.pending"), "+products.dat");
        khoiTao();
        kiemTra("Recovery", layTonKho() == 4 && docTonKhoTuTep() == 4,
                "restored interrupted write from backup");
    }

    public static void main(String[] thamSo) throws Exception {
        String cheDo = thamSo[0];
        if (!Files.exists(Path.of("../.isolated-tech-check"))
                || !Path.of("").toAbsolutePath().getFileName().toString().equals(cheDo))
            throw new IllegalStateException("isolated directories only");
        ghiNhatKy(cheDo + " " + LocalDateTime.now() + " " + System.getProperty("os.name") + " java "
                + System.getProperty("java.version"));
        switch (cheDo) {
            case "data-copy":
                khoiTao();
                dieuKhien.khiDangNhapThanhCong(dieuKhien.layDichVuTaiKhoan().dangNhap("admin", "admin123"));
                khoiTao();
                dieuKhien.khiDangNhapThanhCong(dieuKhien.layDichVuTaiKhoan().dangNhap("admin", "admin123"));
                kiemTra("Legacy", util.Passwords.daBam(dieuKhien.layNguoiDangNhap().layMatKhau()),
                        "old account migrated and login verified");
                ghiNhatKy("Provided copy | users=" + dieuKhien.layDichVuTaiKhoan().layDanhSachTaiKhoan().size()
                        + " products=" + xuLyThongKe.demSanPham() + " customers=" + xuLyThongKe.demKhachHang()
                        + " receipts=" + xuLyNhapHang.layDanhSachPhieuNhap().size() + " invoices="
                        + xuLyThongKe.demHoaDon() + " revenue=" + (long) xuLyThongKe.tinhTongDoanhThu());
                break;
            case "flow":
                if (thamSo.length == 1)
                    kiemTraCoBan();
                else
                    kiemTraSauKhiMoLai();
                break;
            case "broken":
            case "io":
                thuLoiTep(cheDo);
                break;
            case "ui":
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                UIManager.put("Label.font", util.UIStyle.CHU_THUONG);
                SwingUtilities.invokeAndWait(() -> {
                    try {
                        UiCheck.kiemTraManHinh();
                    } catch (Exception loi) {
                        throw new RuntimeException(loi);
                    } finally {
                        for (Window cuaSo : Window.getWindows())
                            cuaSo.dispose();
                    }
                });
                break;
        }
    }
}
