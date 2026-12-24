package view;

import exception.ValidationException;
import model.Role;
import model.User;
import service.UserService;
import service.UserService.Profile;
import util.UIStyle;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

final class AccountForms {
    private final JPanel cacTruong = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JPanel noiDung = new JPanel(new BorderLayout(0, 10));
    private final JPasswordField oMatKhau = UIStyle.taoOMatKhau();
    private final JPasswordField oXacNhan = UIStyle.taoOMatKhau();

    private AccountForms() {
        cacTruong.setOpaque(false);
        noiDung.add(cacTruong, BorderLayout.CENTER);
    }

    private void themTruong(String nhan, JComponent duLieuNhap) {
        JLabel chuThich = new JLabel(nhan);
        chuThich.setFont(UIStyle.CHU_DAM);
        chuThich.setLabelFor(duLieuNhap);
        JPanel dong = new JPanel(new BorderLayout(0, 3));
        duLieuNhap.setPreferredSize(new Dimension(300, 34));
        dong.add(chuThich, BorderLayout.NORTH);
        dong.add(duLieuNhap);
        cacTruong.add(dong);
    }

    private JTextField themONhap(String nhan, String giaTri) {
        JTextField oNhap = UIStyle.taoONhap();
        oNhap.setText(giaTri);
        themTruong(nhan, oNhap);
        return oNhap;
    }

    private void themOMatKhau(boolean matKhauTam) {
        themTruong(matKhauTam ? "Mật khẩu tạm *" : "Mật khẩu mới *", oMatKhau);
        themTruong("Nhập lại mật khẩu *", oXacNhan);
        JLabel goiY = new JLabel(matKhauTam ? "<html>Dùng 8 đến 128 ký tự. Người nhận phải đổi<br>mật khẩu tạm "
                                              + "khi đăng nhập.</html>"
                                            : "Dùng 8 đến 128 ký tự, khác mật khẩu cũ.");
        goiY.setForeground(UIStyle.MAU_CHU_PHU);
        noiDung.add(goiY, BorderLayout.SOUTH);
    }

    private String layMatKhauDaXacNhan() throws ValidationException {
        char[] matKhauLanDau = oMatKhau.getPassword(), matKhauNhapLai = oXacNhan.getPassword();
        try {
            if (!Arrays.equals(matKhauLanDau, matKhauNhapLai))
                throw new ValidationException("Hai lần nhập mật khẩu chưa khớp.");
            return new String(matKhauLanDau);
        } finally {
            Arrays.fill(matKhauLanDau, ' ');
            Arrays.fill(matKhauNhapLai, ' ');
        }
    }

    @FunctionalInterface
    private interface Submit {
        void luu() throws Exception;
    }

    private boolean hienHopThoai(Component khungCha, String tieuDe, String thaoTac, Submit khiLuu) {
        Rectangle vungHienThi = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        JScrollPane khungCuon = new JScrollPane(noiDung);
        khungCuon.setBorder(null);
        khungCuon.getVerticalScrollBar().setUnitIncrement(24);
        khungCuon.setPreferredSize(new Dimension(Math.min(365, vungHienThi.width - 75),
                Math.min(noiDung.getPreferredSize().height + 4, Math.max(135, vungHienThi.height - 155))));
        Object[] luaChon = {thaoTac, "Hủy"};
        try {
            while (JOptionPane.showOptionDialog(khungCha, khungCuon, tieuDe, JOptionPane.DEFAULT_OPTION,
                           JOptionPane.PLAIN_MESSAGE, null, luaChon, thaoTac)
                    == 0) {
                try {
                    khiLuu.luu();
                    return true;
                } catch (Exception loi) {
                    JOptionPane.showMessageDialog(
                            khungCha, loi.getMessage(), "Chưa lưu thay đổi", JOptionPane.WARNING_MESSAGE);
                }
            }
            return false;
        } finally {
            oMatKhau.setText("");
            oXacNhan.setText("");
        }
    }

    static String nhapHoSo(Component khungCha, UserService xuLyTaiKhoan, Profile hoSo, boolean baoVeVaiTro) {
        boolean taoMoi = hoSo == null;
        AccountForms bieuMau = new AccountForms();
        JTextField oTenDangNhap = bieuMau.themONhap("Tên đăng nhập *", taoMoi ? "" : hoSo.tenDangNhap());
        oTenDangNhap.setEditable(taoMoi);
        JTextField oHoTen = bieuMau.themONhap("Họ và tên *", taoMoi ? "" : hoSo.hoTen());
        JTextField oDienThoai = bieuMau.themONhap("Số điện thoại", taoMoi ? "" : hoSo.soDienThoai());
        JTextField diaChiEmail = bieuMau.themONhap("Email", taoMoi ? "" : hoSo.diaChiEmail());
        JComboBox<String> chonVaiTro = UIStyle.taoDanhSachChon(new String[] {"Nhân viên", "Quản lý"});
        chonVaiTro.setSelectedIndex(!taoMoi && hoSo.vaiTro() == Role.ADMIN ? 1 : 0);
        chonVaiTro.setEnabled(!baoVeVaiTro);
        bieuMau.themTruong("Vai trò *", chonVaiTro);
        if (taoMoi)
            bieuMau.themOMatKhau(true);
        boolean hopLe = bieuMau.hienHopThoai(
                khungCha, taoMoi ? "Thêm nhân viên" : "Sửa hồ sơ", taoMoi ? "Tạo tài khoản" : "Lưu", () -> {
                    Role quyen = chonVaiTro.getSelectedIndex() == 1 ? Role.ADMIN : Role.EMPLOYEE;
                    if (taoMoi)
                        xuLyTaiKhoan.taoTaiKhoan(oTenDangNhap.getText(), bieuMau.layMatKhauDaXacNhan(),
                                oHoTen.getText(), oDienThoai.getText(), diaChiEmail.getText(), quyen);
                    else
                        xuLyTaiKhoan.capNhatHoSo(hoSo.tenDangNhap(), oHoTen.getText(), oDienThoai.getText(),
                                diaChiEmail.getText(), quyen);
                });
        return hopLe ? oTenDangNhap.getText().strip() : null;
    }

    static boolean capLaiMatKhau(Component khungCha, UserService xuLyTaiKhoan, String tenDangNhap) {
        AccountForms bieuMau = new AccountForms();
        bieuMau.themOMatKhau(true);
        return bieuMau.hienHopThoai(khungCha, "Đặt lại mật khẩu cho " + tenDangNhap, "Đặt lại",
                () -> xuLyTaiKhoan.datLaiMatKhau(tenDangNhap, bieuMau.layMatKhauDaXacNhan()));
    }

    // Phải đổi mật khẩu tạm trước khi mở màn hình chính.
    static User doiMatKhau(
            Component khungCha, UserService xuLyTaiKhoan, String tenDangNhap, String matKhauTam) {
        AccountForms bieuMau = new AccountForms();
        JPasswordField oMatKhauCu = UIStyle.taoOMatKhau();
        if (matKhauTam == null)
            bieuMau.themTruong("Mật khẩu hiện tại *", oMatKhauCu);
        bieuMau.themOMatKhau(false);
        User[] ketQua = new User[1];
        try {
            bieuMau.hienHopThoai(khungCha, matKhauTam == null ? "Đổi mật khẩu" : "Hãy thay mật khẩu tạm",
                    "Đổi mật khẩu", () -> {
                        String matKhauHienTai =
                                matKhauTam != null ? matKhauTam : new String(oMatKhauCu.getPassword());
                        ketQua[0] = xuLyTaiKhoan.doiMatKhau(
                                tenDangNhap, matKhauHienTai, bieuMau.layMatKhauDaXacNhan());
                    });
            return ketQua[0];
        } finally {
            oMatKhauCu.setText("");
        }
    }
}
