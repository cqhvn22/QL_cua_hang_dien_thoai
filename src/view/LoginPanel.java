package view;

import controller.AppController;
import exception.AuthenticationException;
import exception.ValidationException;
import model.User;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final AppController dieuKhien;
    private JTextField oTenDangNhap;
    private JPasswordField oMatKhau;
    private JLabel nhanLoi;

    public LoginPanel(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new GridBagLayout());
        setBackground(UIStyle.NEN_THANH_BEN);

        JPanel the = new JPanel();
        the.setLayout(new BoxLayout(the, BoxLayout.Y_AXIS));
        the.setBackground(Color.WHITE);
        the.setBorder(
                new CompoundBorder(new LineBorder(UIStyle.MAU_VIEN, 1, true), new EmptyBorder(24, 22, 24, 22)));
        the.setPreferredSize(new Dimension(311, 396));

        JLabel nhanLogo = new JLabel("TECHSTORE");
        nhanLogo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        nhanLogo.setForeground(UIStyle.MAU_CHINH);
        nhanLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nhanPhu = new JLabel("Quản lý cửa hàng điện thoại");
        nhanPhu.setFont(UIStyle.CHU_THUONG);
        nhanPhu.setForeground(UIStyle.MAU_CHU_PHU);
        nhanPhu.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nhanTieuDe = new JLabel("ĐĂNG NHẬP");
        nhanTieuDe.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_CHINH);
        nhanTieuDe.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Căn nhãn theo mép trái ô nhập.
        JLabel nhanDangNhap = new JLabel("Tên đăng nhập:");
        nhanDangNhap.setFont(UIStyle.CHU_DAM);
        nhanDangNhap.setForeground(UIStyle.MAU_CHU_CHINH);
        nhanDangNhap.setHorizontalAlignment(SwingConstants.LEFT);
        nhanDangNhap.setAlignmentX(Component.CENTER_ALIGNMENT);
        nhanDangNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        oTenDangNhap = UIStyle.taoONhap();
        oTenDangNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        oTenDangNhap.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nhanMatKhau = new JLabel("Mật khẩu:");
        nhanMatKhau.setFont(UIStyle.CHU_DAM);
        nhanMatKhau.setForeground(UIStyle.MAU_CHU_CHINH);
        nhanMatKhau.setHorizontalAlignment(SwingConstants.LEFT);
        nhanMatKhau.setAlignmentX(Component.CENTER_ALIGNMENT);
        nhanMatKhau.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        oMatKhau = UIStyle.taoOMatKhau();
        oMatKhau.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        oMatKhau.setAlignmentX(Component.CENTER_ALIGNMENT);

        nhanLoi = new JLabel(" ");
        nhanLoi.setFont(UIStyle.CHU_NHO);
        nhanLoi.setForeground(UIStyle.MAU_CANH_BAO);
        nhanLoi.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton nutDangNhap = UIStyle.taoNutChinh("Đăng nhập");
        nutDangNhap.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nutDangNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        nutDangNhap.setAlignmentX(Component.CENTER_ALIGNMENT);

        nutDangNhap.addActionListener(suKien -> xuLyDangNhap());
        oMatKhau.addActionListener(suKien -> xuLyDangNhap());
        oTenDangNhap.addActionListener(suKien -> xuLyDangNhap());

        the.add(nhanLogo);
        the.add(Box.createVerticalStrut(4));
        the.add(nhanPhu);
        the.add(Box.createVerticalStrut(25));
        the.add(nhanTieuDe);
        the.add(Box.createVerticalStrut(20));
        the.add(nhanDangNhap);
        the.add(Box.createVerticalStrut(5));
        the.add(oTenDangNhap);
        the.add(Box.createVerticalStrut(15));
        the.add(nhanMatKhau);
        the.add(Box.createVerticalStrut(5));
        the.add(oMatKhau);
        the.add(Box.createVerticalStrut(10));
        the.add(nhanLoi);
        the.add(Box.createVerticalStrut(15));
        the.add(nutDangNhap);

        the.setMinimumSize(new Dimension(305, 390));
        JPanel noiDung = new JPanel(new GridBagLayout()) {
            public void doLayout() {
                int chieuRong = Math.max(305, Math.min(396, getWidth() - 20));
                the.setBounds((getWidth() - chieuRong) / 2, (getHeight() - 396) / 2, chieuRong, 396);
            }
            public Dimension getPreferredSize() {
                return new Dimension(310, 410);
            }
        };
        noiDung.setBackground(UIStyle.NEN_THANH_BEN);
        noiDung.add(the);
        JScrollPane khungChua = new JScrollPane(noiDung);
        khungChua.setBorder(null);
        khungChua.getVerticalScrollBar().setUnitIncrement(25);
        setLayout(new BorderLayout());
        add(khungChua);
    }

    private void xuLyDangNhap() {
        String tenDangNhap = oTenDangNhap.getText().trim();
        String matKhau = new String(oMatKhau.getPassword()).trim();

        try {
            User nguoiDung;
            try {
                nguoiDung = dieuKhien.layDichVuTaiKhoan().dangNhap(tenDangNhap, matKhau);
            } catch (service.UserService.TemporaryPassword yeuCauDoiMatKhau) {
                nguoiDung = AccountForms.doiMatKhau(this, dieuKhien.layDichVuTaiKhoan(), tenDangNhap, matKhau);
                if (nguoiDung == null) {
                    xoaThongTinNhap();
                    return;
                }
            }
            oMatKhau.setText("");
            nhanLoi.setText(" ");
            dieuKhien.khiDangNhapThanhCong(nguoiDung);
        } catch (ValidationException | AuthenticationException loi) {
            nhanLoi.setText(loi.getMessage());
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
        } catch (Exception loi) {
            nhanLoi.setText("Lỗi hệ thống: " + loi.getMessage());
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void xoaThongTinNhap() {
        oTenDangNhap.setText("");
        oMatKhau.setText("");
        nhanLoi.setText(" ");
    }
}
