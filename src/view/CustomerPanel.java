package view;

import controller.AppController;
import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Customer;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {
    private final AppController dieuKhien;

    private JTable bangKhachHang;
    private DefaultTableModel duLieuBang;

    private JTextField oTimKiem;
    private JTextField oMa;
    private JTextField oTen;
    private JTextField oSoDienThoai;
    private JTextField oEmail;
    private JTextField oDiaChi;

    private JButton nutThem;
    private JButton nutSua;
    private JButton nutXoa;
    private JButton nutLamMoi;

    public CustomerPanel(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(12, 10));
        setBackground(UIStyle.NEN_CHINH);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel thanhCongCu = new JPanel(new BorderLayout(10, 10));
        thanhCongCu.setOpaque(false);

        JLabel nhanTieuDe = new JLabel("Khách hàng");
        nhanTieuDe.setFont(UIStyle.CHU_TIEU_DE);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_CHINH);

        JPanel khungTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        khungTimKiem.setOpaque(false);

        oTimKiem = UIStyle.taoONhap();
        oTimKiem.setPreferredSize(new Dimension(172, 36));
        oTimKiem.setToolTipText("Tìm kiếm theo mã, tên hoặc số điện thoại...");

        JButton nutTimKiem = UIStyle.taoNutPhu("Tìm kiếm");
        nutTimKiem.addActionListener(suKien -> timKhachHang());
        oTimKiem.addActionListener(suKien -> timKhachHang());

        JButton nutTaiLai = UIStyle.taoNutPhu("Tất cả");
        nutTaiLai.addActionListener(suKien -> {
            oTimKiem.setText("");
            taiDuLieu();
        });

        khungTimKiem.add(oTimKiem);
        khungTimKiem.add(nutTimKiem);
        khungTimKiem.add(nutTaiLai);

        thanhCongCu.add(nhanTieuDe, BorderLayout.WEST);
        thanhCongCu.add(khungTimKiem, BorderLayout.EAST);
        add(Page.taoThanhCongCu(nhanTieuDe, khungTimKiem, 850), BorderLayout.NORTH);

        JPanel noiDungChinh = new JPanel(null) {
            public void doLayout() {
                int chieuRong = getWidth(), chieuCao = getHeight();
                boolean xepDoc = chieuRong < 810;
                int kichThuocMauNhap = xepDoc ? 440 : Math.min(336, chieuRong / 3);
                getComponent(0).setBounds(
                        0, 0, xepDoc ? chieuRong : kichThuocMauNhap, xepDoc ? kichThuocMauNhap : chieuCao);
                getComponent(1).setBounds(xepDoc ? 0 : kichThuocMauNhap + 12,
                        xepDoc ? kichThuocMauNhap + 12 : 0,
                        xepDoc ? chieuRong : chieuRong - kichThuocMauNhap - 12,
                        xepDoc ? chieuCao - kichThuocMauNhap - 12 : chieuCao);
            }
        };
        noiDungChinh.setOpaque(false);

        JPanel khungBieuMau = UIStyle.taoKhung();
        khungBieuMau.setLayout(new BoxLayout(khungBieuMau, BoxLayout.Y_AXIS));
        khungBieuMau.setPreferredSize(new Dimension(310, 0));

        JLabel nhanBieuMau = new JLabel("Thông tin khách hàng");
        nhanBieuMau.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanBieuMau.setForeground(UIStyle.MAU_CHINH);
        nhanBieuMau.setAlignmentX(Component.LEFT_ALIGNMENT);

        oMa = UIStyle.taoONhap();
        oTen = UIStyle.taoONhap();
        oSoDienThoai = UIStyle.taoONhap();
        oEmail = UIStyle.taoONhap();
        oDiaChi = UIStyle.taoONhap();

        khungBieuMau.add(nhanBieuMau);
        khungBieuMau.add(Box.createVerticalStrut(15));
        themOThongTin(khungBieuMau, "Mã khách hàng: *", oMa);
        themOThongTin(khungBieuMau, "Họ và tên: *", oTen);
        themOThongTin(khungBieuMau, "Số điện thoại: *", oSoDienThoai);
        themOThongTin(khungBieuMau, "Email liên hệ:", oEmail);
        themOThongTin(khungBieuMau, "Địa chỉ:", oDiaChi);
        khungBieuMau.add(Box.createVerticalStrut(15));

        JPanel luoiNut = new JPanel(new GridLayout(2, 2, 8, 8));
        luoiNut.setOpaque(false);
        luoiNut.setAlignmentX(LEFT_ALIGNMENT);
        luoiNut.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        nutThem = UIStyle.taoNutChinh("+ Thêm mới");
        nutSua = UIStyle.taoNutPhu("Cập nhật");
        nutXoa = UIStyle.taoNutCanhBao("Xóa");
        nutLamMoi = UIStyle.taoNutPhu("Làm mới");

        nutThem.addActionListener(suKien -> themKhachHang());
        nutSua.addActionListener(suKien -> suaKhachHang());
        nutXoa.addActionListener(suKien -> xoaKhachHang());
        nutLamMoi.addActionListener(suKien -> xoaTrang());

        luoiNut.add(nutThem);
        luoiNut.add(nutSua);
        luoiNut.add(nutXoa);
        luoiNut.add(nutLamMoi);

        khungBieuMau.add(luoiNut);

        noiDungChinh.add(khungBieuMau, BorderLayout.WEST);

        JPanel khungBang = UIStyle.taoKhung();
        khungBang.setLayout(new BorderLayout(10, 10));

        String[] soCotMacDinh = {"Mã KH", "Họ và tên", "Số điện thoại", "Email", "Địa chỉ"};
        duLieuBang = new DefaultTableModel(soCotMacDinh, 0) {
            @Override
            public boolean isCellEditable(int dong, int chiSoCot) {
                return false;
            }
        };

        bangKhachHang = new JTable(duLieuBang);
        UIStyle.dinhDangBang(bangKhachHang);
        bangKhachHang.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                chonKhachTrongBang();
            }
        });

        khungBang.add(new JScrollPane(bangKhachHang), BorderLayout.CENTER);
        noiDungChinh.add(khungBang, BorderLayout.CENTER);

        add(noiDungChinh, BorderLayout.CENTER);
    }

    private void themOThongTin(JPanel khungCha, String noiDungNhan, JComponent truong) {
        JLabel nhan = new JLabel(noiDungNhan);
        nhan.setFont(UIStyle.CHU_DAM);
        nhan.setForeground(UIStyle.MAU_CHU_CHINH);
        nhan.setLabelFor(truong);
        nhan.setAlignmentX(Component.LEFT_ALIGNMENT);

        truong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        truong.setAlignmentX(Component.LEFT_ALIGNMENT);

        khungCha.add(nhan);
        khungCha.add(Box.createVerticalStrut(3));
        khungCha.add(truong);
        khungCha.add(Box.createVerticalStrut(5));
    }

    public void taiDuLieu() {
        capNhatQuyen();
        xoaTrang();
        oTimKiem.setText("");
        duLieuBang.setRowCount(0);
        List<Customer> dsKhachHang = dieuKhien.layDichVuKhachHang().layDanhSachKhachHang();
        for (Customer khachHang : dsKhachHang) {
            duLieuBang.addRow(new Object[] {khachHang.layMa(), khachHang.layTen(), khachHang.laySoDienThoai(),
                    khachHang.layEmail() != null ? khachHang.layEmail() : "",
                    khachHang.layDiaChi() != null ? khachHang.layDiaChi() : ""});
        }
    }

    public void capNhatQuyen() {
        boolean laQuanLy = dieuKhien.laQuanLy();
        nutXoa.setEnabled(laQuanLy);
        nutXoa.setToolTipText(laQuanLy ? "Xóa khách hàng" : "Chỉ Quản lý mới có quyền xóa khách hàng");
    }

    private void timKhachHang() {
        String tuKhoa = oTimKiem.getText().trim();
        duLieuBang.setRowCount(0);
        List<Customer> dsKhachHang = dieuKhien.layDichVuKhachHang().timKhachHang(tuKhoa);
        for (Customer khachHang : dsKhachHang) {
            duLieuBang.addRow(new Object[] {khachHang.layMa(), khachHang.layTen(), khachHang.laySoDienThoai(),
                    khachHang.layEmail() != null ? khachHang.layEmail() : "",
                    khachHang.layDiaChi() != null ? khachHang.layDiaChi() : ""});
        }
    }

    private void chonKhachTrongBang() {
        int dongDaChon = bangKhachHang.getSelectedRow();
        if (dongDaChon >= 0) {
            String ma = (String) duLieuBang.getValueAt(dongDaChon, 0);
            try {
                Customer khachHang = dieuKhien.layDichVuKhachHang().timKhachTheoMa(ma);
                oMa.setText(khachHang.layMa());
                oMa.setEnabled(false); // Giữ nguyên mã khi sửa.
                oTen.setText(khachHang.layTen());
                oSoDienThoai.setText(khachHang.laySoDienThoai());
                oEmail.setText(khachHang.layEmail() != null ? khachHang.layEmail() : "");
                oDiaChi.setText(khachHang.layDiaChi() != null ? khachHang.layDiaChi() : "");
            } catch (NotFoundException loi) {
                JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void themKhachHang() {
        try {
            String ma = oMa.getText().trim();
            String ten = oTen.getText().trim();
            String soDienThoai = oSoDienThoai.getText().trim();
            String diaChiEmail = oEmail.getText().trim();
            String diaChi = oDiaChi.getText().trim();

            Customer khachHang = new Customer(ma, ten, soDienThoai, diaChiEmail, diaChi);
            dieuKhien.layDichVuKhachHang().themKhachHang(khachHang);

            JOptionPane.showMessageDialog(
                    this, "Thêm khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            xoaTrang();
            taiDuLieu();
        } catch (ValidationException | DuplicateIdException loi) {
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception loi) {
            JOptionPane.showMessageDialog(
                    this, "Lỗi: " + loi.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaKhachHang() {
        try {
            String ma = oMa.getText().trim();
            if (ma.isEmpty()) {
                throw new ValidationException("Vui lòng chọn một khách hàng từ bảng để cập nhật!");
            }
            String ten = oTen.getText().trim();
            String soDienThoai = oSoDienThoai.getText().trim();
            String diaChiEmail = oEmail.getText().trim();
            String diaChi = oDiaChi.getText().trim();

            Customer khachHang = new Customer(ma, ten, soDienThoai, diaChiEmail, diaChi);
            dieuKhien.layDichVuKhachHang().suaKhachHang(khachHang);

            JOptionPane.showMessageDialog(this, "Cập nhật thông tin khách hàng thành công!", "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            xoaTrang();
            taiDuLieu();
        } catch (ValidationException | NotFoundException loi) {
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi cập nhật", JOptionPane.WARNING_MESSAGE);
        } catch (Exception loi) {
            JOptionPane.showMessageDialog(
                    this, "Lỗi: " + loi.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaKhachHang() {
        if (!dieuKhien.laQuanLy()) {
            JOptionPane.showMessageDialog(this, "Chỉ tài khoản Quản lý mới có quyền xóa khách hàng!",
                    "Không có quyền", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String ma = oMa.getText().trim();
        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn khách hàng cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa khách hàng [" + ma + " - " + oTen.getText() + "] không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (xacNhan == JOptionPane.YES_OPTION) {
            try {
                dieuKhien.layDichVuKhachHang().xoaKhachHang(ma);
                JOptionPane.showMessageDialog(
                        this, "Đã xóa khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                xoaTrang();
                taiDuLieu();
            } catch (Exception loi) {
                JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xoaTrang() {
        oMa.setText("");
        oMa.setEnabled(true);
        oTen.setText("");
        oSoDienThoai.setText("");
        oEmail.setText("");
        oDiaChi.setText("");
        bangKhachHang.clearSelection();
    }
}
