import controller.AppController;
import exception.*;
import model.*;
import view.*;
import repository.*;
import java.time.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.*;
import java.io.File;

class UiCheck extends Check {
    static MainFrame cuaSoChinh;
    static MainLayout giaoDienChinh;
    static LoginPanel trangDangNhap;

    static Object layTruong(Object doiTuong, String ten) throws Exception {
        var truong = doiTuong.getClass().getDeclaredField(ten);
        truong.setAccessible(true);
        return truong.get(doiTuong);
    }

    static JTextField layONhap(Object doiTuong, String ten) throws Exception {
        return (JTextField) layTruong(doiTuong, ten);
    }

    static JTable layBang(Object doiTuong, String ten) throws Exception {
        return (JTable) layTruong(doiTuong, ten);
    }

    static void goiHam(Object doiTuong, String ten) throws Exception {
        var phuongThuc = doiTuong.getClass().getDeclaredMethod(ten);
        phuongThuc.setAccessible(true);
        phuongThuc.invoke(doiTuong);
    }

    static void dangNhapThu(String ten, String matKhau) throws Exception {
        layONhap(trangDangNhap, "oTenDangNhap").setText(ten);
        layONhap(trangDangNhap, "oMatKhau").setText(matKhau);
        layONhap(trangDangNhap, "oMatKhau").postActionEvent();
    }

    static void chupManHinh(String ten) throws Exception {
        cuaSoChinh.validate();
        var khungChua = cuaSoChinh.getContentPane();
        BufferedImage anh =
                new BufferedImage(khungChua.getWidth(), khungChua.getHeight(), BufferedImage.TYPE_INT_RGB);
        var netVe = anh.createGraphics();
        netVe.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        khungChua.printAll(netVe);
        netVe.dispose();
        ImageIO.write(anh, "png", new File(ten + ".png"));
    }

    static void kiemTraBoCuc(Container khungChua) {
        for (Component thanhPhan : khungChua.getComponents())
            if (thanhPhan.isVisible()) {
                if (thanhPhan instanceof JButton nut && nut.getText() != null && !nut.getText().isEmpty()
                        && (nut.getY() + nut.getHeight() > khungChua.getHeight()
                                || nut.getX() + nut.getWidth() > khungChua.getWidth()))
                    throw new AssertionError("clipped " + nut.getText() + " " + nut.getBounds() + " parent "
                            + khungChua.getSize());
                if (thanhPhan instanceof Container khungCon)
                    kiemTraBoCuc(khungCon);
            }
    }

    static void kiemTraManHinh() throws Exception {
        khoiTao();
        cuaSoChinh = new MainFrame(dieuKhien);
        cuaSoChinh.addNotify();
        cuaSoChinh.validate();
        trangDangNhap = (LoginPanel) layTruong(cuaSoChinh, "trangDangNhap");
        giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
        ghiNhatKy("LookAndFeel=" + UIManager.getLookAndFeel().getName()
                + " screen=" + Toolkit.getDefaultToolkit().getScreenSize()
                + " user field empty=" + layONhap(trangDangNhap, "oTenDangNhap").getText().isEmpty()
                + " password empty=" + layONhap(trangDangNhap, "oMatKhau").getText().isEmpty());
        chupManHinh("login");
        cuaSoChinh.setSize(355, 320);
        chupManHinh("login-small");
        cuaSoChinh.setSize(1360, 850);
        kiemTra("TC01",
                biTuChoi(AuthenticationException.class,
                        () -> dieuKhien.layDichVuTaiKhoan().dangNhap("admin", "wrong"))
                        && dieuKhien.layNguoiDangNhap() == null && trangDangNhap.isVisible(),
                "bad password service, LOGIN visible");
        dangNhapThu("admin", "admin123");
        Object trangSanPham = layTruong(giaoDienChinh, "trangSanPham"),
               trangKhachHang = layTruong(giaoDienChinh, "trangKhachHang"),
               trangBanHang = layTruong(giaoDienChinh, "trangBanHang"),
               trangNhapHang = layTruong(giaoDienChinh, "trangNhapHang"),
               trangThongKe = layTruong(giaoDienChinh, "trangThongKe");
  var cacNutChuyenTrang=(java.util.Map<?,?>)layTruong(giaoDienChinh,"cacNutChuyenTrang");
  var nutXoaSanPham = (JButton) layTruong(trangSanPham, "nutXoa");
  var nutXoaKhachHang = (JButton) layTruong(trangKhachHang, "nutXoa");
  var nutThongKe = (JButton) cacNutChuyenTrang.get("STATISTICS");
  kiemTra("TC07",
          dieuKhien.laQuanLy() && giaoDienChinh.isVisible() && nutXoaSanPham.isEnabled()
                  && nutXoaKhachHang.isEnabled() && nutThongKe.isVisible(),
          "admin Enter, dashboard, delete enabled, statistics visible");
  for (String ten :
          new String[] {"DASHBOARD", "PRODUCT", "CUSTOMER", "IMPORT", "SALES", "STATISTICS", "STAFF"}) {
      ((JButton) cacNutChuyenTrang.get(ten)).doClick(0);
      if (ten.equals("SALES")) {
          layBang(trangBanHang, "bangSanPham").setRowSelectionInterval(0, 0);
          goiHam(trangBanHang, "themVaoGio");
          layONhap(trangBanHang, "oGiamGia").setText("500000");
          kiemTra("Direct checkout", ((JButton) layTruong(trangBanHang, "nutThanhToan")).isEnabled(),
                  "valid cart with discount");
      }
      if (ten.equals("IMPORT")) {
          goiHam(trangNhapHang, "themVaoPhieuNhap");
      }
      if (ten.equals("STATISTICS"))
          layBang(trangThongKe, "bangHoaDon").setRowSelectionInterval(0, 0);
      for (int chieuRong : new int[] {355, 480, 800, 960, 1020, 1200, 1360, 1366, 1600, 1920}) {
          cuaSoChinh.setSize(chieuRong,
                  chieuRong == 355            ? 320
                          : chieuRong == 480  ? 640
                          : chieuRong <= 960  ? 600
                          : chieuRong == 1020 ? 680
                          : chieuRong == 1600 ? 900
                          : chieuRong == 1366 ? 768
                          : chieuRong == 1360 ? 850
                          : chieuRong == 1920 ? 1080
                                              : 760);
          chupManHinh(ten + chieuRong);
          ghiNhatKy(ten + " " + cuaSoChinh.getSize() + " content=" + cuaSoChinh.getContentPane().getSize());
          kiemTraBoCuc(giaoDienChinh);
          if (ten.equals("SALES"))
              kiemTra("Cart " + chieuRong, layBang(trangBanHang, "bangGioHang").getParent().getHeight() >= 96,
                      "cart extent=" + layBang(trangBanHang, "bangGioHang").getParent().getSize()
                              + " row height=" + layBang(trangBanHang, "bangGioHang").getRowHeight());
      }
      if (ten.equals("IMPORT")) {
          ((JTabbedPane) layTruong(trangNhapHang, "cacThe")).setSelectedIndex(1);
          layBang(trangNhapHang, "bangLichSu").setRowSelectionInterval(0, 0);
          chupManHinh("history");
      }
  }
  giaoDienChinh.chuyenTrang("SALES");
  var chonKhachHang = (JComboBox<?>) layTruong(trangBanHang, "chonKhachHang");
  layONhap(trangBanHang, "oTenKhachHang").setText("Khách lẻ");
  ghiNhatKy("manual customer name, selected id=" + ((Customer) chonKhachHang.getSelectedItem()).layMa());
  chonKhachHang.setSelectedIndex(1);
  giaoDienChinh.chuyenTrang("PRODUCT");
  giaoDienChinh.chuyenTrang("SALES");
  kiemTra("Preserve customer", chonKhachHang.getSelectedIndex() == 1, "after navigation");
  dieuKhien.dangXuat();
  kiemTra("TC09",
          dieuKhien.layNguoiDangNhap() == null && trangDangNhap.isVisible() && !giaoDienChinh.isVisible(),
          "session null, LOGIN visible");
  dangNhapThu("nhanvien", "123456");
  giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
  trangSanPham = layTruong(giaoDienChinh, "trangSanPham");
  trangKhachHang = layTruong(giaoDienChinh, "trangKhachHang");
  trangNhapHang = layTruong(giaoDienChinh, "trangNhapHang");
  trangBanHang = layTruong(giaoDienChinh, "trangBanHang");
  nutXoaSanPham = (JButton) layTruong(trangSanPham, "nutXoa");
  nutXoaKhachHang = (JButton) layTruong(trangKhachHang, "nutXoa");
  nutThongKe = (JButton) ((java.util.Map<?, ?>) layTruong(giaoDienChinh,"cacNutChuyenTrang")).get("STATISTICS");
  kiemTra("Revenue permission", biTuChoi(SecurityException.class, () -> xuLyThongKe.tinhTongDoanhThu()),
          "employee revenue denied");
  kiemTra("Employee service", biTuChoi(ValidationException.class, () -> xuLySanPham.xoaSanPham("DT07")),
          "delete forbidden");
  kiemTra("TC08",
          !dieuKhien.laQuanLy() && !nutXoaSanPham.isEnabled() && !nutXoaKhachHang.isEnabled()
                  && !nutThongKe.isVisible() && giaoDienChinh.isVisible(),
          "employee Enter, delete disabled and statistics hidden");
  cuaSoChinh.setSize(1360, 850);
  chupManHinh("employee");
  giaoDienChinh.chuyenTrang("SALES");
  kiemTra("Session reset",
          layBang(trangBanHang, "bangGioHang").getRowCount() == 0
                  && layBang(trangNhapHang, "bangHangNhap").getRowCount() == 0
                  && !((JButton) layTruong(trangBanHang, "nutThanhToan")).isEnabled(),
          "empty cart, receipt, checkout disabled");
  ghiNhatKy("employee sees previous cart rows=" + layBang(trangBanHang, "bangGioHang").getRowCount()
          + " discount=" + layONhap(trangBanHang, "oGiamGia").getText()
          + " import rows=" + layBang(trangNhapHang, "bangHangNhap").getRowCount());
  chupManHinh("employee-sale");
  cuaSoChinh.dispose();
  var khoHoaDon = new InvoiceRepository();
  var hoaDonHomNay = taoHoaDonThu("HD001", 1, 0);
  var hoaDonTuanTruoc = taoHoaDonThu("HD002", 2, 0);
  hoaDonTuanTruoc.datNgayLap(LocalDateTime.now().minusDays(7));
  khoHoaDon.capNhat(hoaDonHomNay);
  khoHoaDon.capNhat(hoaDonTuanTruoc);
  khoiTao();
  dieuKhien.khiDangNhapThanhCong(dieuKhien.layDichVuTaiKhoan().dangNhap("admin", "admin123"));
  kiemTra("TC05", xuLyThongKe.tinhTongDoanhThu() == 30000000 && xuLyThongKe.demHoaDon() == 2,
          "10000000 + 20000000 = " + (long) xuLyThongKe.tinhTongDoanhThu());
  cuaSoChinh = new MainFrame(dieuKhien);
  cuaSoChinh.addNotify();
  cuaSoChinh.validate();
  dieuKhien.khiDangNhapThanhCong(dieuKhien.layDichVuTaiKhoan().dangNhap("admin", "admin123"));
  giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
  giaoDienChinh.chuyenTrang("STATISTICS");
  trangThongKe = layTruong(giaoDienChinh, "trangThongKe");
  var boLoc = (JComboBox<?>) layTruong(trangThongKe, "chonThoiGian");
  boLoc.setSelectedIndex(1);
  var bangBanChay = layBang(trangThongKe, "bangBanChay");
  var bangHoaDon = layBang(trangThongKe, "bangHoaDon");
  var nhanDoanhThu = (JLabel) layTruong(trangThongKe, "nhanDoanhThu");
  kiemTra("TC19-KPI",
          bangHoaDon.getRowCount() == 1 && bangHoaDon.getValueAt(0, 0).equals("HD001")
                  && nhanDoanhThu.getText().equals(util.FormatUtil.dinhDangTien(10000000)),
          "today=" + nhanDoanhThu.getText() + " rows=" + bangHoaDon.getRowCount());
  kiemTra("TC19-top", bangBanChay.getValueAt(0, 2).equals(1),
          "today sold 1, top sold " + bangBanChay.getValueAt(0, 2));
  chupManHinh("today");
  boLoc.setSelectedIndex(2);
  kiemTra("7 days", bangHoaDon.getRowCount() == 1, "today and today-7, rows=" + bangHoaDon.getRowCount());
  chupManHinh("week");
    }
}
