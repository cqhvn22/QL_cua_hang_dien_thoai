package view;

import controller.AppController;
import model.Product;
import service.StatisticsService;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final AppController dieuKhien;

    private final RevenueChart bieuDo = new RevenueChart();
    private JPanel theDoanhThu, theHoaDon, theBanChay;
    private JLabel nhanDoanhThu;
    private JLabel nhanSoDon;
    private JLabel nhanSoSanPham;
    private JLabel nhanSapHet;

    private DefaultTableModel duLieuBanChay;
    private DefaultTableModel duLieuSapHet;

    public DashboardPanel(AppController dieuKhien) {
        this.dieuKhien = dieuKhien;
        taoGiaoDien();
    }

    private void taoGiaoDien() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.NEN_CHINH);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel tieuDeTren = new JPanel(new BorderLayout());
        tieuDeTren.setOpaque(false);

        JLabel nhanTieuDe = new JLabel("Tổng quan");
        nhanTieuDe.setFont(UIStyle.CHU_TIEU_DE);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_CHINH);

        JButton nutLamMoi = UIStyle.taoNutPhu("Làm mới dữ liệu");
        nutLamMoi.addActionListener(suKien -> taiLaiDuLieu());

        tieuDeTren.add(nhanTieuDe, BorderLayout.WEST);
        tieuDeTren.add(nutLamMoi, BorderLayout.EAST);
        add(tieuDeTren, BorderLayout.NORTH);

        JPanel khungGiua = new JPanel(new BorderLayout(15, 20));
        khungGiua.setOpaque(false);

        JPanel khungThongKe = Page.taoLuoi(830, 4, 2, 12);
        khungThongKe.setOpaque(false);
        JPanel tongKet = new JPanel(new BorderLayout(0, 12)) {
            public Dimension getPreferredSize() {
                return new Dimension(0,
                        (bieuDo.isVisible() && getParent().getParent().getWidth() < 880 ? 184 : 88)
                                + (bieuDo.isVisible() ? 157 : 0));
            }
        };
        tongKet.setOpaque(false);
        tongKet.add(khungThongKe);
        tongKet.add(bieuDo, BorderLayout.SOUTH);

        nhanDoanhThu = new JLabel("0 đ");
        nhanSoDon = new JLabel("0");
        nhanSoSanPham = new JLabel("0");
        nhanSapHet = new JLabel("0");

        khungThongKe.add(theDoanhThu = taoTheThongKe("DOANH THU", nhanDoanhThu, UIStyle.MAU_CHINH));
        khungThongKe.add(theHoaDon = taoTheThongKe("HÓA ĐƠN", nhanSoDon, UIStyle.MAU_THANH_CONG));
        khungThongKe.add(taoTheThongKe("MÃ SẢN PHẨM", nhanSoSanPham, UIStyle.MAU_THONG_TIN));
        khungThongKe.add(taoTheThongKe("SẮP HẾT HÀNG", nhanSapHet, UIStyle.MAU_CANH_BAO));

        khungGiua.add(tongKet, BorderLayout.NORTH);

        JPanel khungCacBang = Page.taoLuoi(830, 2, 1, 12);
        khungCacBang.setOpaque(false);

        JPanel khungTrai = theBanChay = UIStyle.taoKhung();
        khungTrai.setLayout(new BorderLayout(10, 10));
        JLabel tieuDeBanChay = new JLabel("5 sản phẩm bán chạy nhất");
        tieuDeBanChay.setFont(UIStyle.CHU_TIEU_DE_PHU);
        tieuDeBanChay.setForeground(UIStyle.MAU_CHU_CHINH);
        khungTrai.add(tieuDeBanChay, BorderLayout.NORTH);

        duLieuBanChay =
                new DefaultTableModel(new String[] {"Mã SP", "Tên sản phẩm", "Đã bán", "Trước giảm"}, 0) {
                    @Override
                    public boolean isCellEditable(int dong, int chiSoCot) {
                        return false;
                    }
                };
        JTable bangBanChay = new JTable(duLieuBanChay);
        UIStyle.dinhDangBang(bangBanChay);
        khungTrai.add(new JScrollPane(bangBanChay), BorderLayout.CENTER);

        JPanel khungPhai = UIStyle.taoKhung();
        khungPhai.setLayout(new BorderLayout(10, 10));
        JLabel tieuDeSapHet = new JLabel("Cần nhập thêm  ·  Tồn ≤ 5");
        tieuDeSapHet.setFont(UIStyle.CHU_TIEU_DE_PHU);
        tieuDeSapHet.setForeground(UIStyle.MAU_CANH_BAO);
        khungPhai.add(tieuDeSapHet, BorderLayout.NORTH);

        duLieuSapHet = new DefaultTableModel(
                new String[] {"Mã SP", "Tên điện thoại", "Hãng", "Tồn kho", "Giá bán"}, 0) {
            @Override
            public boolean isCellEditable(int dong, int chiSoCot) {
                return false;
            }
        };
        JTable bangSapHet = new JTable(duLieuSapHet);
        UIStyle.dinhDangBang(bangSapHet);
        khungPhai.add(new JScrollPane(bangSapHet), BorderLayout.CENTER);

        khungCacBang.add(khungTrai);
        khungCacBang.add(khungPhai);

        khungGiua.add(khungCacBang, BorderLayout.CENTER);

        add(khungGiua, BorderLayout.CENTER);
    }

    private JPanel taoTheThongKe(String tieuDe, JLabel nhanGiaTri, Color mauNhan) {
        JPanel the = new JPanel(new BorderLayout(8, 8));
        the.setBackground(Color.WHITE);
        the.setBorder(
                new CompoundBorder(new LineBorder(UIStyle.MAU_VIEN, 1, true), new EmptyBorder(15, 18, 15, 18)));

        JLabel nhanTieuDe = new JLabel(tieuDe);
        nhanTieuDe.setFont(UIStyle.CHU_DAM);
        nhanTieuDe.setForeground(UIStyle.MAU_CHU_PHU);

        nhanGiaTri.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nhanGiaTri.setForeground(mauNhan);

        the.add(nhanTieuDe, BorderLayout.NORTH);
        the.add(nhanGiaTri, BorderLayout.CENTER);
        return the;
    }

    public void taiLaiDuLieu() {
        StatisticsService xuLyThongKe = dieuKhien.layDichVuThongKe();

        boolean laQuanLy = dieuKhien.laQuanLy();
        for (JPanel khoiThongKe : new JPanel[] {theDoanhThu, theHoaDon, theBanChay, bieuDo})
            khoiThongKe.setVisible(laQuanLy);
        revalidate();
        if (laQuanLy) {
            bieuDo.hienDoanhThu(dieuKhien.layDichVuBanHang().layDanhSachHoaDon());
            nhanDoanhThu.setText(FormatUtil.dinhDangTien(xuLyThongKe.tinhTongDoanhThu()));
            nhanSoDon.setText(FormatUtil.dinhDangSo(xuLyThongKe.demHoaDon()));
        }
        nhanSoSanPham.setText(FormatUtil.dinhDangSo(xuLyThongKe.demSanPham()));
        nhanSapHet.setText(FormatUtil.dinhDangSo(xuLyThongKe.demSanPhamSapHet(5)) + " sp");

        duLieuBanChay.setRowCount(0);
        List<StatisticsService.TopProductItem> dsBanChay =
                laQuanLy ? xuLyThongKe.laySanPhamBanChay(5) : List.of();
        for (StatisticsService.TopProductItem matHang : dsBanChay) {
            duLieuBanChay.addRow(new Object[] {matHang.layMaSanPham(), matHang.layTenSanPham(),
                    matHang.layTongDaBan(), FormatUtil.dinhDangTien(matHang.layTongDoanhThu())});
        }

        duLieuSapHet.setRowCount(0);
        List<Product> dsSapHet = dieuKhien.layDichVuSanPham().laySanPhamSapHet(5);
        for (Product sanPham : dsSapHet) {
            duLieuSapHet.addRow(new Object[] {sanPham.layMa(), sanPham.layTen(), sanPham.layHang(),
                    sanPham.laySoLuongTon() + " chiếc", FormatUtil.dinhDangTien(sanPham.layGiaBan())});
        }
    }
}
