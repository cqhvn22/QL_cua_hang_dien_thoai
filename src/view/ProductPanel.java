package view;

import controller.AppController;
import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Product;
import util.FormatUtil;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductPanel extends JPanel {
    private final AppController dieuKhien;

    private JTable bangSanPham;
    private DefaultTableModel duLieuBang;

    private JTextField oTimKiem;
    private JTextField oMa;
    private JTextField oTen;
    private JComboBox<String> chonHang;
    private JTextField oGiaBan;
    private JTextField oGiaVon;
    private JTextField oTonKho;
    private JTextField oMoTa;

    private JButton nutThem;
    private JButton nutSua;
    private JButton nutXoa;
    private JButton nutLamMoi;

    private static final String[] DANH_SACH_HANG = {
            "Apple", "Samsung", "Xiaomi", "OPPO", "Vivo", "Realme", "ASUS", "Sony", "Khác"};

    public ProductPanel(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(12, 10));
        setBackground(UIStyle.NEN_CHINH);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel thanhCongCu = new JPanel(new BorderLayout(10, 10));
        thanhCongCu.setOpaque(false);

        JLabel nhanTieuDe = new JLabel("Sản phẩm");
        nhanTieuDe.setFont(UIStyle.CHU_TIEU_DE);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_CHINH);

        JPanel khungTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        khungTimKiem.setOpaque(false);

        oTimKiem = UIStyle.taoONhap();
        oTimKiem.setPreferredSize(new Dimension(172, 36));
        oTimKiem.setToolTipText("Tìm kiếm theo mã, tên hoặc hãng...");

        JButton nutTimKiem = UIStyle.taoNutPhu("Tìm kiếm");
        nutTimKiem.addActionListener(suKien -> timSanPham());
        oTimKiem.addActionListener(suKien -> timSanPham());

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
                int kichThuocMauNhap = xepDoc ? 560 : Math.min(336, chieuRong / 3);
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

        JLabel nhanBieuMau = new JLabel("Thông tin sản phẩm");
        nhanBieuMau.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanBieuMau.setForeground(UIStyle.MAU_CHINH);
        nhanBieuMau.setAlignmentX(Component.LEFT_ALIGNMENT);

        oMa = UIStyle.taoONhap();
        oTen = UIStyle.taoONhap();
        chonHang = UIStyle.taoDanhSachChon(DANH_SACH_HANG);
        chonHang.setEditable(true);
        oGiaBan = UIStyle.taoONhap();
        oGiaVon = UIStyle.taoONhap();
        oTonKho = UIStyle.taoONhap();
        oMoTa = UIStyle.taoONhap();
        UIStyle.dinhDangONhapTien(oGiaBan);
        UIStyle.dinhDangONhapTien(oGiaVon);

        khungBieuMau.add(nhanBieuMau);
        khungBieuMau.add(Box.createVerticalStrut(12));
        themOThongTin(khungBieuMau, "Mã sản phẩm: *", oMa);
        themOThongTin(khungBieuMau, "Tên điện thoại: *", oTen);
        themOThongTin(khungBieuMau, "Hãng sản xuất: *", chonHang);
        themOThongTin(khungBieuMau, "Giá bán (VNĐ): *", oGiaBan);
        themOThongTin(khungBieuMau, "Giá nhập (VNĐ): *", oGiaVon);
        themOThongTin(khungBieuMau, "Số lượng tồn: *", oTonKho);
        themOThongTin(khungBieuMau, "Mô tả cấu hình:", oMoTa);
        khungBieuMau.add(Box.createVerticalStrut(10));

        JPanel luoiNut = new JPanel(new GridLayout(2, 2, 8, 8));
        luoiNut.setOpaque(false);
        luoiNut.setAlignmentX(LEFT_ALIGNMENT);
        luoiNut.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        nutThem = UIStyle.taoNutChinh("+ Thêm mới");
        nutSua = UIStyle.taoNutPhu("Cập nhật");
        nutXoa = UIStyle.taoNutCanhBao("Xóa");
        nutLamMoi = UIStyle.taoNutPhu("Làm mới");

        nutThem.addActionListener(suKien -> themSanPham());
        nutSua.addActionListener(suKien -> suaSanPham());
        nutXoa.addActionListener(suKien -> xoaSanPham());
        nutLamMoi.addActionListener(suKien -> xoaTrang());

        luoiNut.add(nutThem);
        luoiNut.add(nutSua);
        luoiNut.add(nutXoa);
        luoiNut.add(nutLamMoi);

        khungBieuMau.add(luoiNut);

        noiDungChinh.add(khungBieuMau, BorderLayout.WEST);

        JPanel khungBang = UIStyle.taoKhung();
        khungBang.setLayout(new BorderLayout(10, 10));

        String[] soCotMacDinh = {"Mã SP", "Tên điện thoại", "Hãng", "Giá bán", "Giá nhập", "Tồn kho"};
        duLieuBang = new DefaultTableModel(soCotMacDinh, 0) {
            @Override
            public boolean isCellEditable(int dong, int chiSoCot) {
                return false;
            }
        };

        bangSanPham = new JTable(duLieuBang);
        UIStyle.dinhDangBang(bangSanPham);
        bangSanPham.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                chonSanPhamTrongBang();
            }
        });

        khungBang.add(new JScrollPane(bangSanPham), BorderLayout.CENTER);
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
        List<Product> dsSanPham = dieuKhien.layDichVuSanPham().layDanhSachSanPham();
        for (Product sanPham : dsSanPham) {
            duLieuBang.addRow(new Object[] {sanPham.layMa(), sanPham.layTen(), sanPham.layHang(),
                    FormatUtil.dinhDangTien(sanPham.layGiaBan()), FormatUtil.dinhDangTien(sanPham.layGiaVon()),
                    sanPham.laySoLuongTon()});
        }
    }

    public void capNhatQuyen() {
        boolean laQuanLy = dieuKhien.laQuanLy();
        nutXoa.setEnabled(laQuanLy);
        nutXoa.setToolTipText(laQuanLy ? "Xóa sản phẩm" : "Chỉ Quản lý mới có quyền xóa sản phẩm");
    }

    private void timSanPham() {
        String tuKhoa = oTimKiem.getText().trim();
        duLieuBang.setRowCount(0);
        List<Product> dsSanPham = dieuKhien.layDichVuSanPham().timSanPham(tuKhoa);
        for (Product sanPham : dsSanPham) {
            duLieuBang.addRow(new Object[] {sanPham.layMa(), sanPham.layTen(), sanPham.layHang(),
                    FormatUtil.dinhDangTien(sanPham.layGiaBan()), FormatUtil.dinhDangTien(sanPham.layGiaVon()),
                    sanPham.laySoLuongTon()});
        }
    }

    private void chonSanPhamTrongBang() {
        int dongDaChon = bangSanPham.getSelectedRow();
        if (dongDaChon >= 0) {
            String ma = (String) duLieuBang.getValueAt(dongDaChon, 0);
            try {
                Product sanPham = dieuKhien.layDichVuSanPham().timSanPhamTheoMa(ma);
                oMa.setText(sanPham.layMa());
                oMa.setEnabled(false); // Giữ nguyên mã khi sửa.
                oTen.setText(sanPham.layTen());
                chonHang.setSelectedItem(sanPham.layHang());
                oGiaBan.setText(String.valueOf((long) sanPham.layGiaBan()));
                oGiaVon.setText(String.valueOf((long) sanPham.layGiaVon()));
                oTonKho.setText(String.valueOf(sanPham.laySoLuongTon()));
                oMoTa.setText(sanPham.layMoTa() != null ? sanPham.layMoTa() : "");
            } catch (NotFoundException loi) {
                JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void themSanPham() {
        try {
            String ma = oMa.getText().trim();
            String ten = oTen.getText().trim();
            String hang =
                    chonHang.getSelectedItem() != null ? chonHang.getSelectedItem().toString().trim() : "";
            double giaBan = ValidationUtil.kiemTraSoKhongAm(oGiaBan.getText(), "Giá bán");
            double giaVon = ValidationUtil.kiemTraSoKhongAm(oGiaVon.getText(), "Giá nhập");
            int tonKho = ValidationUtil.kiemTraSoNguyenKhongAm(oTonKho.getText(), "Số lượng tồn");
            String moTa = oMoTa.getText().trim();

            Product sanPham = new Product(ma, ten, hang, giaBan, giaVon, tonKho, moTa);
            dieuKhien.layDichVuSanPham().themSanPham(sanPham);

            JOptionPane.showMessageDialog(
                    this, "Thêm sản phẩm mới thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            xoaTrang();
            taiDuLieu();
        } catch (ValidationException | DuplicateIdException loi) {
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception loi) {
            JOptionPane.showMessageDialog(
                    this, "Lỗi: " + loi.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaSanPham() {
        try {
            String ma = oMa.getText().trim();
            if (ma.isEmpty()) {
                throw new ValidationException("Vui lòng chọn một sản phẩm từ bảng để cập nhật!");
            }
            String ten = oTen.getText().trim();
            String hang =
                    chonHang.getSelectedItem() != null ? chonHang.getSelectedItem().toString().trim() : "";
            double giaBan = ValidationUtil.kiemTraSoKhongAm(oGiaBan.getText(), "Giá bán");
            double giaVon = ValidationUtil.kiemTraSoKhongAm(oGiaVon.getText(), "Giá nhập");
            int tonKho = ValidationUtil.kiemTraSoNguyenKhongAm(oTonKho.getText(), "Số lượng tồn");
            String moTa = oMoTa.getText().trim();

            Product sanPham = new Product(ma, ten, hang, giaBan, giaVon, tonKho, moTa);
            dieuKhien.layDichVuSanPham().suaSanPham(sanPham);

            JOptionPane.showMessageDialog(this, "Cập nhật thông tin sản phẩm thành công!", "Thành công",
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

    private void xoaSanPham() {
        if (!dieuKhien.laQuanLy()) {
            JOptionPane.showMessageDialog(this, "Chỉ tài khoản Quản lý mới có quyền xóa sản phẩm!",
                    "Không có quyền", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String ma = oMa.getText().trim();
        if (ma.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn sản phẩm cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int xacNhan = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa sản phẩm [" + ma + " - " + oTen.getText() + "] không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (xacNhan == JOptionPane.YES_OPTION) {
            try {
                dieuKhien.layDichVuSanPham().xoaSanPham(ma);
                JOptionPane.showMessageDialog(
                        this, "Đã xóa sản phẩm thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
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
        chonHang.setSelectedIndex(0);
        oGiaBan.setText("");
        oGiaVon.setText("");
        oTonKho.setText("");
        oMoTa.setText("");
        bangSanPham.clearSelection();
    }
}
