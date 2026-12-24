package view;

import controller.AppController;
import exception.InsufficientStockException;
import exception.ValidationException;
import model.Customer;
import model.Invoice;
import model.InvoiceDetail;
import model.Product;
import util.FormatUtil;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SalesPanel extends JPanel {
    private final AppController dieuKhien;

    // Chọn sản phẩm
    private JTextField oTimSanPham;
    private JTable bangSanPham;
    private DefaultTableModel duLieuSanPham;
    private JSpinner chonSoLuong;

    // Khách hàng và giỏ hàng
    private JTextField oMaHoaDon;
    private JComboBox<Customer> chonKhachHang;
    private JTextField oSdtKhachHang;
    private JTextField oTenKhachHang;

    private JTable bangGioHang;
    private DefaultTableModel duLieuGioHang;
    private final List<InvoiceDetail> gioHang = new ArrayList<>();

    private JLabel nhanTongTien;
    private JTextField oGiamGia;
    private JLabel nhanPhaiTra;
    private JButton nutThanhToan;
    private boolean dangTai;
    private String maHoaDonVuaLap;
    private final Customer khachLe = new Customer("KH_LE", "Khách lẻ", "", "", "") {
        @Override
        public String toString() {
            return "Khách lẻ";
        }
    };

    public SalesPanel(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(10, 9));
        setBackground(UIStyle.NEN_CHINH);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel nhanTieuDe = new JLabel("Bán hàng");
        nhanTieuDe.setFont(UIStyle.CHU_TIEU_DE);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_CHINH);
        JButton nutXuatLai = UIStyle.taoNutPhu("Xuất lại TXT");
        nutXuatLai.addActionListener(suKien -> {
            String maHoaDon = JOptionPane.showInputDialog(
                    this, "Mã hóa đơn đã lưu", maHoaDonVuaLap == null ? "" : maHoaDonVuaLap);
            if (maHoaDon == null)
                return;
            try {
                Invoice hoaDon = dieuKhien.layDichVuBanHang().timHoaDonTheoMa(maHoaDon);
                if (!dieuKhien.laQuanLy()
                        && !dieuKhien.layNguoiDangNhap().layTenDangNhap().equals(
                                hoaDon.layTenDangNhapThuNgan()))
                    throw new ValidationException("Chỉ xuất lại được hóa đơn do bạn lập.");
                String duongDan = dieuKhien.layDichVuBanHang().xuatHoaDonTxt(hoaDon);
                JOptionPane.showMessageDialog(this, "Đã xuất " + duongDan);
            } catch (Exception loi) {
                baoLoi(loi.getMessage());
            }
        });
        add(Page.taoThanhCongCu(nhanTieuDe, nutXuatLai, 0), BorderLayout.NORTH);

        JPanel khungChiaCot = Page.taoLuoi(850, 2, 1, 12);
        khungChiaCot.setOpaque(false);

        JPanel khungTrai = UIStyle.taoKhung();
        khungTrai.setLayout(new BorderLayout(10, 10));

        JPanel trenTrai = new JPanel(new BorderLayout(8, 8));
        trenTrai.setOpaque(false);

        JLabel tieuDeTrai = new JLabel("Chọn sản phẩm");
        tieuDeTrai.setFont(UIStyle.CHU_TIEU_DE_PHU);
        tieuDeTrai.setForeground(UIStyle.MAU_CHINH);
        trenTrai.add(tieuDeTrai, BorderLayout.NORTH);

        JPanel dongTimKiem = new JPanel(new BorderLayout(6, 6));
        dongTimKiem.setOpaque(false);
        oTimSanPham = UIStyle.taoONhap();
        oTimSanPham.setToolTipText("Gõ tên hoặc mã máy để tìm...");
        oTimSanPham.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent suKien) {
                timSanPham();
            }
            public void removeUpdate(DocumentEvent suKien) {
                timSanPham();
            }
            public void changedUpdate(DocumentEvent suKien) {
                timSanPham();
            }
        });
        dongTimKiem.add(new JLabel("Tìm SP:"), BorderLayout.WEST);
        dongTimKiem.add(oTimSanPham, BorderLayout.CENTER);
        trenTrai.add(dongTimKiem, BorderLayout.CENTER);

        khungTrai.add(trenTrai, BorderLayout.NORTH);

        String[] cotSanPham = {"Mã SP", "Tên điện thoại", "Hãng", "Giá bán", "Tồn kho"};
        duLieuSanPham = new DefaultTableModel(cotSanPham, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangSanPham = new JTable(duLieuSanPham);
        UIStyle.dinhDangBang(bangSanPham);

        // Nhấp đúp để thêm vào giỏ.
        bangSanPham.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent suKien) {
                if (suKien.getClickCount() == 2) {
                    themVaoGio();
                }
            }
        });

        khungTrai.add(new JScrollPane(bangSanPham), BorderLayout.CENTER);

        JPanel duoiTrai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        duoiTrai.setOpaque(false);
        chonSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        chonSoLuong.setFont(UIStyle.CHU_DAM);
        chonSoLuong.setPreferredSize(new Dimension(65, 34));

        JButton nutThemVaoGio = UIStyle.taoNutChinh("+ Thêm vào giỏ");
        nutThemVaoGio.addActionListener(suKien -> themVaoGio());

        duoiTrai.add(new JLabel("Số lượng"));
        duoiTrai.add(chonSoLuong);
        duoiTrai.add(nutThemVaoGio);
        khungTrai.add(duoiTrai, BorderLayout.SOUTH);

        JPanel khungPhai = UIStyle.taoKhung();
        khungPhai.setLayout(new BorderLayout(10, 10));

        JPanel trenPhai = new JPanel(new GridLayout(2, 2, 8, 4));
        trenPhai.setOpaque(false);

        oMaHoaDon = UIStyle.taoONhap();
        oMaHoaDon.setText("HD"
                + java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));

        chonKhachHang = new JComboBox<>();
        chonKhachHang.setFont(UIStyle.CHU_THUONG);
        chonKhachHang.setBackground(Color.WHITE);
        chonKhachHang.addActionListener(suKien -> khiChonKhachHang());

        oTenKhachHang = UIStyle.taoONhap();
        oSdtKhachHang = UIStyle.taoONhap();

        trenPhai.add(taoKhungNhap("Mã HĐ:", oMaHoaDon));
        trenPhai.add(taoKhungNhap("Chọn khách hàng:", chonKhachHang));
        trenPhai.add(taoKhungNhap("Tên khách hàng: *", oTenKhachHang));
        trenPhai.add(taoKhungNhap("Số điện thoại:", oSdtKhachHang));

        khungPhai.add(trenPhai, BorderLayout.NORTH);

        String[] cotGioHang = {"STT", "Tên điện thoại", "Đơn giá", "SL", "Thành tiền"};
        duLieuGioHang = new DefaultTableModel(cotGioHang, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangGioHang = new JTable(duLieuGioHang);
        UIStyle.dinhDangBang(bangGioHang);
        khungPhai.add(new JScrollPane(bangGioHang), BorderLayout.CENTER);

        JPanel duoiPhai = new JPanel(new BorderLayout(8, 8));
        duoiPhai.setOpaque(false);

        JButton nutBoKhoiGio = UIStyle.taoNutCanhBao("Bỏ khỏi giỏ");
        nutBoKhoiGio.addActionListener(suKien -> boKhoiGio());
        JButton nutXoaHetGio = UIStyle.taoNutPhu("Xóa hết giỏ");
        nutXoaHetGio.addActionListener(suKien -> xoaHetGio());

        JPanel nutGioHang = new JPanel(new GridLayout(1, 3, 6, 0));
        nutGioHang.setOpaque(false);
        JButton nutSua = UIStyle.taoNutPhu("Sửa số lượng");
        nutSua.addActionListener(suKien -> suaSoLuong());
        nutGioHang.add(nutSua);
        nutGioHang.add(nutBoKhoiGio);
        nutGioHang.add(nutXoaHetGio);
        duoiPhai.add(nutGioHang, BorderLayout.NORTH);

        JPanel bangTinhTien = new JPanel(new GridLayout(3, 2, 8, 2));
        bangTinhTien.setOpaque(false);
        bangTinhTien.setBorder(
                new CompoundBorder(new LineBorder(UIStyle.MAU_VIEN, 1), new EmptyBorder(4, 9, 4, 9)));

        nhanTongTien = new JLabel("0 đ");
        nhanTongTien.setFont(UIStyle.CHU_DAM);
        nhanTongTien.setHorizontalAlignment(SwingConstants.RIGHT);

        oGiamGia = UIStyle.taoONhap();
        oGiamGia.setText("0");
        UIStyle.dinhDangONhapTien(oGiamGia);
        oGiamGia.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent suKien) {
                tinhLaiTien();
            }
            public void removeUpdate(DocumentEvent suKien) {
                tinhLaiTien();
            }
            public void changedUpdate(DocumentEvent suKien) {
                tinhLaiTien();
            }
        });

        nhanPhaiTra = new JLabel("0 đ");
        nhanPhaiTra.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nhanPhaiTra.setForeground(UIStyle.MAU_CHINH);
        nhanPhaiTra.setHorizontalAlignment(SwingConstants.RIGHT);

        bangTinhTien.add(new JLabel("Tổng tiền hàng:"));
        bangTinhTien.add(nhanTongTien);
        bangTinhTien.add(new JLabel("Giảm giá (đ)"));
        bangTinhTien.add(oGiamGia);
        bangTinhTien.add(new JLabel("KHÁCH PHẢI TRẢ:"));
        bangTinhTien.add(nhanPhaiTra);
        duoiPhai.add(bangTinhTien, BorderLayout.CENTER);

        nutThanhToan = UIStyle.taoNutXacNhan("Thanh toán và xuất hóa đơn");
        nutThanhToan.setEnabled(false);
        nutThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 15));
        nutThanhToan.setPreferredSize(new Dimension(Integer.MAX_VALUE, 46));
        nutThanhToan.addActionListener(suKien -> thanhToan());
        duoiPhai.add(nutThanhToan, BorderLayout.SOUTH);

        khungPhai.add(duoiPhai, BorderLayout.SOUTH);

        // Khi hai khung xếp dọc, dùng nút để chuyển nhanh giữa giỏ và danh sách.
        JButton nutXemGio = UIStyle.taoNutPhu("Xem giỏ ↓");
        nutXemGio.addActionListener(suKien -> khungPhai.scrollRectToVisible(new Rectangle(0, 0, 1, 85)));
        JButton nutQuayLai = UIStyle.taoNutPhu("↑ Chọn thêm");
        nutQuayLai.addActionListener(suKien -> khungTrai.scrollRectToVisible(new Rectangle(0, 0, 1, 95)));
        JPanel nhomNutChuyen = new JPanel(new GridLayout(1, 2, 8, 0));
        nhomNutChuyen.setOpaque(false);
        nhomNutChuyen.add(nutQuayLai);
        nhomNutChuyen.add(nutXemGio);
        JPanel phanDuoi = new JPanel(new BorderLayout(0, 6)) {
            public Dimension getPreferredSize() {
                return new Dimension(0, khungChiaCot.getWidth() < 850 ? 84 : 44);
            }
            public void doLayout() {
                nhomNutChuyen.setVisible(khungChiaCot.getWidth() < 850);
                super.doLayout();
            }
        };
        phanDuoi.setOpaque(false);
        phanDuoi.add(duoiTrai);
        phanDuoi.add(nhomNutChuyen, BorderLayout.SOUTH);
        khungTrai.add(phanDuoi, BorderLayout.SOUTH);

        khungChiaCot.add(khungTrai);
        khungChiaCot.add(khungPhai);
        add(khungChiaCot, BorderLayout.CENTER);
    }

    private JPanel taoKhungNhap(String tieuDe, JComponent thanhPhan) {
        JPanel khung = new JPanel(new BorderLayout(3, 3));
        khung.setOpaque(false);
        JLabel nhan = new JLabel(tieuDe);
        nhan.setFont(UIStyle.CHU_DAM);
        khung.add(nhan, BorderLayout.NORTH);
        khung.add(thanhPhan, BorderLayout.CENTER);
        return khung;
    }

    public void taiDuLieu() {
        timSanPham();
        Customer khachDaChon = (Customer) chonKhachHang.getSelectedItem();
        Customer duLieuMoi = khachLe;
        dangTai = true;
        chonKhachHang.removeAllItems();
        chonKhachHang.addItem(khachLe);
        for (Customer khachHang : dieuKhien.layDichVuKhachHang().layDanhSachKhachHang()) {
            chonKhachHang.addItem(khachHang);
            if (khachDaChon != null && khachDaChon != khachLe
                    && khachDaChon.layMa().equalsIgnoreCase(khachHang.layMa()))
                duLieuMoi = khachHang;
        }
        chonKhachHang.setSelectedItem(duLieuMoi);
        dangTai = false;
        if (khachDaChon != khachLe)
            khiChonKhachHang();
    }

    private void timSanPham() {
        String tuKhoa = oTimSanPham.getText().trim();
        duLieuSanPham.setRowCount(0);
        List<Product> dsSanPham = dieuKhien.layDichVuSanPham().timSanPham(tuKhoa);
        for (Product sanPham : dsSanPham) {
            duLieuSanPham.addRow(new Object[] {sanPham.layMa(), sanPham.layTen(), sanPham.layHang(),
                    FormatUtil.dinhDangTien(sanPham.layGiaBan()), sanPham.laySoLuongTon()});
        }
    }

    private void khiChonKhachHang() {
        Customer khachHang = (Customer) chonKhachHang.getSelectedItem();
        if (!dangTai && khachHang != null) {
            oTenKhachHang.setEditable(khachHang == khachLe);
            oSdtKhachHang.setEditable(khachHang == khachLe);
            oTenKhachHang.setText(khachHang.layTen());
            oSdtKhachHang.setText(khachHang.laySoDienThoai() != null ? khachHang.laySoDienThoai() : "");
        }
    }

    private void themVaoGio() {
        int dongDaChon = bangSanPham.getSelectedRow();
        if (dongDaChon < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm trong danh sách kho bên trái!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maSanPham = (String) duLieuSanPham.getValueAt(dongDaChon, 0);
        try {
            Product sanPham = dieuKhien.layDichVuSanPham().timSanPhamTheoMa(maSanPham);
            chonSoLuong.commitEdit();
            int soLuongMua = (Integer) chonSoLuong.getValue();

            // Gộp số lượng nếu sản phẩm đã có trong giỏ.
            int soLuongTrongGio = 0;
            for (InvoiceDetail dongHang : gioHang) {
                if (dongHang.layMaSanPham().equalsIgnoreCase(maSanPham)) {
                    soLuongTrongGio = dongHang.laySoLuong();
                    break;
                }
            }

            if ((long) soLuongTrongGio + soLuongMua > sanPham.laySoLuongTon()) {
                throw new InsufficientStockException("Sản phẩm '" + sanPham.layTen() + "' chỉ còn tồn kho "
                        + sanPham.laySoLuongTon() + " chiếc (đã có trong giỏ: " + soLuongTrongGio
                        + "). Không đủ hàng!");
            }

            boolean daTimThay = false;
            for (InvoiceDetail dongHang : gioHang) {
                if (dongHang.layMaSanPham().equalsIgnoreCase(maSanPham)) {
                    dongHang.datSoLuong(dongHang.laySoLuong() + soLuongMua);
                    daTimThay = true;
                    break;
                }
            }

            if (!daTimThay) {
                gioHang.add(
                        new InvoiceDetail(sanPham.layMa(), sanPham.layTen(), soLuongMua, sanPham.layGiaBan()));
            }

            capNhatGioHang();
        } catch (InsufficientStockException loi) {
            JOptionPane.showMessageDialog(
                    this, loi.getMessage(), "Hết hàng / Tồn kho không đủ", JOptionPane.WARNING_MESSAGE);
        } catch (Exception loi) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + loi.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void boKhoiGio() {
        int dongChon = bangGioHang.getSelectedRow();
        if (dongChon >= 0 && dongChon < gioHang.size()) {
            gioHang.remove(dongChon);
            capNhatGioHang();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm trong giỏ cần xóa!", "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xoaHetGio() {
        gioHang.clear();
        oGiamGia.setText("0");
        capNhatGioHang();
    }

    private void capNhatGioHang() {
        duLieuGioHang.setRowCount(0);
        int soThuTu = 1;
        for (InvoiceDetail dongHang : gioHang) {
            duLieuGioHang.addRow(new Object[] {soThuTu++, dongHang.layTenSanPham(),
                    FormatUtil.dinhDangTien(dongHang.layDonGia()), dongHang.laySoLuong(),
                    FormatUtil.dinhDangTien(dongHang.layThanhTien())});
        }
        tinhLaiTien();
    }

    boolean coDuLieuChuaLuu() {
        return !gioHang.isEmpty();
    }

    private void suaSoLuong() {
        int dong = bangGioHang.getSelectedRow();
        if (dong < 0) {
            baoLoi("Chọn một dòng trong giỏ trước khi sửa.");
            return;
        }
        InvoiceDetail matHang = gioHang.get(dong);
        String noiDung = JOptionPane.showInputDialog(this, "Số lượng mới", matHang.laySoLuong());
        if (noiDung == null)
            return;
        try {
            int soLuong = ValidationUtil.kiemTraSoNguyenDuong(noiDung, "Số lượng");
            int tonKho = dieuKhien.layDichVuSanPham().timSanPhamTheoMa(matHang.layMaSanPham()).laySoLuongTon();
            if (soLuong > tonKho)
                throw new ValidationException("Chỉ còn " + tonKho + " chiếc.");
            matHang.datSoLuong(soLuong);
            capNhatGioHang();
            bangGioHang.setRowSelectionInterval(dong, dong);
        } catch (Exception loi) {
            baoLoi(loi.getMessage());
        }
    }

    private void baoLoi(String thongBao) {
        JOptionPane.showMessageDialog(this, thongBao, "Kiểm tra giao dịch", JOptionPane.WARNING_MESSAGE);
    }

    private double layGiamGia() throws ValidationException {
        return oGiamGia.getText().isBlank() ? 0
                                            : ValidationUtil.kiemTraSoKhongAm(oGiamGia.getText(), "Giảm giá");
    }

    private void tinhLaiTien() {
        double tongTien = gioHang.stream().mapToDouble(InvoiceDetail::layThanhTien).sum();
        nhanTongTien.setText(FormatUtil.dinhDangTien(tongTien));
        try {
            double phaiTra = tongTien - layGiamGia();
            if (phaiTra < 0)
                throw new ValidationException("Giảm giá vượt tổng tiền");
            nhanPhaiTra.setForeground(UIStyle.MAU_CHINH);
            nhanPhaiTra.setText(FormatUtil.dinhDangTien(phaiTra));
            nutThanhToan.setEnabled(!gioHang.isEmpty());
        } catch (ValidationException loi) {
            nutThanhToan.setEnabled(false);
            nhanPhaiTra.setForeground(UIStyle.MAU_CANH_BAO);
            nhanPhaiTra.setText("Kiểm tra giảm giá");
        }
    }

    private void thanhToan() {
        if (gioHang.isEmpty()) {
            baoLoi("Giỏ hàng đang trống.");
            return;
        }
        Customer khachHang = (Customer) chonKhachHang.getSelectedItem();
        if (khachHang == null) {
            baoLoi("Vui lòng chọn khách hàng.");
            return;
        }
        String tenKhach = oTenKhachHang.getText().trim();
        String sdtKhach = oSdtKhachHang.getText().trim();
        String maHoaDon = oMaHoaDon.getText().trim();
        try {
            boolean nhapTay = khachHang == khachLe || !tenKhach.equals(khachHang.layTen())
                    || !sdtKhach.equals(khachHang.laySoDienThoai());
            Invoice hoaDon = new Invoice(maHoaDon, nhapTay ? "KH_LE" : khachHang.layMa(), tenKhach, sdtKhach,
                    dieuKhien.layNguoiDangNhap().layTenDangNhap());
            for (InvoiceDetail dongHang : gioHang)
                hoaDon.themChiTiet(dongHang);
            hoaDon.datGiamGia(layGiamGia());
            dieuKhien.layDichVuBanHang().lapHoaDon(hoaDon);
            String duongDan = "data/invoices/" + maHoaDon + ".txt";
            hoanTatBanHang(maHoaDon);
            int luaChonMo = JOptionPane.showOptionDialog(this,
                    "Đã thanh toán " + FormatUtil.dinhDangTien(hoaDon.layTienPhaiTra()) + "\nĐã lưu "
                            + duongDan,
                    "Thanh toán hoàn tất", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                    new String[] {"Mở hóa đơn", "Đóng"}, "Đóng");
            if (luaChonMo == 0) {
                try {
                    Desktop.getDesktop().open(new File(duongDan));
                } catch (Exception loi) {
                    baoLoi("Hóa đơn đã lưu. Mở thủ công tại " + duongDan);
                }
            }
        } catch (service.SalesService.ExportFailed loi) {
            hoanTatBanHang(maHoaDon);
            baoLoi(loi.getMessage());
        } catch (Exception loi) {
            baoLoi(loi.getMessage());
        }
    }

    private void hoanTatBanHang(String maHoaDon) {
        maHoaDonVuaLap = maHoaDon;
        chonKhachHang.setSelectedItem(khachLe);
        khiChonKhachHang();
        oTimSanPham.setText("");
        lamMoiDonHang();
        taiDuLieu();
    }

    private void lamMoiDonHang() {
        oMaHoaDon.setText("HD"
                + java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));
        oGiamGia.setText("0");
        chonSoLuong.setValue(1);
        gioHang.clear();
        capNhatGioHang();
    }
}
