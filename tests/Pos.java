import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import model.*;
import view.*;

class Pos extends UiCheck {
    static String tenAnh;
    static String tieuDeCuoi;

    static void dongHopThoai() {
        for (Window cuaSo : Window.getWindows())
            if (cuaSo instanceof JDialog hopThoai && hopThoai.isShowing()) {
                try {
                    tieuDeCuoi = hopThoai.getTitle();
                    ghiNhatKy("Dialog " + tenAnh + " = " + tieuDeCuoi);
                    var khungChua = hopThoai.getContentPane();
                    var anh = new BufferedImage(
                            khungChua.getWidth(), khungChua.getHeight(), BufferedImage.TYPE_INT_RGB);
                    var netVe = anh.createGraphics();
                    khungChua.printAll(netVe);
                    netVe.dispose();
                    ImageIO.write(anh, "png", new File(tenAnh + ".png"));
                } catch (Exception loi) {
                    loi.printStackTrace();
                } finally {
                    hopThoai.dispose();
                }
            }
    }

    static void kiemTraBanHang() throws Exception {
        khoiTao();
        cuaSoChinh = new MainFrame(dieuKhien);
        cuaSoChinh.setSize(1600, 900);
        cuaSoChinh.addNotify();
        cuaSoChinh.validate();
        trangDangNhap = (LoginPanel) layTruong(cuaSoChinh, "trangDangNhap");
        giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
        tenAnh = "wrong";
        dangNhapThu("admin", "wrong");
        kiemTra("TC01-UI",
                dieuKhien.layNguoiDangNhap() == null && trangDangNhap.isVisible()
                        && "Lỗi đăng nhập".equals(tieuDeCuoi),
                "login denied");
        dangNhapThu("admin", "admin123");
        xuLySanPham.themSanPham(taoSanPhamThu("TEST01"));
        giaoDienChinh.chuyenTrang("PRODUCT");
        Object trangSanPham = layTruong(giaoDienChinh, "trangSanPham");
        layBang(trangSanPham, "bangSanPham").setRowSelectionInterval(7, 7);
        chupManHinh("before");
        giaoDienChinh.chuyenTrang("IMPORT");
        Object trangNhapHang = layTruong(giaoDienChinh, "trangNhapHang");
        ((JComboBox<?>) layTruong(trangNhapHang, "chonSanPham")).setSelectedIndex(7);
        layONhap(trangNhapHang, "oNhaCungCap").setText("Kho Hà Nội");
        layONhap(trangNhapHang, "oMaPhieuNhap").setText("PN_TEST");
        layONhap(trangNhapHang, "oSoLuong").setText("3");
        layONhap(trangNhapHang, "oGiaNhap").setText("7200000");
        goiHam(trangNhapHang, "themVaoPhieuNhap");
        chupManHinh("import");
        tenAnh = "receipt";
        goiHam(trangNhapHang, "luuPhieuNhap");
        layBang(trangNhapHang, "bangLichSu").setRowSelectionInterval(1, 1);
        chupManHinh("history");
        ghiNhatKy("TC03 UI stock=" + layTonKho());
        giaoDienChinh.chuyenTrang("PRODUCT");
        layBang(trangSanPham, "bangSanPham").setRowSelectionInterval(7, 7);
        chupManHinh("after");
        Object trangBanHang = layTruong(giaoDienChinh, "trangBanHang");
        for (String ma : new String[] {"HD_TEST", "BAD_DISCOUNT", "FAILTXT"}) {
            giaoDienChinh.chuyenTrang("SALES");
            layONhap(trangBanHang, "oMaHoaDon").setText(ma);
            layONhap(trangBanHang, "oTimSanPham").setText("TEST01");
            layBang(trangBanHang, "bangSanPham").setRowSelectionInterval(0, 0);
            boolean laDonMau = ma.equals("HD_TEST");
            JButton nutThanhToan = (JButton) layTruong(trangBanHang, "nutThanhToan");
            kiemTra("Empty " + ma, !nutThanhToan.isEnabled(), "empty cart cannot be paid");
            ((JSpinner) layTruong(trangBanHang, "chonSoLuong")).setValue(laDonMau ? 2 : 1);
            goiHam(trangBanHang, "themVaoGio");
            kiemTra("Ready " + ma, nutThanhToan.isEnabled(), "one click available immediately");
            Path tepHoaDon = Path.of("data/invoices/" + ma + ".txt");
            if (ma.equals("BAD_DISCOUNT")) {
                layONhap(trangBanHang, "oGiamGia").setText("10000001");
                chupManHinh("cart-" + ma);
                nutThanhToan.doClick(0);
                kiemTra("Invalid discount",
                        docTonKhoTuTep() == 6 && !Files.exists(tepHoaDon) && !nutThanhToan.isEnabled(),
                        "discount exceeds total");
                layONhap(trangBanHang, "oGiamGia").setText("");
                kiemTra("Corrected discount", nutThanhToan.isEnabled(), "blank means zero");
                goiHam(trangBanHang, "xoaHetGio");
                continue;
            }
            if (laDonMau)
                layONhap(trangBanHang, "oGiamGia").setText("500000");
            if (ma.equals("FAILTXT"))
                Files.createDirectories(tepHoaDon);
            chupManHinh("cart-" + ma);
            tenAnh = ma;
            tieuDeCuoi = null;
            nutThanhToan.doClick(0);
            kiemTra("Reset " + ma,
                    !nutThanhToan.isEnabled() && layBang(trangBanHang, "bangGioHang").getRowCount() == 0,
                    "cart cleared once");
            var hoaDon = xuLyBanHang.timHoaDonTheoMa(ma);
            kiemTra("POS " + ma,
                    hoaDon.layMaKhachHang().equals("KH_LE")
                            && (laDonMau ? tieuDeCuoi.equals("Thanh toán hoàn tất")
                                         : tieuDeCuoi.equals("Kiểm tra giao dịch")),
                    "guest and expected dialog");
            ghiNhatKy(ma + " customer=" + hoaDon.layMaKhachHang() + " name=" + hoaDon.layTenKhachHang()
                    + " amount=" + (long) hoaDon.layTienPhaiTra() + " stock=" + docTonKhoTuTep()
                    + " txt=" + Files.isRegularFile(tepHoaDon));
            if (laDonMau) {
                kiemTra("Direct payment",
                        docTonKhoTuTep() == 6 && hoaDon.layTienPhaiTra() == 19500000
                                && Files.readString(tepHoaDon).replaceAll("[.,]", "").contains("19500000"),
                        "paid total and TXT match");
                giaoDienChinh.chuyenTrang("STATISTICS");
                var trangThongKe = layTruong(giaoDienChinh, "trangThongKe");
                layBang(trangThongKe, "bangHoaDon").setRowSelectionInterval(0, 0);
                chupManHinh("stat");
                ghiNhatKy("TC16 UI sales=" + (long) xuLyThongKe.tinhTongDoanhThu());
                cuaSoChinh.dispose();
                khoiTao();
                cuaSoChinh = new MainFrame(dieuKhien);
                cuaSoChinh.setSize(1600, 900);
                cuaSoChinh.addNotify();
                cuaSoChinh.validate();
                trangDangNhap = (LoginPanel) layTruong(cuaSoChinh, "trangDangNhap");
                giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
                dangNhapThu("admin", "admin123");
                chupManHinh("reopen");
                ghiNhatKy("Reopen stock=" + layTonKho() + " sales=" + (long) xuLyThongKe.tinhTongDoanhThu()
                        + " invoices=" + xuLyThongKe.demHoaDon());
                trangBanHang = layTruong(giaoDienChinh, "trangBanHang");
            }
        }
    }

    public static void main(String[] thamSo) throws Exception {
        if (!Files.exists(Path.of("../.isolated-tech-check"))
                || !Path.of("").toAbsolutePath().getFileName().toString().equals("pos")
                || Files.exists(Path.of("data")))
            throw new IllegalStateException();
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        UIManager.put("Label.font", util.UIStyle.CHU_THUONG);
        SwingUtilities.invokeAndWait(() -> {
            javax.swing.Timer henGio = new javax.swing.Timer(100, suKien -> dongHopThoai());
            henGio.start();
            try {
                kiemTraBanHang();
            } catch (Exception loi) {
                throw new RuntimeException(loi);
            } finally {
                henGio.stop();
                for (Window cuaSo : Window.getWindows())
                    cuaSo.dispose();
            }
        });
    }
}
