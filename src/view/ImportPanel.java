package view;

import controller.AppController;
import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.ImportDetail;
import model.ImportReceipt;
import model.Product;
import util.FormatUtil;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ImportPanel extends JPanel {
    private final AppController dieuKhien;

    private JTabbedPane cacThe;

    private JTextField oMaPhieuNhap;
    private JTextField oNhaCungCap;
    private JComboBox<Product> chonSanPham;
    private JTextField oSoLuong;
    private JTextField oGiaNhap;
    private JLabel nhanTongTienNhap;

    private DefaultTableModel duLieuHangNhap;
    private JTable bangHangNhap;
    private final List<ImportDetail> chiTietPhieu = new ArrayList<>();

    private DefaultTableModel duLieuLichSu;
    private JTable bangLichSu;
    private DefaultTableModel duLieuChiTietPhieu;
    private JTable bangChiTietPhieu;

    public ImportPanel(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.NEN_CHINH);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel nhanTieuDe = new JLabel("Nhập hàng");
        nhanTieuDe.setFont(UIStyle.CHU_TIEU_DE);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_CHINH);
        add(nhanTieuDe, BorderLayout.NORTH);

        cacThe = new JTabbedPane();
        cacThe.setFont(UIStyle.CHU_DAM);
        cacThe.setBackground(Color.WHITE);

        // Lập phiếu nhập mới
        JPanel theTaoPhieu = taoTrangNhapHang();
        cacThe.addTab("Lập phiếu nhập hàng", theTaoPhieu);

        // Tra cứu lịch sử nhập hàng
        JPanel theLichSu = taoTrangLichSuNhap();
        cacThe.addTab("Lịch sử nhập hàng", theLichSu);

        add(cacThe, BorderLayout.CENTER);
    }

    private JPanel taoTrangNhapHang() {
        JPanel khung = new JPanel(new BorderLayout(15, 15));
        khung.setBackground(UIStyle.NEN_CHINH);
        khung.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel khungThongTinPhieu = UIStyle.taoKhung();
        khungThongTinPhieu.setLayout(new GridLayout(1, 2, 12, 0));

        oMaPhieuNhap = UIStyle.taoONhap();
        oMaPhieuNhap.setText("PN"
                + java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));
        oNhaCungCap = UIStyle.taoONhap();
        oNhaCungCap.setText("");

        khungThongTinPhieu.add(taoKhungNhap("Mã phiếu nhập: *", oMaPhieuNhap));
        khungThongTinPhieu.add(taoKhungNhap("Nhà cung cấp: *", oNhaCungCap));

        khung.add(khungThongTinPhieu, BorderLayout.NORTH);

        JPanel theGiua = UIStyle.taoKhung();
        theGiua.setLayout(new BorderLayout(10, 10));

        JPanel khungNhapHang = new JPanel(new BorderLayout(8, 6));
        khungNhapHang.setOpaque(false);

        chonSanPham = new JComboBox<>();
        chonSanPham.setFont(UIStyle.CHU_THUONG);
        chonSanPham.setPreferredSize(new Dimension(280, 34));
        chonSanPham.addActionListener(suKien -> khiChonSanPham());

        oSoLuong = UIStyle.taoONhap();
        oSoLuong.setPreferredSize(new Dimension(80, 34));
        oSoLuong.setText("1");

        oGiaNhap = UIStyle.taoONhap();
        UIStyle.dinhDangONhapTien(oGiaNhap);
        oGiaNhap.setPreferredSize(new Dimension(130, 34));

        JButton nutThemHang = UIStyle.taoNutChinh("+ Thêm vào phiếu");
        nutThemHang.addActionListener(suKien -> themVaoPhieuNhap());

        JButton nutBoMatHang = UIStyle.taoNutCanhBao("Xóa dòng");
        nutBoMatHang.addActionListener(suKien -> boKhoiPhieuNhap());

        JPanel cacTruong = new JPanel(new BorderLayout(10, 0));
        cacTruong.setOpaque(false);
        cacTruong.add(taoKhungNhap("Sản phẩm", chonSanPham), BorderLayout.CENTER);
        JPanel cacGiaTri = new JPanel(new GridLayout(1, 2, 8, 0));
        cacGiaTri.setOpaque(false);
        cacGiaTri.setPreferredSize(new Dimension(220, 56));
        cacGiaTri.add(taoKhungNhap("Số lượng", oSoLuong));
        cacGiaTri.add(taoKhungNhap("Giá nhập (đ)", oGiaNhap));
        cacTruong.add(cacGiaTri, BorderLayout.EAST);
        JPanel nhomDieuKhien = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        nhomDieuKhien.setOpaque(false);
        nhomDieuKhien.add(nutBoMatHang);
        nhomDieuKhien.add(nutThemHang);
        khungNhapHang.add(cacTruong);
        khungNhapHang.add(nhomDieuKhien, BorderLayout.SOUTH);

        theGiua.add(khungNhapHang, BorderLayout.NORTH);

        String[] soCotMacDinh = {"STT", "Mã SP", "Tên điện thoại", "Số lượng", "Giá nhập", "Thành tiền"};
        duLieuHangNhap = new DefaultTableModel(soCotMacDinh, 0) {
            @Override
            public boolean isCellEditable(int dong, int chiSoCot) {
                return false;
            }
        };
        bangHangNhap = new JTable(duLieuHangNhap);
        UIStyle.dinhDangBang(bangHangNhap);
        theGiua.add(new JScrollPane(bangHangNhap), BorderLayout.CENTER);

        JPanel khungDuoi = new JPanel(new BorderLayout(10, 10));
        khungDuoi.setOpaque(false);

        nhanTongTienNhap = new JLabel("Tổng tiền nhập: 0 đ");
        nhanTongTienNhap.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nhanTongTienNhap.setForeground(UIStyle.MAU_CHINH);

        JPanel nhomNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        nhomNut.setOpaque(false);

        JButton nutLuuPhieu = UIStyle.taoNutXacNhan("Lưu phiếu nhập hàng");
        nutLuuPhieu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nutLuuPhieu.setPreferredSize(new Dimension(220, 42));
        nutLuuPhieu.addActionListener(suKien -> luuPhieuNhap());

        JButton nutXoaTatCa = UIStyle.taoNutPhu("Hủy bỏ");
        nutXoaTatCa.addActionListener(suKien -> lamMoiPhieuNhap());

        nhomNut.add(nutXoaTatCa);
        nhomNut.add(nutLuuPhieu);

        khungDuoi = Page.taoThanhCongCu(nhanTongTienNhap, nhomNut, 725);

        theGiua.add(khungDuoi, BorderLayout.SOUTH);
        khung.add(theGiua, BorderLayout.CENTER);

        return khung;
    }

    private JPanel taoTrangLichSuNhap() {
        JPanel khung = Page.taoLuoi(735, 2, 1, 12);
        khung.setBackground(UIStyle.NEN_CHINH);
        khung.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel khungTrai = UIStyle.taoKhung();
        khungTrai.setLayout(new BorderLayout(10, 10));
        JLabel nhanTrai = new JLabel("Danh sách các phiếu đã nhập");
        nhanTrai.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanTrai.setForeground(UIStyle.MAU_CHU_CHINH);
        khungTrai.add(nhanTrai, BorderLayout.NORTH);

        String[] soCot = {"Mã PN", "Ngày nhập", "Nhà cung cấp", "Người lập", "Tổng tiền"};
        duLieuLichSu = new DefaultTableModel(soCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangLichSu = new JTable(duLieuLichSu);
        UIStyle.dinhDangBang(bangLichSu);
        bangLichSu.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                xemChiTietPhieu();
            }
        });
        khungTrai.add(new JScrollPane(bangLichSu), BorderLayout.CENTER);

        JPanel khungPhai = UIStyle.taoKhung();
        khungPhai.setLayout(new BorderLayout(10, 10));
        JLabel nhanPhai = new JLabel("Chi tiết sản phẩm trong phiếu nhập");
        nhanPhai.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanPhai.setForeground(UIStyle.MAU_CHINH);
        khungPhai.add(nhanPhai, BorderLayout.NORTH);

        String[] cacCotChiTiet = {"Mã SP", "Tên điện thoại", "Số lượng", "Giá nhập", "Thành tiền"};
        duLieuChiTietPhieu = new DefaultTableModel(cacCotChiTiet, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangChiTietPhieu = new JTable(duLieuChiTietPhieu);
        UIStyle.dinhDangBang(bangChiTietPhieu);
        khungPhai.add(new JScrollPane(bangChiTietPhieu), BorderLayout.CENTER);

        khung.add(khungTrai);
        khung.add(khungPhai);
        return khung;
    }

    private JPanel taoKhungNhap(String tieuDe, JComponent thanhPhan) {
        JPanel khung = new JPanel(new BorderLayout(5, 5));
        khung.setOpaque(false);
        JLabel nhan = new JLabel(tieuDe);
        nhan.setFont(UIStyle.CHU_DAM);
        khung.add(nhan, BorderLayout.NORTH);
        khung.add(thanhPhan, BorderLayout.CENTER);
        return khung;
    }

    boolean coDuLieuChuaLuu() {
        return !chiTietPhieu.isEmpty();
    }

    private void khiChonSanPham() {
        Product sanPham = (Product) chonSanPham.getSelectedItem();
        if (sanPham != null) {
            oGiaNhap.setText(String.valueOf((long) sanPham.layGiaVon()));
        }
    }

    public void taiDuLieu() {
        chonSanPham.removeAllItems();
        List<Product> dsSanPham = dieuKhien.layDichVuSanPham().layDanhSachSanPham();
        for (Product sanPham : dsSanPham) {
            chonSanPham.addItem(sanPham);
        }
        if (!dsSanPham.isEmpty()) {
            khiChonSanPham();
        }

        duLieuLichSu.setRowCount(0);
        List<ImportReceipt> dsPhieuNhap = dieuKhien.layDichVuNhapHang().layDanhSachPhieuNhap();
        for (ImportReceipt phieuNhap : dsPhieuNhap) {
            duLieuLichSu.addRow(new Object[] {phieuNhap.layMa(),
                    FormatUtil.dinhDangNgayGio(phieuNhap.layNgayNhap()), phieuNhap.layNhaCungCap(),
                    phieuNhap.layNguoiLap(), FormatUtil.dinhDangTien(phieuNhap.layTongTien())});
        }
        duLieuChiTietPhieu.setRowCount(0);
    }

    private void themVaoPhieuNhap() {
        Product sanPham = (Product) chonSanPham.getSelectedItem();
        if (sanPham == null) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn sản phẩm!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int soLuong = ValidationUtil.kiemTraSoNguyenDuong(oSoLuong.getText(), "Số lượng");
            double giaNhap = ValidationUtil.kiemTraSoKhongAm(oGiaNhap.getText(), "Giá nhập");

            // Kiểm tra xem sản phẩm đã có trong phiếu chưa.
            for (ImportDetail dongNhap : chiTietPhieu) {
                if (dongNhap.layMaSanPham().equalsIgnoreCase(sanPham.layMa())
                        && dongNhap.layGiaNhap() == giaNhap) {
                    if ((long) dongNhap.laySoLuong() + soLuong > Integer.MAX_VALUE)
                        throw new ValidationException("Số lượng quá lớn.");
                    dongNhap.datSoLuong(dongNhap.laySoLuong() + soLuong);
                    dongNhap.datGiaNhap(giaNhap);
                    capNhatBangHangNhap();
                    return;
                }
            }

            ImportDetail chiTiet = new ImportDetail(sanPham.layMa(), sanPham.layTen(), soLuong, giaNhap);
            chiTietPhieu.add(chiTiet);
            capNhatBangHangNhap();
        } catch (ValidationException loi) {
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void boKhoiPhieuNhap() {
        int dongChon = bangHangNhap.getSelectedRow();
        if (dongChon >= 0 && dongChon < chiTietPhieu.size()) {
            chiTietPhieu.remove(dongChon);
            capNhatBangHangNhap();
        } else {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn dòng cần xóa khỏi phiếu!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void capNhatBangHangNhap() {
        duLieuHangNhap.setRowCount(0);
        double tongTienNhap = 0;
        int soThuTu = 1;
        for (ImportDetail dongNhap : chiTietPhieu) {
            duLieuHangNhap.addRow(new Object[] {soThuTu++, dongNhap.layMaSanPham(), dongNhap.layTenSanPham(),
                    dongNhap.laySoLuong(), FormatUtil.dinhDangTien(dongNhap.layGiaNhap()),
                    FormatUtil.dinhDangTien(dongNhap.layThanhTien())});
            tongTienNhap += dongNhap.layThanhTien();
        }
        nhanTongTienNhap.setText("Tổng tiền nhập: " + FormatUtil.dinhDangTien(tongTienNhap));
    }

    private void luuPhieuNhap() {
        String maPhieuNhap = oMaPhieuNhap.getText().trim();
        String nhaCungCap = oNhaCungCap.getText().trim();
        String nguoiLap =
                dieuKhien.layNguoiDangNhap() != null ? dieuKhien.layNguoiDangNhap().layTenDangNhap() : "admin";

        if (chiTietPhieu.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Phiếu nhập chưa có sản phẩm nào!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ImportReceipt phieuNhap = new ImportReceipt(maPhieuNhap, nhaCungCap, nguoiLap);
            for (ImportDetail dongNhap : chiTietPhieu) {
                phieuNhap.themChiTiet(dongNhap);
            }

            dieuKhien.layDichVuNhapHang().lapPhieuNhap(phieuNhap);

            JOptionPane.showMessageDialog(this,
                    "Lập phiếu nhập [" + maPhieuNhap
                            + "] thành công!\nĐã tự động cập nhật tồn kho và giá vốn sản phẩm.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);

            lamMoiPhieuNhap();
            taiDuLieu();
            cacThe.setSelectedIndex(1);
        } catch (ValidationException | DuplicateIdException | NotFoundException loi) {
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi lập phiếu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception loi) {
            JOptionPane.showMessageDialog(
                    this, "Lỗi hệ thống: " + loi.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xemChiTietPhieu() {
        int dongChon = bangLichSu.getSelectedRow();
        if (dongChon >= 0) {
            String maPhieuNhap = (String) duLieuLichSu.getValueAt(dongChon, 0);
            try {
                ImportReceipt phieuNhap = dieuKhien.layDichVuNhapHang().timPhieuNhapTheoMa(maPhieuNhap);
                duLieuChiTietPhieu.setRowCount(0);
                for (ImportDetail dongNhap : phieuNhap.layChiTiet()) {
                    duLieuChiTietPhieu.addRow(new Object[] {dongNhap.layMaSanPham(), dongNhap.layTenSanPham(),
                            dongNhap.laySoLuong(), FormatUtil.dinhDangTien(dongNhap.layGiaNhap()),
                            FormatUtil.dinhDangTien(dongNhap.layThanhTien())});
                }
            } catch (NotFoundException loi) {
                JOptionPane.showMessageDialog(this, loi.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void lamMoiPhieuNhap() {
        oMaPhieuNhap.setText("PN"
                + java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));
        oNhaCungCap.setText("");
        oSoLuong.setText("1");
        chiTietPhieu.clear();
        capNhatBangHangNhap();
    }
}
