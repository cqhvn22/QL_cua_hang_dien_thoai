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

final class RevenueChart extends JPanel {
    private final NavigableMap<LocalDate,Double> totals = new TreeMap<>();
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MM/yyyy");
    private boolean monthly;

    RevenueChart() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(0,145));
    }

    void showInvoices(List<Invoice> invoices) {
        showInvoices(invoices, false);
    }

    void showInvoices(List<Invoice> invoices, boolean monthly) {
        this.monthly = monthly;
        totals.clear();
        for (Invoice inv : invoices) {
            LocalDate date = inv.getInvoiceDate().toLocalDate();
            totals.merge(monthly ? date.withDayOfMonth(1) : date, inv.getFinalAmount(), Double::sum);
        }
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(UIStyle.FONT_BOLD);
        g.setColor(UIStyle.TEXT_MAIN);
        int limit = Math.max(1,(getWidth()-28)/115);
        int n = Math.min(totals.size(),limit);
        String unit = monthly ? "tháng" : "ngày";
        String title = totals.size()>n ? "Doanh thu · " + n + " " + unit + " có bán gần nhất" : "Doanh thu theo " + unit;
        g.drawString(title,14,22);
        if (n == 0) {
            g.setColor(UIStyle.TEXT_MUTED);
            g.drawString("Chưa có giao dịch trong kỳ",14,60);
        } else {
            var items = totals.entrySet().stream().skip(totals.size()-n).toList();
            double peak = Math.max(1,items.stream().mapToDouble(Map.Entry::getValue).max().orElse(0));
            int bottom = getHeight()-26, segment = (getWidth()-28)/n;
            g.setColor(UIStyle.BORDER_COLOR);
            for (int k=0;k<3;k++) g.drawLine(14,bottom-k*30,getWidth()-14,bottom-k*30);
            g.setFont(UIStyle.FONT_SMALL);
            for (int i=0;i<n;i++) {
                var item = items.get(i);
                int x = 14 + i*segment + segment/2;
                int h = (int)((bottom-48)*item.getValue()/peak);
                g.setColor(i==n-1 ? UIStyle.PRIMARY : new Color(114,157,238));
                g.fillRoundRect(x-26,bottom-h,52,h,8,8);
                g.setColor(UIStyle.TEXT_MAIN);
                String amount = FormatUtil.formatCurrency(item.getValue());
                g.drawString(amount,x-g.getFontMetrics().stringWidth(amount)/2,bottom-h-4);
                String date = item.getKey().format(monthly ? MONTH : DATE);
                g.setColor(UIStyle.TEXT_MUTED);
                g.drawString(date,x-g.getFontMetrics().stringWidth(date)/2,bottom+17);
            }
        }
        g.dispose();
    }
}
