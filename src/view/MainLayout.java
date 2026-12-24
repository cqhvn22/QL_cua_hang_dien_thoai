package view;

import controller.AppController;
import model.User;
import util.UIStyle;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;

public class MainLayout extends JPanel {
    private final AppController dieuKhien;
    private final JLabel nhanNguoiDung = new JLabel();
    private final JLabel nhanVaiTro = new JLabel();
    private final CardLayout boCucTrang = new CardLayout();
    private final JPanel khungNoiDung = new JPanel(boCucTrang);
    private final JPanel thanhBen = new JPanel();
    private final JLabel nhanThuongHieu = new JLabel("TECHSTORE");
    private final JComboBox<String> danhMuc = new JComboBox<>();
    private final DashboardPanel trangTongQuan;
    private final ProductPanel trangSanPham;
    private final CustomerPanel trangKhachHang;
    private final ImportPanel trangNhapHang;
    private final SalesPanel trangBanHang;
    private final StatisticsPanel trangThongKe;
    private final StaffPanel trangNhanVien;
    private final Map<String, JButton> cacNutChuyenTrang = new LinkedHashMap<>();
    private final String[] dsTen = {
            "DASHBOARD", "PRODUCT", "CUSTOMER", "IMPORT", "SALES", "STATISTICS", "STAFF"};
    private final String[] cacTieuDe = {
            "Tổng quan", "Sản phẩm", "Khách hàng", "Nhập hàng", "Bán hàng", "Thống kê", "Nhân viên"};
    private String trangHienTai = "DASHBOARD";
    private boolean dangCapNhat;

    public MainLayout(AppController dieuKhien) {
        super(new BorderLayout());
        this.dieuKhien = dieuKhien;
        trangTongQuan = new DashboardPanel(dieuKhien);
        trangSanPham = new ProductPanel(dieuKhien);
        trangKhachHang = new CustomerPanel(dieuKhien);
        trangNhapHang = new ImportPanel(dieuKhien);
        trangBanHang = new SalesPanel(dieuKhien);
        trangThongKe = new StatisticsPanel(dieuKhien);
        trangNhanVien = new StaffPanel(dieuKhien, this::capNhatTieuDe, tenDangNhap -> {
            chuyenTrang("STATISTICS");
            trangThongKe.locTheoThuNgan(tenDangNhap);
        });
        khungNoiDung.add(Page.taoVungCuon(trangTongQuan, 880, 630, 1010), dsTen[0]);
        khungNoiDung.add(Page.taoVungCuon(trangSanPham, 850, 660, 1020), dsTen[1]);
        khungNoiDung.add(Page.taoVungCuon(trangKhachHang, 850, 580, 890), dsTen[2]);
        khungNoiDung.add(Page.taoVungCuon(trangNhapHang, 800, 568, 800), dsTen[3]);
        khungNoiDung.add(Page.taoVungCuon(trangBanHang, 890, 657, 1330), dsTen[4]);
        khungNoiDung.add(Page.taoVungCuon(trangThongKe, 880, 745, 1390), dsTen[5]);
        khungNoiDung.add(Page.taoVungCuon(trangNhanVien, 870, 580, 740), dsTen[6]);
        add(khungNoiDung);
        add(taoThanhTieuDe(), BorderLayout.NORTH);
        thanhBen.setLayout(new BoxLayout(thanhBen, BoxLayout.Y_AXIS));
        thanhBen.setBorder(new EmptyBorder(20, 12, 14, 12));
        thanhBen.setPreferredSize(new Dimension(186, 0));
        thanhBen.setBackground(UIStyle.NEN_THANH_BEN);
        for (int chiSo = 0; chiSo < dsTen.length; chiSo++) {
            String maTrang = dsTen[chiSo];
            JButton nut = UIStyle.taoNut(
                    cacTieuDe[chiSo], UIStyle.NEN_THANH_BEN, new Color(44, 68, 100), UIStyle.CHU_THANH_BEN);
            nut.setHorizontalAlignment(SwingConstants.LEFT);
            nut.setAlignmentX(LEFT_ALIGNMENT);
            nut.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            nut.setIcon(new NavIcon(chiSo));
            nut.setIconTextGap(13);
            nut.addActionListener(suKien -> chuyenTrang(maTrang));
            cacNutChuyenTrang.put(maTrang, nut);
            thanhBen.add(nut);
            thanhBen.add(Box.createVerticalStrut(6));
        }
        thanhBen.add(Box.createVerticalGlue());
        add(thanhBen, BorderLayout.WEST);
        danhMuc.addActionListener(suKien -> {
            if (!dangCapNhat && danhMuc.getSelectedIndex() >= 0)
                chuyenTrang(dsTen[danhMuc.getSelectedIndex()]);
        });
    }

    private JPanel taoThanhTieuDe() {
        JPanel thanhTren = new JPanel(new BorderLayout(8, 0));
        thanhTren.setBackground(Color.WHITE);
        thanhTren.setBorder(new EmptyBorder(10, 16, 10, 16));
        nhanThuongHieu.setFont(UIStyle.CHU_TIEU_DE);
        nhanThuongHieu.setForeground(UIStyle.MAU_CHINH);
        JPanel dauThanh = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        dauThanh.setOpaque(false);
        danhMuc.setFont(UIStyle.CHU_DAM);
        danhMuc.setPreferredSize(new Dimension(154, 34));
        dauThanh.add(nhanThuongHieu);
        dauThanh.add(danhMuc);
        thanhTren.add(dauThanh, BorderLayout.WEST);
        JPanel cuoiThanh = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        cuoiThanh.setOpaque(false);
        nhanNguoiDung.setFont(UIStyle.CHU_DAM);
        nhanVaiTro.setForeground(UIStyle.MAU_CHINH);
        JButton nutTaiKhoan = UIStyle.taoNutPhu("Tài khoản");
        JPopupMenu cacThaoTac = new JPopupMenu();
        cacThaoTac.add("Đổi mật khẩu").addActionListener(suKien -> doiMatKhauCaNhan());
        cacThaoTac.addSeparator();
        JMenuItem mucDangXuat = cacThaoTac.add("Đăng xuất");
        nutTaiKhoan.addActionListener(suKien -> cacThaoTac.show(nutTaiKhoan, 0, nutTaiKhoan.getHeight()));
        mucDangXuat.addActionListener(suKien -> {
            String thongBao = trangBanHang.coDuLieuChuaLuu() || trangNhapHang.coDuLieuChuaLuu()
                    ? "Đăng xuất sẽ bỏ giỏ hàng và phiếu nhập đang soạn. Tiếp tục?"
                    : "Bạn muốn đăng xuất khỏi TechStore?";
            if (JOptionPane.showConfirmDialog(this, thongBao, "Đăng xuất", JOptionPane.YES_NO_OPTION)
                    == JOptionPane.YES_OPTION)
                dieuKhien.dangXuat();
        });
        cuoiThanh.add(nhanNguoiDung);
        cuoiThanh.add(nhanVaiTro);
        cuoiThanh.add(nutTaiKhoan);
        thanhTren.add(cuoiThanh, BorderLayout.EAST);
        return thanhTren;
    }

    private void doiMatKhauCaNhan() {
        User nguoiDungMoi = AccountForms.doiMatKhau(
                this, dieuKhien.layDichVuTaiKhoan(), dieuKhien.layNguoiDangNhap().layTenDangNhap(), null);
        if (nguoiDungMoi != null) {
            dieuKhien.datNguoiDangNhap(nguoiDungMoi);
            JOptionPane.showMessageDialog(this, "Đã đổi mật khẩu.");
        }
    }

    @Override
    public void doLayout() {
        boolean rong = getWidth() >= 1120 && getHeight() >= 460;
        thanhBen.setVisible(rong);
        danhMuc.setVisible(!rong);
        nhanThuongHieu.setVisible(getWidth() >= 640);
        nhanNguoiDung.setVisible(getWidth() >= 780);
        nhanVaiTro.setVisible(getWidth() >= 465);
        super.doLayout();
    }

    public void chuyenTrang(String maTrang) {
        if (dieuKhien.layNguoiDangNhap() == null
                || (("STATISTICS".equals(maTrang) || "STAFF".equals(maTrang)) && !dieuKhien.laQuanLy()))
            return;
        dangCapNhat = true;
        try {
            for (int chiSo = 0; chiSo < dsTen.length; chiSo++) {
                boolean dangChon = dsTen[chiSo].equals(maTrang);
                cacNutChuyenTrang.get(dsTen[chiSo])
                        .setBackground(dangChon ? UIStyle.MAU_CHINH : UIStyle.NEN_THANH_BEN);
                if (dangChon)
                    danhMuc.setSelectedIndex(chiSo);
            }
        } finally {
            dangCapNhat = false;
        }
        trangHienTai = maTrang;
        boCucTrang.show(khungNoiDung, trangHienTai);
        switch (maTrang) {
            case "DASHBOARD" -> trangTongQuan.taiLaiDuLieu();
            case "PRODUCT" -> trangSanPham.taiDuLieu();
            case "CUSTOMER" -> trangKhachHang.taiDuLieu();
            case "IMPORT" -> trangNhapHang.taiDuLieu();
            case "SALES" -> trangBanHang.taiDuLieu();
            case "STATISTICS" -> trangThongKe.taiDuLieu();
            case "STAFF" -> trangNhanVien.taiDuLieu();
        }
    }

    private void capNhatTieuDe() {
        User nguoiDung = dieuKhien.layNguoiDangNhap();
        nhanNguoiDung.setText(nguoiDung.layHoTen());
        nhanNguoiDung.setPreferredSize(new Dimension(
                Math.min(185,
                        nhanNguoiDung.getFontMetrics(nhanNguoiDung.getFont()).stringWidth(nguoiDung.layHoTen())
                                + 6),
                24));
        nhanVaiTro.setText(nguoiDung.layVaiTro().layTenHienThi());
        revalidate();
    }

    public void capNhatNguoiDung(User nguoiDung) {
        capNhatTieuDe();
        boolean laQuanLy = dieuKhien.laQuanLy();
        cacNutChuyenTrang.get("STAFF").setVisible(laQuanLy);
        cacNutChuyenTrang.get("STATISTICS").setVisible(laQuanLy);
        dangCapNhat = true;
        danhMuc.setModel(new DefaultComboBoxModel<>(Arrays.copyOf(cacTieuDe, laQuanLy ? cacTieuDe.length : 5)));
        dangCapNhat = false;
        trangSanPham.capNhatQuyen();
        trangKhachHang.capNhatQuyen();
        chuyenTrang("DASHBOARD");
    }

    private record NavIcon(int viTri) implements Icon {
        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 18;
        }

        public void paintIcon(Component thanhPhan, Graphics doHoa, int toaDoX, int toaDoY) {
            Graphics2D netVe = (Graphics2D) doHoa.create();
            netVe.translate(toaDoX, toaDoY);
            netVe.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            netVe.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            netVe.setColor(thanhPhan.getForeground());
            switch (viTri) {
                case 0 -> {
                    for (int cot : new int[] {1, 10})
                        for (int hang : new int[] {1, 10})
                            netVe.drawRoundRect(cot, hang, 6, 6, 2, 2);
                }
                case 1 -> {
                    netVe.drawRoundRect(4, 1, 10, 16, 3, 3);
                    netVe.drawLine(8, 14, 10, 14);
                }
                case 2 -> {
                    netVe.drawOval(6, 1, 6, 6);
                    netVe.drawArc(2, 10, 14, 12, 0, 180);
                }
                case 3 -> {
                    netVe.drawLine(9, 1, 9, 11);
                    netVe.drawLine(5, 7, 9, 11);
                    netVe.drawLine(13, 7, 9, 11);
                    netVe.drawLine(2, 15, 16, 15);
                }
                case 4 -> {
                    netVe.drawRect(2, 6, 14, 10);
                    netVe.drawArc(6, 1, 6, 9, 0, 180);
                }
                case 6 -> {
                    netVe.drawOval(2, 2, 6, 6);
                    netVe.drawOval(11, 3, 4, 4);
                    netVe.drawArc(0, 10, 11, 12, 0, 180);
                    netVe.drawArc(9, 10, 8, 12, 0, 125);
                }
                case 5 -> {
                    netVe.drawLine(3, 16, 3, 9);
                    netVe.drawLine(9, 16, 9, 2);
                    netVe.drawLine(15, 16, 15, 6);
                }
            }
            netVe.dispose();
        }
    }
}
