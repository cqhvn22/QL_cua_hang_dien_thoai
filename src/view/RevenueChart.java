package view;

import model.Invoice;
import util.FormatUtil;
import util.UIStyle;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/** Mỗi cột biểu diễn doanh thu sau giảm giá của một ngày có bán hàng. */
final class RevenueChart extends JPanel {
    private final NavigableMap<LocalDate, Double> doanhThuTheoNgay = new TreeMap<>();
    private static final DateTimeFormatter MAU_NGAY = DateTimeFormatter.ofPattern("dd/MM/yy");

    RevenueChart() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(0, 145));
    }

    void hienDoanhThu(List<Invoice> dsHoaDon) {
        doanhThuTheoNgay.clear();
        for (Invoice hoaDon : dsHoaDon)
            doanhThuTheoNgay.merge(hoaDon.layNgayLap().toLocalDate(), hoaDon.layTienPhaiTra(), Double::sum);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics doHoa) {
        super.paintComponent(doHoa);
        Graphics2D netVe = (Graphics2D) doHoa.create();
        netVe.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        netVe.setFont(UIStyle.CHU_DAM);
        netVe.setColor(UIStyle.MAU_CHU_CHINH);
        int gioiHan = Math.max(1, (getWidth() - 28) / 115);
        int soNgay = Math.min(doanhThuTheoNgay.size(), gioiHan);
        String tieuDe = doanhThuTheoNgay.size() > soNgay ? "Doanh thu · " + soNgay + " ngày có bán gần nhất"
                                                         : "Doanh thu theo ngày";
        netVe.drawString(tieuDe, 14, 22);
        if (soNgay == 0) {
            netVe.setColor(UIStyle.MAU_CHU_PHU);
            netVe.drawString("Chưa có giao dịch trong kỳ", 14, 60);
        } else {
            var cacNgay = doanhThuTheoNgay.entrySet().stream().skip(doanhThuTheoNgay.size() - soNgay).toList();
            double caoNhat = Math.max(1, cacNgay.stream().mapToDouble(Map.Entry::getValue).max().orElse(0));
            int dayBieuDo = getHeight() - 26, doRongMoiCot = (getWidth() - 28) / soNgay;
            netVe.setColor(UIStyle.MAU_VIEN);
            for (int soThuTuVach = 0; soThuTuVach < 3; soThuTuVach++)
                netVe.drawLine(14, dayBieuDo - soThuTuVach * 30, getWidth() - 14, dayBieuDo - soThuTuVach * 30);
            netVe.setFont(UIStyle.CHU_NHO);
            for (int chiSo = 0; chiSo < soNgay; chiSo++) {
                var duLieuNgay = cacNgay.get(chiSo);
                int toaDoX = 14 + chiSo * doRongMoiCot + doRongMoiCot / 2;
                int caoCot = (int) ((dayBieuDo - 48) * duLieuNgay.getValue() / caoNhat);
                netVe.setColor(chiSo == soNgay - 1 ? UIStyle.MAU_CHINH : new Color(114, 157, 238));
                netVe.fillRoundRect(toaDoX - 26, dayBieuDo - caoCot, 52, caoCot, 8, 8);
                netVe.setColor(UIStyle.MAU_CHU_CHINH);
                String soTien = FormatUtil.dinhDangTien(duLieuNgay.getValue());
                netVe.drawString(soTien, toaDoX - netVe.getFontMetrics().stringWidth(soTien) / 2,
                        dayBieuDo - caoCot - 4);
                String ngay = duLieuNgay.getKey().format(MAU_NGAY);
                netVe.setColor(UIStyle.MAU_CHU_PHU);
                netVe.drawString(ngay, toaDoX - netVe.getFontMetrics().stringWidth(ngay) / 2, dayBieuDo + 17);
            }
        }
        netVe.dispose();
    }
}
