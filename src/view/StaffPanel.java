package view;

import controller.AppController;
import model.Role;
import service.UserService;
import service.UserService.Profile;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

final class StaffPanel extends JPanel {
    private final AppController dieuKhien;
    private final UserService xuLyTaiKhoan;
    private final Runnable capNhatTieuDe;
    private final JTextField oTimKiem = UIStyle.taoONhap();
    private final JComboBox<String> locVaiTro =
            UIStyle.taoDanhSachChon(new String[] {"Mọi vai trò", "Quản lý", "Nhân viên"});
    private final JComboBox<String> locTrangThai = UIStyle.taoDanhSachChon(
            new String[] {"Mọi trạng thái", "Hoạt động", "Chờ đổi mật khẩu", "Đã khóa"});
    private final DefaultTableModel duLieuNhanVien =
            new DefaultTableModel(new String[] {"Họ và tên", "Tên đăng nhập", "Vai trò", "Trạng thái",
                                          "Số điện thoại", "Email", "Ngày tạo"},
                    0) {
                @Override
                public boolean isCellEditable(int dong, int cot) {
                    return false;
                }
            };
    private final JTable bang = new JTable(duLieuNhanVien);
    private final JLabel nhanSoLuong = new JLabel();
    private final JLabel nhanChiTiet = new JLabel();
    private final JLabel nhanThongBao = new JLabel();
    private final JButton nutSua = UIStyle.taoNutPhu("Sửa hồ sơ");
    private final JButton nutDatLai = UIStyle.taoNutPhu("Đặt lại mật khẩu");
    private final JButton nutKhoa = UIStyle.taoNutPhu("Khóa");
    private final JButton nutXoa = UIStyle.taoNutCanhBao("Xóa");
    private final JButton nutXemHoaDon = UIStyle.taoNutChinh("Xem hóa đơn");
    private List<Profile> dsHoSo = List.of();
    private List<Profile> dsHienThi = List.of();

    StaffPanel(AppController dieuKhien, Runnable capNhatTieuDe, Consumer<String> xemHoaDon) {
        super(new BorderLayout(0, 12));
        this.dieuKhien = dieuKhien;
        this.xuLyTaiKhoan = dieuKhien.layDichVuTaiKhoan();
        this.capNhatTieuDe = capNhatTieuDe;
        setBackground(UIStyle.NEN_CHINH);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel tieuDe = new JLabel("Nhân viên");
        tieuDe.setFont(UIStyle.CHU_TIEU_DE);
        tieuDe.setForeground(UIStyle.MAU_CHU_CHINH);
        JButton nutThem = UIStyle.taoNutChinh("+ Thêm nhân viên");
        nutThem.addActionListener(suKien -> suaHoSo(null));
        add(Page.taoThanhCongCu(tieuDe, nutThem, 0), BorderLayout.NORTH);

        JPanel the = UIStyle.taoKhung();
        the.setLayout(new BorderLayout(0, 10));
        JPanel cacBoLoc = Page.taoLuoi(790, 2, 1, 8);
        JPanel khungTim = new JPanel(new BorderLayout(6, 0));
        khungTim.setOpaque(false);
        khungTim.add(new JLabel("Tìm"), BorderLayout.WEST);
        oTimKiem.setToolTipText("Tên, tài khoản, số điện thoại hoặc email");
        khungTim.add(oTimKiem);
        JButton nutBoLoc = UIStyle.taoNutPhu("Bỏ lọc");
        nutBoLoc.addActionListener(suKien -> xoaBoLoc());
        khungTim.add(nutBoLoc, BorderLayout.EAST);
        cacBoLoc.add(khungTim);
        JPanel luaChon = Page.taoLuoi(0, 2, 2, 8);
        luaChon.add(locVaiTro);
        luaChon.add(locTrangThai);
        cacBoLoc.add(luaChon);
        JPanel phanDau = new JPanel(new BorderLayout(0, 9)) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(0, getWidth() < 790 ? 110 : 67);
            }
        };
        phanDau.setOpaque(false);
        nhanSoLuong.setFont(UIStyle.CHU_DAM);
        nhanSoLuong.setForeground(UIStyle.MAU_CHU_PHU);
        phanDau.add(cacBoLoc);
        phanDau.add(nhanSoLuong, BorderLayout.SOUTH);
        the.add(phanDau, BorderLayout.NORTH);
        UIStyle.dinhDangBang(bang);
        bang.setRowHeight(39);
        bang.getColumnModel().getColumn(2).setMinWidth(102);
        bang.setAutoCreateRowSorter(true);
        bang.getColumnModel().getColumn(3).setMinWidth(144);
        bang.getColumnModel().getColumn(5).setMinWidth(178);
        bang.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable bang, Object giaTri, boolean dangChon, boolean tieuDiem, int dong, int chiSoCot) {
                super.getTableCellRendererComponent(bang, giaTri, dangChon, false, dong, chiSoCot);
                setFont(UIStyle.CHU_DAM);
                setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 7));
                setForeground(switch (giaTri.toString()) {
                    case "Đã khóa" -> UIStyle.MAU_CANH_BAO;
                    case "Hoạt động" -> UIStyle.MAU_THANH_CONG;
                    default -> new Color(151, 85, 8);
                });
                return this;
            }
        });
        bang.getSelectionModel().addListSelectionListener(suKien -> {
            if (!suKien.getValueIsAdjusting())
                capNhatLuaChon();
        });
        the.add(new JScrollPane(bang));
        add(the);

        JPanel phanDuoi = UIStyle.taoKhung();
        phanDuoi.setLayout(new BorderLayout(0, 10));
        nhanChiTiet.setFont(UIStyle.CHU_TIEU_DE_PHU);
        nhanChiTiet.setForeground(UIStyle.MAU_CHU_CHINH);
        phanDuoi.add(Page.taoThanhCongCu(nhanChiTiet, nutXemHoaDon, 575), BorderLayout.NORTH);
        JPanel cacThaoTac = Page.taoLuoi(625, 4, 2, 7);
        cacThaoTac.add(nutSua);
        cacThaoTac.add(nutDatLai);
        cacThaoTac.add(nutKhoa);
        cacThaoTac.add(nutXoa);
        JPanel cacNut = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(0, getWidth() < 625 ? 81 : 37);
            }
        };
        cacNut.setOpaque(false);
        cacNut.add(cacThaoTac);
        phanDuoi.add(cacNut);
        nhanThongBao.setForeground(UIStyle.MAU_CHU_PHU);
        phanDuoi.add(nhanThongBao, BorderLayout.SOUTH);
        add(phanDuoi, BorderLayout.SOUTH);

        nutSua.addActionListener(suKien -> suaHoSo(layHoSoDangChon()));
        nutDatLai.addActionListener(suKien -> {
            Profile hoSo = layHoSoDangChon();
            if (hoSo != null && AccountForms.capLaiMatKhau(this, xuLyTaiKhoan, hoSo.tenDangNhap()))
                taiLaiDanhSach(hoSo.tenDangNhap());
        });
        nutKhoa.addActionListener(suKien -> xacNhanThayDoi(false));
        nutXoa.addActionListener(suKien -> xacNhanThayDoi(true));
        nutXemHoaDon.addActionListener(suKien -> {
            Profile hoSo = layHoSoDangChon();
            if (hoSo != null)
                xemHoaDon.accept(hoSo.tenDangNhap());
        });
        oTimKiem.getDocument().addDocumentListener(new TextChange(this::locDanhSach));
        locVaiTro.addActionListener(suKien -> locDanhSach());
        locTrangThai.addActionListener(suKien -> locDanhSach());
        capNhatLuaChon();
    }

    void taiDuLieu() {
        if (!dieuKhien.laQuanLy())
            return;
        Profile hoSoCu = layHoSoDangChon();
        taiLaiDanhSach(hoSoCu == null ? null : hoSoCu.tenDangNhap());
    }

    private void taiLaiDanhSach(String tenDangNhap) {
        dsHoSo = xuLyTaiKhoan.layDanhSachTaiKhoan();
        locDanhSach();
        if (tenDangNhap == null)
            return;
        for (int chiSo = 0; chiSo < dsHienThi.size(); chiSo++) {
            if (dsHienThi.get(chiSo).tenDangNhap().equalsIgnoreCase(tenDangNhap)) {
                int dong = bang.convertRowIndexToView(chiSo);
                bang.setRowSelectionInterval(dong, dong);
                bang.scrollRectToVisible(bang.getCellRect(dong, 0, true));
                break;
            }
        }
    }

    private void xoaBoLoc() {
        oTimKiem.setText("");
        locVaiTro.setSelectedIndex(0);
        locTrangThai.setSelectedIndex(0);
    }

    private void locDanhSach() {
        String tuKhoa = oTimKiem.getText().strip().toLowerCase(Locale.ROOT);
        bang.clearSelection();
        duLieuNhanVien.setRowCount(0);
        dsHienThi =
                dsHoSo.stream()
                        .filter(hoSo
                                -> locVaiTro.getSelectedIndex() == 0
                                        || hoSo.vaiTro().layTenHienThi().equals(locVaiTro.getSelectedItem()))
                        .filter(hoSo
                                -> locTrangThai.getSelectedIndex() == 0
                                        || hoSo.trangThai().equals(locTrangThai.getSelectedItem()))
                        .filter(hoSo
                                -> String
                                        .join(" ", hoSo.tenDangNhap(), hoSo.hoTen(),
                                                Objects.toString(hoSo.soDienThoai(), ""),
                                                Objects.toString(hoSo.diaChiEmail(), ""))
                                        .toLowerCase(Locale.ROOT)
                                        .contains(tuKhoa))
                        .toList();
        for (Profile hoSo : dsHienThi)
            duLieuNhanVien.addRow(new Object[] {hoSo.hoTen(), hoSo.tenDangNhap(), hoSo.vaiTro().layTenHienThi(),
                    hoSo.trangThai(), hoSo.soDienThoai(), hoSo.diaChiEmail(),
                    FormatUtil.dinhDangNgay(hoSo.ngayTao())});
        nhanSoLuong.setText(dsHienThi.isEmpty()
                        ? "Không có tài khoản phù hợp. Hãy thử bỏ lọc."
                        : "Hiển thị " + dsHienThi.size() + " / " + dsHoSo.size() + " tài khoản");
        capNhatLuaChon();
    }

    private Profile layHoSoDangChon() {
        int dong = bang.getSelectedRow();
        return dong < 0 ? null : dsHienThi.get(bang.convertRowIndexToModel(dong));
    }

    private boolean laTaiKhoanDuocBaoVe(Profile hoSo) {
        return hoSo.tenDangNhap().equalsIgnoreCase("admin")
                || hoSo.tenDangNhap().equalsIgnoreCase(dieuKhien.layNguoiDangNhap().layTenDangNhap());
    }

    private void capNhatLuaChon() {
        Profile hoSo = layHoSoDangChon();
        boolean duocPhep = hoSo != null && !laTaiKhoanDuocBaoVe(hoSo);
        nutSua.setEnabled(hoSo != null);
        nutDatLai.setEnabled(duocPhep);
        nutKhoa.setEnabled(duocPhep);
        nutKhoa.setText(hoSo != null && hoSo.biKhoa() ? "Mở khóa" : "Khóa");
        nutXemHoaDon.setEnabled(hoSo != null);
        if (hoSo == null) {
            nhanChiTiet.setToolTipText(null);
            nhanChiTiet.setText("Chọn một nhân viên trong bảng");
            nhanThongBao.setText("Khóa tài khoản nghỉ việc để giữ lịch sử giao dịch.");
            nutXoa.setEnabled(false);
            return;
        }
        long soHoaDon =
                dieuKhien.layDichVuBanHang()
                        .layDanhSachHoaDon()
                        .stream()
                        .filter(hoaDon -> hoSo.tenDangNhap().equalsIgnoreCase(hoaDon.layTenDangNhapThuNgan()))
                        .count();
        long soPhieuNhap =
                dieuKhien.layDichVuNhapHang()
                        .layDanhSachPhieuNhap()
                        .stream()
                        .filter(phieuNhap -> hoSo.tenDangNhap().equalsIgnoreCase(phieuNhap.layNguoiLap()))
                        .count();
        nhanChiTiet.setText(
                hoSo.tenDangNhap() + "   ·   " + soHoaDon + " hóa đơn   ·   " + soPhieuNhap + " phiếu nhập");
        nhanChiTiet.setToolTipText(nhanChiTiet.getText());
        nutXoa.setEnabled(duocPhep && hoSo.biKhoa() && soHoaDon + soPhieuNhap == 0);
        nhanThongBao.setText(!duocPhep               ? "Tài khoản được bảo vệ. Đổi mật khẩu ở mục Tài khoản."
                        : soHoaDon + soPhieuNhap > 0 ? "Đã có chứng từ. Có thể khóa tài khoản để giữ lịch sử."
                                                     : "Chỉ xóa được tài khoản đã khóa và chưa lập chứng từ.");
    }

    private void suaHoSo(Profile hoSo) {
        String tenDangNhapDaLuu =
                AccountForms.nhapHoSo(this, xuLyTaiKhoan, hoSo, hoSo != null && laTaiKhoanDuocBaoVe(hoSo));
        if (tenDangNhapDaLuu != null) {
            xoaBoLoc();
            taiLaiDanhSach(tenDangNhapDaLuu);
            capNhatTieuDe.run();
        }
    }

    private void xacNhanThayDoi(boolean canXoa) {
        Profile hoSo = layHoSoDangChon();
        if (hoSo == null)
            return;
        String thaoTac = canXoa ? "Xóa vĩnh viễn" : hoSo.biKhoa() ? "Mở khóa" : "Khóa";
        if (JOptionPane.showConfirmDialog(this, thaoTac + " tài khoản " + hoSo.tenDangNhap() + "?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                != JOptionPane.YES_OPTION)
            return;
        try {
            if (canXoa)
                xuLyTaiKhoan.xoaTaiKhoan(hoSo.tenDangNhap());
            else
                xuLyTaiKhoan.datTrangThaiKhoa(hoSo.tenDangNhap(), !hoSo.biKhoa());
            taiLaiDanhSach(canXoa ? null : hoSo.tenDangNhap());
        } catch (Exception loi) {
            JOptionPane.showMessageDialog(this, loi.getMessage(), "Chưa lưu", JOptionPane.ERROR_MESSAGE);
        }
    }
}
