import exception.*;
import model.*;
import repository.*;
import service.UserService;
import view.MainFrame;
import view.MainLayout;
import view.LoginPanel;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.List;

public class StaffCheck extends UiCheck {
    private static void kiemTraNghiepVu() throws Exception {
        khoiTao();
        UserService xuLyTaiKhoan = dieuKhien.layDichVuTaiKhoan();
        dieuKhien.khiDangNhapThanhCong(xuLyTaiKhoan.dangNhap("admin", "admin123"));
        xuLyTaiKhoan.taoTaiKhoan(
                "linh", "Tam12345", "Trần Hà Linh", "0901234567", "linh@example.com", Role.EMPLOYEE);
        User muc = new UserRepository().timTheoMa("LINH").orElseThrow();
        kiemTra("TC21",
                muc.dungMatKhauTam() && util.Passwords.daBam(muc.layMatKhau())
                        && biTuChoi(DuplicateIdException.class,
                                () -> xuLyTaiKhoan.taoTaiKhoan(" LINH ", "Tam12345", "X", "", "", Role.ADMIN))
                        && biTuChoi(ValidationException.class,
                                ()
                                        -> xuLyTaiKhoan.taoTaiKhoan(
                                                "sai", "Tam12345", "X", "123", "", Role.EMPLOYEE)),
                "create, hash, duplicate username and invalid contact");
        kiemTra("TC22",
                biTuChoi(UserService.TemporaryPassword.class, () -> xuLyTaiKhoan.dangNhap("linh", "Tam12345"))
                        && biTuChoi(AuthenticationException.class,
                                () -> xuLyTaiKhoan.doiMatKhau("linh", "Wrong", "Moi12345"))
                        && biTuChoi(ValidationException.class,
                                () -> xuLyTaiKhoan.doiMatKhau("linh", "Tam12345", "Tam12345")),
                "temporary password blocked, incorrect and reused password rejected");
        xuLyTaiKhoan.doiMatKhau("linh", "Tam12345", "Moi12345");
        xuLyTaiKhoan.capNhatHoSo("linh", "Trần Thùy Linh", "0901234567", "linh@example.com", Role.ADMIN);
        User daDoi = xuLyTaiKhoan.dangNhap("linh", "Moi12345");
        kiemTra("TC23",
                daDoi.layVaiTro() == Role.ADMIN && daDoi.layHoTen().contains("Thùy")
                        && daDoi.layNgayTao().equals(muc.layNgayTao())
                        && biTuChoi(
                                AuthenticationException.class, () -> xuLyTaiKhoan.dangNhap("linh", "Tam12345")),
                "edit, promote, retain date");
        xuLyTaiKhoan.capNhatHoSo("linh", "Trần Thùy Linh", "0901234567", "linh@example.com", Role.EMPLOYEE);
        xuLyTaiKhoan.datTrangThaiKhoa("linh", true);
        kiemTra("TC24",
                new UserRepository().timTheoMa("linh").orElseThrow().biKhoa()
                        && biTuChoi(
                                AuthenticationException.class, () -> xuLyTaiKhoan.dangNhap("linh", "Moi12345")),
                "lock and read back");
        xuLyTaiKhoan.datTrangThaiKhoa("linh", false);
        xuLyTaiKhoan.datLaiMatKhau("linh", "CapLai123");
        kiemTra("TC25",
                biTuChoi(AuthenticationException.class, () -> xuLyTaiKhoan.dangNhap("linh", "Moi12345"))
                        && biTuChoi(UserService.TemporaryPassword.class,
                                () -> xuLyTaiKhoan.dangNhap("linh", "CapLai123")),
                "reset invalidates old password and requires replacement");
        dieuKhien.khiDangNhapThanhCong(xuLyTaiKhoan.doiMatKhau("linh", "CapLai123", "Moi123456"));
        kiemTra("TC26",
                biTuChoi(SecurityException.class, xuLyTaiKhoan::layDanhSachTaiKhoan)
                        && biTuChoi(SecurityException.class, () -> xuLyTaiKhoan.datTrangThaiKhoa("admin", true))
                        && biTuChoi(
                                SecurityException.class, () -> xuLyTaiKhoan.datLaiMatKhau("admin", "Matkhau01"))
                        && biTuChoi(SecurityException.class,
                                () -> xuLyTaiKhoan.taoTaiKhoan("abc", "Test1234", "abc", "", "", Role.ADMIN))
                        && biTuChoi(SecurityException.class, () -> xuLyTaiKhoan.xoaTaiKhoan("linh"))
                        && biTuChoi(SecurityException.class,
                                () -> xuLyTaiKhoan.capNhatHoSo("linh", "A", "", "", Role.ADMIN)),
                "employee cannot manage users");
        dieuKhien.khiDangNhapThanhCong(xuLyTaiKhoan.dangNhap("admin", "admin123"));
        xuLyTaiKhoan.datTrangThaiKhoa("nhanvien", true);
        kiemTra("TC27",
                biTuChoi(ValidationException.class, () -> xuLyTaiKhoan.xoaTaiKhoan("nhanvien"))
                        && biTuChoi(
                                ValidationException.class, () -> xuLyTaiKhoan.datTrangThaiKhoa("admin", true))
                        && biTuChoi(ValidationException.class,
                                () -> xuLyTaiKhoan.capNhatHoSo("admin", "Admin", "", "", Role.EMPLOYEE))
                        && biTuChoi(ValidationException.class, () -> xuLyTaiKhoan.xoaTaiKhoan("linh")),
                "protected, linked and active accounts");
        xuLyTaiKhoan.datTrangThaiKhoa("nhanvien", false);
        xuLyTaiKhoan.taoTaiKhoan("nghi", "Matkhau01", "Nhân viên thử", "", "", Role.EMPLOYEE);
        xuLyTaiKhoan.datTrangThaiKhoa("nghi", true);
        xuLyTaiKhoan.xoaTaiKhoan("nghi");
        kiemTra("TC28",
                !new UserRepository().tonTaiMa("nghi") && xuLyTaiKhoan.layDanhSachTaiKhoan().size() == 3,
                "delete unused locked account");
        Path thuMucChan = Path.of("data/users.dat.new");
        Files.createDirectory(thuMucChan);
        try {
            kiemTra("TC29",
                    biTuChoi(util.FileIOUtil.StorageException.class,
                            () -> xuLyTaiKhoan.datTrangThaiKhoa("linh", true))
                            && !xuLyTaiKhoan.dangNhap("linh", "Moi123456").biKhoa()
                            && !new UserRepository().timTheoMa("linh").orElseThrow().biKhoa(),
                    "failed write keeps old profile");
        } finally {
            Files.delete(thuMucChan);
        }
    }

    static <T extends Component> void timThanhPhan(Container khungGoc, Class<T> kieu, List<T> ketQua) {
        for (Component thanhPhanCon : khungGoc.getComponents()) {
            if (kieu.isInstance(thanhPhanCon))
                ketQua.add(kieu.cast(thanhPhanCon));
            if (thanhPhanCon instanceof Container khungCon)
                timThanhPhan(khungCon, kieu, ketQua);
        }
    }

    static Throwable loiHopThoai;

    static void thaoTacHopThoai(String tenAnh, String tenNut, String... cacGiaTri) {
        Timer henGio = new Timer(180, null);
        henGio.addActionListener(suKien -> {
            for (Window cuaSo : Window.getWindows())
                if (cuaSo instanceof JDialog hopThoai && cuaSo.isShowing()) {
                    henGio.stop();
                    try {
                        var bieuMau = hopThoai.getContentPane();
                        List<JTextField> cacONhap = new ArrayList<>();
                        timThanhPhan(bieuMau, JTextField.class, cacONhap);
                        if (cacONhap.size() != cacGiaTri.length)
                            throw new AssertionError("fields: " + cacONhap.size());
                        for (int chiSo = 0; chiSo < cacGiaTri.length; chiSo++)
                            cacONhap.get(chiSo).setText(cacGiaTri[chiSo]);
                        BufferedImage anh = new BufferedImage(
                                bieuMau.getWidth(), bieuMau.getHeight(), BufferedImage.TYPE_INT_RGB);
                        Graphics2D netVe = anh.createGraphics();
                        bieuMau.printAll(netVe);
                        netVe.dispose();
                        ImageIO.write(anh, "png", Path.of(tenAnh + ".png").toFile());
                        List<JButton> cacNut = new ArrayList<>();
                        timThanhPhan(bieuMau, JButton.class, cacNut);
                        cacNut.stream()
                                .filter(nut -> tenNut.equals(nut.getText()))
                                .findFirst()
                                .orElseThrow()
                                .doClick(0);
                    } catch (Throwable loi) {
                        loiHopThoai = loi;
                        hopThoai.dispose();
                    }
                }
        });
        henGio.start();
    }

    static void kiemTraGiaoDien() throws Exception {
        khoiTao();
        cuaSoChinh = new MainFrame(dieuKhien);
        cuaSoChinh.addNotify();
        cuaSoChinh.setSize(1360, 850);
        cuaSoChinh.validate();
        giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
        trangDangNhap = (LoginPanel) layTruong(cuaSoChinh, "trangDangNhap");
        dangNhapThu("admin", "admin123");
        Object trangNhanVien = layTruong(giaoDienChinh, "trangNhanVien");
        giaoDienChinh.chuyenTrang("STAFF");
        cuaSoChinh.validate();
        JTable bang = layBang(trangNhanVien, "bang");
        List<JButton> cacNut = new ArrayList<>();
        timThanhPhan((Container) trangNhanVien, JButton.class, cacNut);
        thaoTacHopThoai("create", "Tạo tài khoản", "hoang", "Lê Minh Hoàng", "0981234567", "hoang@example.com",
                "MatKhau02", "MatKhau02");
        cacNut.stream()
                .filter(nut -> "+ Thêm nhân viên".equals(nut.getText()))
                .findFirst()
                .orElseThrow()
                .doClick(0);
        if (loiHopThoai != null)
            throw new AssertionError(loiHopThoai);
        kiemTra("TC30", bang.getRowCount() == 4 && bang.getSelectedRow() >= 0, "staff entry via Swing");
        bang.setRowSelectionInterval(1, 1);
        chupManHinh("list");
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
            chupManHinh("staff" + chieuRong);
            kiemTraBoCuc(giaoDienChinh);
        }
        cuaSoChinh.setSize(1360, 850);
        layONhap(trangNhanVien, "oTimKiem").setText("NHANVIEN");
        kiemTra("TC31", bang.getRowCount() == 1 && bang.getValueAt(0, 1).equals("nhanvien"), "filter account");
        bang.setRowSelectionInterval(0, 0);
        ((JButton) layTruong(trangNhanVien, "nutXemHoaDon")).doClick(0);
        Object trangThongKe = layTruong(giaoDienChinh, "trangThongKe");
        JTable bangHoaDon = layBang(trangThongKe, "bangHoaDon");
        cuaSoChinh.setSize(1600, 900);
        bangHoaDon.setRowSelectionInterval(0, 0);
        chupManHinh("seller");
        boolean hopLe = bangHoaDon.getRowCount() == 1 && bangHoaDon.getValueAt(0, 0).equals("HD001")
                && ((JLabel) layTruong(trangThongKe, "nhanDoanhThu"))
                           .getText()
                           .equals(util.FormatUtil.dinhDangTien(29490000));
        layONhap(trangThongKe, "oTraCuu").setText("HD002");
        hopLe &= bangHoaDon.getRowCount() == 0;
        layONhap(trangThongKe, "oTraCuu").setText("hd001");
        kiemTra("TC32",
                hopLe && bangHoaDon.getRowCount() == 1
                        && layBang(trangThongKe, "bangBanChay").getRowCount() == 1,
                "cashier and invoice filters, total=29490000");
        dieuKhien.dangXuat();
        thaoTacHopThoai("first", "Đổi mật khẩu", "Khac12345", "Khac12345");
        dangNhapThu("hoang", "MatKhau02");
        if (loiHopThoai != null)
            throw new AssertionError(loiHopThoai);
        giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
        giaoDienChinh.chuyenTrang("STAFF");
        kiemTra("TC33",dieuKhien.layNguoiDangNhap()!=null && !dieuKhien.laQuanLy() && layTruong(giaoDienChinh,"trangHienTai").equals("DASHBOARD")
                && !((JButton)((java.util.Map<?,?>)layTruong(giaoDienChinh,"cacNutChuyenTrang")).get("STAFF")).isVisible()
                && dieuKhien.layDichVuTaiKhoan().dangNhap("hoang","Khac12345").layTenDangNhap().equals("hoang"),
                "first login, new password, restricted menu and direct navigation");
        chupManHinh("regular");
        thaoTacHopThoai("personal", "Đổi mật khẩu", "Khac12345", "DaDoi12345", "DaDoi12345");
        Timer henGioXacNhan = new Timer(100, suKien -> {
            for (Window cuaSo : Window.getWindows())
                if (cuaSo instanceof JDialog hopThoai && hopThoai.isShowing()
                        && hopThoai.getContentPane().getComponent(0) instanceof JOptionPane khungChua
                        && "Đã đổi mật khẩu.".equals(khungChua.getMessage()))
                    hopThoai.dispose();
        });
        henGioXacNhan.start();
        try {
            goiHam(giaoDienChinh, "doiMatKhauCaNhan");
        } finally {
            henGioXacNhan.stop();
        }
        if (loiHopThoai != null)
            throw new AssertionError(loiHopThoai);
        kiemTra("TC34",
                biTuChoi(AuthenticationException.class,
                        () -> dieuKhien.layDichVuTaiKhoan().dangNhap("hoang", "Khac12345"))
                        && dieuKhien.layDichVuTaiKhoan().dangNhap("hoang", "DaDoi12345").layVaiTro()
                                == Role.EMPLOYEE,
                "self-service password change on Swing");
        dieuKhien.dangXuat();
        dangNhapThu("admin", "admin123");
        giaoDienChinh = (MainLayout) layTruong(cuaSoChinh, "giaoDienChinh");
        giaoDienChinh.chuyenTrang("STAFF");
        trangNhanVien = layTruong(giaoDienChinh, "trangNhanVien");
        dieuKhien.layDichVuTaiKhoan().datTrangThaiKhoa("linh", true);
        goiHam(trangNhanVien, "taiDuLieu");
        ((JComboBox<?>) layTruong(trangNhanVien, "locVaiTro")).setSelectedIndex(2);
        ((JComboBox<?>) layTruong(trangNhanVien, "locTrangThai")).setSelectedIndex(3);
        bang = layBang(trangNhanVien, "bang");
        bang.setRowSelectionInterval(0, 0);
        chupManHinh("locked");
        kiemTra("TC35",
                bang.getRowCount() == 1 && bang.getValueAt(0, 1).equals("linh")
                        && ((JButton) layTruong(trangNhanVien, "nutKhoa")).getText().equals("Mở khóa"),
                "filter employees by role and locked status");
    }

    public static void main(String[] thamSo) throws Exception {
        if (!Files.exists(Path.of("../.isolated-tech-check")) || Files.exists(Path.of("data"))
                || !Path.of("").toAbsolutePath().getFileName().toString().equals("staff"))
            throw new IllegalStateException();
        kiemTraNghiepVu();
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        UIManager.put("Label.font", util.UIStyle.CHU_THUONG);
        SwingUtilities.invokeAndWait(() -> {
            try {
                kiemTraGiaoDien();
            } catch (Exception loi) {
                throw new RuntimeException(loi);
            } finally {
                for (Window cuaSo : Window.getWindows())
                    cuaSo.dispose();
            }
        });
    }
}
