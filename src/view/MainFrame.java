package view;

import controller.AppController;
import model.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final AppController dieuKhien;

    private CardLayout boCucChinh;
    private JPanel khungChinh;

    private LoginPanel trangDangNhap;
    private MainLayout giaoDienChinh;

    public MainFrame(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        this.dieuKhien.datCuaSoChinh(this);
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setTitle("Hệ Thống Quản Lý Cửa Hàng Điện Thoại - TechStore");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle vungHienThi = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(vungHienThi.width, 1360), Math.min(vungHienThi.height, 850));
        setMinimumSize(new Dimension(Math.min(355, vungHienThi.width), Math.min(320, vungHienThi.height)));
        setLocationRelativeTo(null);

        // Chuyển giữa trang đăng nhập và màn hình chính.
        boCucChinh = new CardLayout();
        khungChinh = new JPanel(boCucChinh);

        trangDangNhap = new LoginPanel(dieuKhien);
        giaoDienChinh = new MainLayout(dieuKhien);

        khungChinh.add(trangDangNhap, "LOGIN");
        khungChinh.add(giaoDienChinh, "MAIN");

        setContentPane(khungChinh);

        hienManHinh("LOGIN");
    }

    public void hienManHinh(String tenTrang) {
        if ("LOGIN".equalsIgnoreCase(tenTrang)) {
            trangDangNhap.xoaThongTinNhap();
            if (giaoDienChinh.isVisible()) {
                khungChinh.remove(giaoDienChinh);
                giaoDienChinh = new MainLayout(dieuKhien);
                khungChinh.add(giaoDienChinh, "MAIN");
                khungChinh.revalidate();
            }
        }
        boCucChinh.show(khungChinh, tenTrang);
    }

    public void khiDangNhapThanhCong(User nguoiDung) {
        giaoDienChinh.capNhatNguoiDung(nguoiDung);
        boCucChinh.show(khungChinh, "MAIN");
    }
}
