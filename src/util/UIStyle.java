package util;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UIStyle {
    public static final Color MAU_CHINH = new Color(38, 89, 207);
    public static final Color MAU_CHINH_KHI_TRO = new Color(29, 69, 164);
    public static final Color MAU_CHINH_NHAT = new Color(238, 242, 255);

    public static final Color MAU_PHU = new Color(100, 116, 139);
    public static final Color MAU_THANH_CONG = new Color(5, 124, 100);
    public static final Color MAU_THANH_CONG_KHI_TRO = new Color(4, 98, 81);
    public static final Color MAU_CANH_BAO = new Color(187, 48, 66);
    public static final Color MAU_CANH_BAO_KHI_TRO = new Color(220, 38, 38);
    public static final Color MAU_LUU_Y = new Color(245, 158, 11);
    public static final Color MAU_THONG_TIN = new Color(14, 165, 233);

    public static final Color NEN_THANH_BEN = new Color(19, 37, 64);
    public static final Color NEN_MUC_KHI_TRO = new Color(30, 41, 59);
    public static final Color NEN_MUC_DANG_CHON = new Color(38, 89, 207);
    public static final Color CHU_THANH_BEN = new Color(226, 232, 240);
    public static final Color CHU_PHU_THANH_BEN = new Color(148, 163, 184);

    public static final Color NEN_CHINH = new Color(242, 246, 251);
    public static final Color NEN_THE = Color.WHITE;
    public static final Color MAU_VIEN = new Color(226, 232, 240);

    public static final Color MAU_CHU_CHINH = new Color(19, 37, 64);
    public static final Color MAU_CHU_PHU = new Color(100, 116, 139);

    public static final Font CHU_TIEU_DE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font CHU_TIEU_DE_PHU = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font CHU_DAU_BANG = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font CHU_DAM = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font CHU_THUONG = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font CHU_NHO = new Font("Segoe UI", Font.PLAIN, 11);

    public static JButton taoNutChinh(String noiDung) {
        return taoNut(noiDung, MAU_CHINH, MAU_CHINH_KHI_TRO, Color.WHITE);
    }

    public static JButton taoNutXacNhan(String noiDung) {
        return taoNut(noiDung, MAU_THANH_CONG, MAU_THANH_CONG_KHI_TRO, Color.WHITE);
    }

    public static JButton taoNutCanhBao(String noiDung) {
        return taoNut(noiDung, MAU_CANH_BAO, MAU_CANH_BAO_KHI_TRO, Color.WHITE);
    }

    public static JButton taoNutPhu(String noiDung) {
        return taoNut(noiDung, new Color(241, 245, 249), new Color(226, 232, 240), MAU_CHU_CHINH);
    }

    public static JButton taoNut(String noiDung, Color mauNen, Color nenKhiTroChuot, Color mauChu) {
        JButton nut = new JButton(noiDung) {
            private boolean dangTroChuot = false;

            {
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setOpaque(false);

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent suKien) {
                        dangTroChuot = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent suKien) {
                        dangTroChuot = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics doHoa) {
                Graphics2D netVe = (Graphics2D) doHoa.create();
                netVe.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                netVe.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                if (!isEnabled()) {
                    netVe.setColor(new Color(203, 213, 225));
                } else if (dangTroChuot) {
                    netVe.setColor(nenKhiTroChuot);
                } else {
                    netVe.setColor(getBackground());
                }

                netVe.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                if (mauNen.equals(new Color(241, 245, 249)) || mauNen.equals(Color.WHITE)) {
                    netVe.setColor(MAU_VIEN);
                    netVe.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }

                if (hasFocus()) {
                    netVe.setColor(new Color(106, 183, 255));
                    netVe.setStroke(new BasicStroke(2));
                    netVe.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 7, 7);
                }
                netVe.dispose();
                super.paintComponent(doHoa);
            }
        };

        nut.setFont(CHU_DAM);
        nut.setBackground(mauNen);
        nut.setForeground(mauChu);
        nut.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nut.setBorder(new EmptyBorder(8, 12, 8, 12));
        return nut;
    }

    public static JTextField taoONhap() {
        JTextField oNhap = new JTextField();
        oNhap.setFont(CHU_THUONG);
        oNhap.setBorder(new CompoundBorder(new LineBorder(MAU_VIEN, 1, true), new EmptyBorder(6, 10, 6, 10)));
        oNhap.setBackground(Color.WHITE);
        return oNhap;
    }

    public static JPasswordField taoOMatKhau() {
        JPasswordField oMatKhau = new JPasswordField();
        oMatKhau.setFont(CHU_THUONG);
        oMatKhau.setBorder(
                new CompoundBorder(new LineBorder(MAU_VIEN, 1, true), new EmptyBorder(6, 10, 6, 10)));
        oMatKhau.setBackground(Color.WHITE);
        return oMatKhau;
    }

    public static <T> JComboBox<T> taoDanhSachChon(T[] cacMuc) {
        JComboBox<T> danhSachChon = new JComboBox<>(cacMuc);
        danhSachChon.setFont(CHU_THUONG);
        danhSachChon.setBackground(Color.WHITE);
        danhSachChon.setBorder(
                new CompoundBorder(new LineBorder(MAU_VIEN, 1, true), new EmptyBorder(4, 6, 4, 6)));
        return danhSachChon;
    }

    public static JPanel taoKhung() {
        JPanel the = new JPanel();
        the.setBackground(NEN_THE);
        the.setBorder(new CompoundBorder(new LineBorder(MAU_VIEN, 1, true), new EmptyBorder(12, 12, 12, 12)));
        return the;
    }

    public static void dinhDangBang(JTable bang) {
        bang.setFont(CHU_THUONG);
        bang.setRowHeight(32);
        bang.setSelectionBackground(MAU_CHINH_NHAT);
        bang.setSelectionForeground(MAU_CHINH);
        bang.setGridColor(new Color(241, 245, 249));
        bang.setShowVerticalLines(false);
        bang.setShowHorizontalLines(true);
        bang.setFillsViewportHeight(true);

        JTableHeader dauBang = bang.getTableHeader();
        dauBang.setFont(CHU_DAM);
        dauBang.setBackground(new Color(241, 245, 249));
        dauBang.setForeground(MAU_CHU_CHINH);
        dauBang.setPreferredSize(new Dimension(dauBang.getWidth(), 38));
        dauBang.setReorderingAllowed(false);
        dauBang.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable bang, Object giaTri, boolean dangChon, boolean coTieuDiem, int dong, int cot) {
                super.getTableCellRendererComponent(bang, giaTri, false, false, dong, cot);
                setBackground(new Color(234, 240, 249));
                setForeground(new Color(49, 71, 103));
                setFont(CHU_DAM);
                setBorder(new EmptyBorder(0, 7, 0, 7));
                setHorizontalAlignment(laCotSo(bang.getColumnName(cot)) ? RIGHT : LEFT);
                return this;
            }
        });
        bang.setForeground(MAU_CHU_CHINH);
        bang.setBackground(NEN_THE);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable bang, Object giaTri, boolean dangChon, boolean coTieuDiem, int dong, int cot) {
                super.getTableCellRendererComponent(bang, giaTri, dangChon, coTieuDiem, dong, cot);
                if (!dangChon)
                    setBackground(dong % 2 == 0 ? Color.WHITE : new Color(247, 250, 254));
                setToolTipText(giaTri == null ? null : giaTri.toString());
                setBorder(new EmptyBorder(0, 7, 0, 7));
                setHorizontalAlignment(laCotSo(bang.getColumnName(cot)) ? RIGHT : LEFT);
                return this;
            }
        });
        int doRongNhoNhat = 0;
        for (int chiSo = 0; chiSo < bang.getColumnCount(); chiSo++) {
            var cotBang = bang.getColumnModel().getColumn(chiSo);
            String tieuDe = bang.getColumnName(chiSo);
            int chieuRong = dauBang.getFontMetrics(CHU_DAM).stringWidth(tieuDe) + 18;
            if (tieuDe.startsWith("Tên") || tieuDe.equals("Họ và tên"))
                chieuRong = Math.max(chieuRong, 150);
            if (tieuDe.startsWith("Ngày"))
                chieuRong = Math.max(chieuRong, 158);
            if (tieuDe.startsWith("Mã"))
                chieuRong = Math.max(chieuRong, 69);
            if (tieuDe.equals("Mã HĐ") || tieuDe.equals("Mã PN"))
                chieuRong = Math.max(chieuRong, 155);
            if (tieuDe.contains("điện thoại") && tieuDe.startsWith("Số"))
                chieuRong = Math.max(chieuRong, 110);
            if (laCotTien(tieuDe))
                chieuRong = Math.max(chieuRong, 113);
            cotBang.setMinWidth(chieuRong);
            cotBang.setPreferredWidth(chieuRong);
            doRongNhoNhat += chieuRong;
        }
        int canThiet = doRongNhoNhat;
        bang.addHierarchyListener(suKien -> {
            if (bang.getParent() instanceof JViewport vungNhin && vungNhin.getClientProperty("fit") == null) {
                vungNhin.putClientProperty("fit", true);
                Runnable dieuChinhCot = () -> {
                    int cheDo = vungNhin.getWidth() < canThiet ? JTable.AUTO_RESIZE_OFF
                                                               : JTable.AUTO_RESIZE_ALL_COLUMNS;
                    if (cheDo != bang.getAutoResizeMode())
                        bang.setAutoResizeMode(cheDo);
                };
                vungNhin.addChangeListener(suKienCuon -> dieuChinhCot.run());
                dieuChinhCot.run();
            }
        });
    }

    private static boolean laCotTien(String tieuDe) {
        return tieuDe.matches("(?iu).*(giá|tiền|doanh|thanh toán|trước giảm).*");
    }

    private static boolean laCotSo(String tieuDe) {
        return laCotTien(tieuDe) || tieuDe.matches("SL|Tồn.*|Đã bán.*|Số lượng|STT");
    }

    public static void dinhDangONhapTien(JTextField truong) {
        truong.setHorizontalAlignment(JTextField.RIGHT);
        var taiLieu = (javax.swing.text.AbstractDocument) truong.getDocument();
        taiLieu.setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(FilterBypass boLocNhap, int viTriChen, String noiDung,
                    javax.swing.text.AttributeSet thuocTinh) throws javax.swing.text.BadLocationException {
                replace(boLocNhap, viTriChen, 0, noiDung, thuocTinh);
            }
            @Override
            public void remove(FilterBypass boLocNhap, int viTriChen, int doDai)
                    throws javax.swing.text.BadLocationException {
                replace(boLocNhap, viTriChen, doDai, "", null);
            }
            @Override
            public void replace(FilterBypass boLocNhap, int viTriChen, int doDai, String noiDung,
                    javax.swing.text.AttributeSet thuocTinh) throws javax.swing.text.BadLocationException {
                String chuoiCu = taiLieu.getText(0, taiLieu.getLength());
                String chuoiGoc = chuoiCu.substring(0, viTriChen) + (noiDung == null ? "" : noiDung)
                        + chuoiCu.substring(viTriChen + doDai);
                if (doDai == 1 && noiDung != null && noiDung.isEmpty() && chuoiCu.charAt(viTriChen) == '.'
                        && viTriChen > 0)
                    chuoiGoc = chuoiGoc.substring(0, viTriChen - 1) + chuoiGoc.substring(viTriChen);
                String chuoiSo = chuoiGoc.replace(".", "").replace(",", "");
                String ketQua = chuoiGoc;
                if (chuoiSo.matches("[0-9]{1,16}")
                        && (noiDung == null || noiDung.length() <= 1
                                || noiDung.matches("[0-9]+|[0-9]{1,3}([.,][0-9]{3})+")))
                    ketQua = FormatUtil.dinhDangSo(Long.parseLong(chuoiSo));
                else if (chuoiSo.isEmpty() && chuoiGoc.isEmpty())
                    ketQua = "";
                boLocNhap.replace(0, taiLieu.getLength(), ketQua, thuocTinh);
            }
        });
    }
}
