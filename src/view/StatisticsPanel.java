package view;

import controller.AppController;
import model.Invoice;
import model.InvoiceDetail;
import service.StatisticsService;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class StatisticsPanel extends JPanel {
    private final AppController dieuKhien;

    private final RevenueChart bieuDo = new RevenueChart();
    private JComboBox<String> chonThoiGian;
    private final JComboBox<String> chonThuNgan = UIStyle.taoDanhSachChon(new String[] {"Tất cả thu ngân"});
    private final JTextField oTraCuu = new JTextField() {
        @Override
        protected void paintComponent(Graphics doHoa) {
            super.paintComponent(doHoa);
            if (getText().isEmpty() && !hasFocus()) {
                doHoa.setColor(UIStyle.MAU_CHU_PHU);
                String goiY = getWidth() < 328 ? "Tìm hóa đơn" : "Tìm mã hóa đơn, tên khách hoặc số điện thoại";
                doHoa.drawString(
                        goiY, getInsets().left, (getHeight() + doHoa.getFontMetrics().getAscent()) / 2 - 1);
            }
        }
    };
    private boolean dangTai;
    private JLabel nhanDoanhThu;
    private JLabel nhanSoHoaDon;
    private JLabel nhanSoMayDaBan;

    private JTable bangHoaDon;
    private DefaultTableModel duLieuHoaDon;

    private JTable bangChiTietHoaDon;
    private DefaultTableModel duLieuChiTiet;

    private JTable bangBanChay;
    private DefaultTableModel duLieuBanChay;

    public StatisticsPanel(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.NEN_CHINH);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel tieuDeTren = new JPanel(new BorderLayout(10, 10));
        tieuDeTren.setOpaque(false);

        JLabel nhanTieuDe = new JLabel("Thống kê");
        nhanTieuDe.setFont(UIStyle.CHU_TIEU_DE);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_CHINH);

        JPanel khungLoc = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        khungLoc.setOpaque(false);

        chonThoiGian = UIStyle.taoDanhSachChon(
                new String[] {"Toàn bộ thời gian", "Hôm nay", "7 ngày gần nhất", "Tháng này"});
        chonThoiGian.setPreferredSize(new Dimension(180, 36));
        chonThoiGian.addActionListener(suKien -> apDungBoLoc());

        JButton nutTaiLai = UIStyle.taoNutPhu("Làm mới");
        nutTaiLai.addActionListener(suKien -> apDungBoLoc());

        khungLoc.add(new JLabel("Thời gian"));
        khungLoc.add(chonThoiGian);
        khungLoc.add(nutTaiLai);

        tieuDeTren.add(nhanTieuDe, BorderLayout.WEST);
        tieuDeTren.add(khungLoc, BorderLayout.EAST);
        JPanel cacBoLoc = new JPanel(new BorderLayout(0, 8));
        cacBoLoc.setOpaque(false);
        cacBoLoc.add(Page.taoThanhCongCu(nhanTieuDe, khungLoc, 680), BorderLayout.NORTH);
        JPanel khungTraCuu = new JPanel(new BorderLayout(8, 0));
        khungTraCuu.setOpaque(false);
        chonThuNgan.setPreferredSize(new Dimension(155, 34));
        chonThuNgan.addActionListener(suKien -> apDungBoLoc());
        oTraCuu.setFont(UIStyle.CHU_THUONG);
        oTraCuu.setBorder(UIStyle.taoONhap().getBorder());
        oTraCuu.setToolTipText("Tìm theo mã hóa đơn, tên khách hàng hoặc số điện thoại");
        oTraCuu.getDocument().addDocumentListener(new TextChange(this::apDungBoLoc));
        JButton nutBoLoc = UIStyle.taoNutPhu("Bỏ lọc");
        nutBoLoc.addActionListener(suKien -> locTheoThuNgan(null));
        khungTraCuu.add(chonThuNgan, BorderLayout.WEST);
        khungTraCuu.add(oTraCuu);
        khungTraCuu.add(nutBoLoc, BorderLayout.EAST);
        cacBoLoc.add(khungTraCuu);
        add(cacBoLoc, BorderLayout.NORTH);

        JPanel khungGiua = new JPanel(new BorderLayout(15, 15));
        khungGiua.setOpaque(false);

        JPanel khungChiSo = Page.taoLuoi(590, 3, 1, 8);
        khungChiSo.setOpaque(false);
        khungChiSo.setPreferredSize(new Dimension(0, 90));

        nhanDoanhThu = new JLabel("0 đ");
        nhanDoanhThu.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nhanDoanhThu.setForeground(UIStyle.MAU_CHINH);

        nhanSoHoaDon = new JLabel("0");
        nhanSoHoaDon.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nhanSoHoaDon.setForeground(UIStyle.MAU_THANH_CONG);

        nhanSoMayDaBan = new JLabel("0 chiếc");
        nhanSoMayDaBan.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nhanSoMayDaBan.setForeground(UIStyle.MAU_THONG_TIN);

        khungChiSo.add(taoTheChiSo("DOANH THU", nhanDoanhThu));
        khungChiSo.add(taoTheChiSo("HÓA ĐƠN", nhanSoHoaDon));
        khungChiSo.add(taoTheChiSo("MÁY ĐÃ BÁN", nhanSoMayDaBan));

        JPanel tongKet = new JPanel(new BorderLayout(0, 10)) {
            public Dimension getPreferredSize() {
                return new Dimension(0, getParent().getParent().getWidth() < 630 ? 382 : 237);
            }
        };
        tongKet.setOpaque(false);
        tongKet.add(khungChiSo);
        tongKet.add(bieuDo, BorderLayout.SOUTH);
        khungGiua.add(tongKet, BorderLayout.NORTH);

        JPanel luoiBang = Page.taoLuoi(840, 2, 1, 12);
        luoiBang.setOpaque(false);

        JPanel cotTrai = new JPanel(new GridLayout(2, 1, 0, 10));
        cotTrai.setOpaque(false);

        JPanel theHoaDon = UIStyle.taoKhung();
        theHoaDon.setLayout(new BorderLayout(8, 8));
        JLabel nhanHoaDon = new JLabel("Hóa đơn trong kỳ");
        nhanHoaDon.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanHoaDon.setForeground(UIStyle.MAU_CHU_CHINH);
        JButton nutXuat = UIStyle.taoNutPhu("Xuất lại TXT");
        nutXuat.addActionListener(suKien -> {
            int dong = bangHoaDon.getSelectedRow();
            if (dong < 0) {
                JOptionPane.showMessageDialog(this, "Chọn hóa đơn cần xuất.");
                return;
            }
            try {
                Invoice hoaDon =
                        dieuKhien.layDichVuBanHang().timHoaDonTheoMa((String) duLieuHoaDon.getValueAt(dong, 0));
                String duongDan = dieuKhien.layDichVuBanHang().xuatHoaDonTxt(hoaDon);
                JOptionPane.showMessageDialog(this, "Đã xuất " + duongDan);
            } catch (Exception loi) {
                JOptionPane.showMessageDialog(
                        this, loi.getMessage(), "Không xuất được hóa đơn", JOptionPane.ERROR_MESSAGE);
            }
        });
        theHoaDon.add(Page.taoThanhCongCu(nhanHoaDon, nutXuat, 0), BorderLayout.NORTH);

        String[] cotHoaDon = {"Mã HĐ", "Ngày lập", "Khách hàng", "Thu ngân", "Thanh toán"};
        duLieuHoaDon = new DefaultTableModel(cotHoaDon, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangHoaDon = new JTable(duLieuHoaDon);
        UIStyle.dinhDangBang(bangHoaDon);
        bangHoaDon.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting()) {
                hienChiTietHoaDon();
            }
        });
        theHoaDon.add(new JScrollPane(bangHoaDon), BorderLayout.CENTER);
        cotTrai.add(theHoaDon);

        JPanel theChiTiet = UIStyle.taoKhung();
        theChiTiet.setLayout(new BorderLayout(8, 8));
        JLabel nhanChiTiet = new JLabel("Chi tiết hóa đơn");
        nhanChiTiet.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanChiTiet.setForeground(UIStyle.MAU_CHINH);
        theChiTiet.add(nhanChiTiet, BorderLayout.NORTH);

        String[] cotChiTiet = {"Mã SP", "Tên điện thoại", "Đơn giá", "SL", "Thành tiền"};
        duLieuChiTiet = new DefaultTableModel(cotChiTiet, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangChiTietHoaDon = new JTable(duLieuChiTiet);
        UIStyle.dinhDangBang(bangChiTietHoaDon);
        theChiTiet.add(new JScrollPane(bangChiTietHoaDon), BorderLayout.CENTER);
        cotTrai.add(theChiTiet);

        JPanel khungPhai = UIStyle.taoKhung();
        khungPhai.setLayout(new BorderLayout(8, 8));
        JLabel tieuDeBanChay = new JLabel("Bán chạy trong kỳ · Trước giảm giá");
        tieuDeBanChay.setFont(UIStyle.CHU_TIEU_DE_PHU);
        tieuDeBanChay.setForeground(UIStyle.MAU_CHU_CHINH);
        khungPhai.add(tieuDeBanChay, BorderLayout.NORTH);

        String[] cotBanChay = {"Mã SP", "Tên điện thoại", "Đã bán", "Tiền hàng"};
        duLieuBanChay = new DefaultTableModel(cotBanChay, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangBanChay = new JTable(duLieuBanChay);
        UIStyle.dinhDangBang(bangBanChay);
        khungPhai.add(new JScrollPane(bangBanChay), BorderLayout.CENTER);

        luoiBang.add(cotTrai);
        luoiBang.add(khungPhai);

        khungGiua.add(luoiBang, BorderLayout.CENTER);
        add(khungGiua, BorderLayout.CENTER);
    }

    private JPanel taoTheChiSo(String tieuDe, JLabel nhanGiaTri) {
        JPanel the = UIStyle.taoKhung();
        the.setLayout(new BorderLayout(5, 5));
        JLabel nhan = new JLabel(tieuDe);
        nhan.setFont(UIStyle.CHU_DAM);
        nhan.setForeground(UIStyle.MAU_CHU_PHU);
        the.add(nhan, BorderLayout.NORTH);
        the.add(nhanGiaTri, BorderLayout.CENTER);
        return the;
    }

    public void taiDuLieu() {
        if (!dieuKhien.laQuanLy())
            return;
        String truocDo = chonThuNgan.getSelectedIndex() > 0 ? (String) chonThuNgan.getSelectedItem() : null;
        var dsTen = new java.util.TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        dieuKhien.layDichVuTaiKhoan().layDanhSachTaiKhoan().forEach(hoSo -> dsTen.add(hoSo.tenDangNhap()));
        for (Invoice hoaDon : dieuKhien.layDichVuBanHang().layDanhSachHoaDon())
            if (hoaDon.layTenDangNhapThuNgan() != null)
                dsTen.add(hoaDon.layTenDangNhapThuNgan());
        dangTai = true;
        chonThuNgan.removeAllItems();
        chonThuNgan.addItem("Tất cả thu ngân");
        dsTen.forEach(chonThuNgan::addItem);
        if (truocDo != null && dsTen.contains(truocDo))
            chonThuNgan.setSelectedItem(truocDo);
        dangTai = false;
        apDungBoLoc();
    }

    void locTheoThuNgan(String tenDangNhap) {
        if (!dieuKhien.laQuanLy())
            return;
        dangTai = true;
        oTraCuu.setText("");
        chonThoiGian.setSelectedIndex(0);
        if (tenDangNhap == null)
            chonThuNgan.setSelectedIndex(0);
        else
            chonThuNgan.setSelectedItem(tenDangNhap);
        dangTai = false;
        apDungBoLoc();
    }

    private void apDungBoLoc() {
        if (dangTai || !dieuKhien.laQuanLy())
            return;
        int viTriLoc = chonThoiGian.getSelectedIndex();
        LocalDate tuNgay = null;
        LocalDate denNgay = LocalDate.now();

        if (viTriLoc == 1) { // Hôm nay
            tuNgay = LocalDate.now();
        } else if (viTriLoc == 2) { // 7 ngày qua
            tuNgay = LocalDate.now().minusDays(6);
        } else if (viTriLoc == 3) { // Tháng này
            tuNgay = LocalDate.now().withDayOfMonth(1);
        }

        List<Invoice> dsHoaDon = dieuKhien.layDichVuThongKe().layHoaDonTheoNgay(tuNgay, denNgay);

        String tenThuNgan = chonThuNgan.getSelectedIndex() > 0 ? (String) chonThuNgan.getSelectedItem() : null;
        String tuKhoa = oTraCuu.getText().strip().toLowerCase(java.util.Locale.ROOT);
        dsHoaDon = dsHoaDon.stream()
                           .filter(hoaDon
                                   -> tenThuNgan == null
                                           || tenThuNgan.equalsIgnoreCase(hoaDon.layTenDangNhapThuNgan()))
                           .filter(hoaDon
                                   -> tuKhoa.isEmpty()
                                           || (hoaDon.layMa() + " " + hoaDon.layTenKhachHang() + " "
                                                   + java.util.Objects.toString(hoaDon.laySdtKhachHang(), ""))
                                                   .toLowerCase(java.util.Locale.ROOT)
                                                   .contains(tuKhoa))
                           .toList();
        bieuDo.hienDoanhThu(dsHoaDon);

        double tongDoanhThu = 0;
        int tongSoMay = 0;

        duLieuHoaDon.setRowCount(0);
        for (Invoice hoaDon : dsHoaDon) {
            tongDoanhThu += hoaDon.layTienPhaiTra();
            for (InvoiceDetail dongHang : hoaDon.layChiTiet()) {
                tongSoMay += dongHang.laySoLuong();
            }

            duLieuHoaDon.addRow(new Object[] {hoaDon.layMa(), FormatUtil.dinhDangNgayGio(hoaDon.layNgayLap()),
                    hoaDon.layTenKhachHang(), hoaDon.layTenDangNhapThuNgan(),
                    FormatUtil.dinhDangTien(hoaDon.layTienPhaiTra())});
        }

        nhanDoanhThu.setText(FormatUtil.dinhDangTien(tongDoanhThu));
        nhanSoHoaDon.setText(FormatUtil.dinhDangSo(dsHoaDon.size()));
        nhanSoMayDaBan.setText(FormatUtil.dinhDangSo(tongSoMay) + " chiếc");

        duLieuChiTiet.setRowCount(0);

        duLieuBanChay.setRowCount(0);
        List<StatisticsService.TopProductItem> dsBanChay =
                dieuKhien.layDichVuThongKe().laySanPhamBanChay(dsHoaDon, 10);
        for (StatisticsService.TopProductItem matHang : dsBanChay) {
            duLieuBanChay.addRow(new Object[] {matHang.layMaSanPham(), matHang.layTenSanPham(),
                    matHang.layTongDaBan(), FormatUtil.dinhDangTien(matHang.layTongDoanhThu())});
        }
    }

    private void hienChiTietHoaDon() {
        int dongChon = bangHoaDon.getSelectedRow();
        if (dongChon >= 0) {
            String maHoaDon = (String) duLieuHoaDon.getValueAt(dongChon, 0);
            try {
                Invoice hoaDon = dieuKhien.layDichVuBanHang().timHoaDonTheoMa(maHoaDon);
                duLieuChiTiet.setRowCount(0);
                for (InvoiceDetail dongHang : hoaDon.layChiTiet()) {
                    duLieuChiTiet.addRow(new Object[] {dongHang.layMaSanPham(), dongHang.layTenSanPham(),
                            FormatUtil.dinhDangTien(dongHang.layDonGia()), dongHang.laySoLuong(),
                            FormatUtil.dinhDangTien(dongHang.layThanhTien())});
                }
            } catch (Exception boQua) {
            }
        }
    }
}
