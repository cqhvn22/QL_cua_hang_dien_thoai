package view;

import service.StatisticsService.StaffSales;
import util.FileIOUtil;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Locale;

final class StaffSalesPanel extends JPanel {
    private final JLabel heading = new JLabel();
    private final JButton export = UIStyle.createPrimaryButton("Xuất danh sách");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Nhân viên", "Tài khoản", "Hóa đơn", "Đã bán", "Doanh số sau giảm giá"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<StaffSales> rows = List.of();
    private String period;
    private double maximum;

    StaffSalesPanel() {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        setBackground(Color.WHITE);
        heading.setFont(UIStyle.FONT_SUBTITLE);
        heading.setForeground(UIStyle.TEXT_MAIN);
        export.addActionListener(e -> saveReport());
        add(Page.toolbar(heading, export, 600), BorderLayout.NORTH);
        UIStyle.styleTable(table);
        table.setRowHeight(46);
        table.getColumnModel().getColumn(4).setCellRenderer(new SalesBar());
        add(new JScrollPane(table) {
            private int layout = -1;
            @Override public void doLayout() {
                int next = getWidth() >= 820 ? 2 : getWidth() >= 620 ? 1 : 0;
                if (layout != next) {
                    layout = next;
                    setWidths(next);
                }
                super.doLayout();
            }
        });
        JLabel legend = new JLabel("Thanh dài nhất là doanh số cao nhất trong kỳ.");
        legend.setFont(UIStyle.FONT_SMALL);
        legend.setForeground(UIStyle.TEXT_MUTED);
        add(legend, BorderLayout.SOUTH);
    }

    private void setWidths(int layout) {
        // Khi cửa sổ hẹp, ưu tiên giữ tên và thanh doanh số cạnh nhau.
        int[] widths = switch (layout) {
            case 2 -> new int[]{190, 125, 85, 80, 320};
            case 1 -> new int[]{165, 0, 80, 75, 260};
            default -> new int[]{130, 0, 0, 0, 220};
        };
        for (int i = 0; i < widths.length; i++) {
            var column = table.getColumnModel().getColumn(i);
            column.setMinWidth(0);
            column.setMaxWidth(i == 4 ? Integer.MAX_VALUE : widths[i]);
            column.setMinWidth(widths[i]);
            column.setPreferredWidth(widths[i]);
            column.setWidth(widths[i]);
        }
    }

    void showSales(String period, List<StaffSales> sales) {
        this.period = period;
        rows = List.copyOf(sales);
        maximum = rows.stream().mapToDouble(StaffSales::revenue).max().orElse(0);
        heading.setText(period + "  ·  " + rows.size() + " tài khoản");
        model.setRowCount(0);
        for (StaffSales row : rows) {
            model.addRow(new Object[]{row.fullName(), row.username(), row.orders(), row.units(),
                    FormatUtil.formatCurrency(row.revenue())});
        }
        export.setEnabled(!rows.isEmpty());
    }

    private final class SalesBar extends DefaultTableCellRenderer {
        private double fraction;

        @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                 boolean focus, int row, int column) {
            super.getTableCellRendererComponent(t, value, selected, false, row, column);
            setHorizontalAlignment(RIGHT);
            setFont(UIStyle.FONT_BOLD);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 12));
            if (!selected) setBackground(row % 2 == 0 ? Color.WHITE : new Color(247, 250, 254));
            fraction = maximum == 0 ? 0 : rows.get(row).revenue() / maximum;
            return this;
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth() - Math.max(160, g.getFontMetrics().stringWidth(getText()) + 36);
            int y = (getHeight() - 16) / 2;
            g.setColor(UIStyle.BORDER_COLOR);
            g.fillRoundRect(8, y, width, 16, 10, 10);
            g.setColor(UIStyle.PRIMARY);
            if (fraction > 0) g.fillRoundRect(8, y, Math.max(2, (int)Math.round(width * fraction)), 16, 10, 10);
            g.dispose();
        }
    }

    private void saveReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Xuất doanh số nhân viên");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Văn bản (*.txt)", "txt"));
        chooser.setSelectedFile(new File("Doanh-so-" + period.replace('/', '-').replace(' ', '-') + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String path = chooser.getSelectedFile().getAbsolutePath();
        if (!path.toLowerCase(Locale.ROOT).endsWith(".txt")) path += ".txt";
        File file = new File(path);
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                "Ghi đè tệp " + file.getName() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            writeReport(file);
            JOptionPane.showMessageDialog(this, "Đã xuất " + rows.size() + " dòng vào " + path);
        } catch (FileIOUtil.StorageException ex) {
            JOptionPane.showMessageDialog(this, "Không thể lưu báo cáo. Hãy kiểm tra thư mục hoặc đóng tệp đang mở.",
                    "Lỗi xuất danh sách", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void writeReport(File file) {
        StringBuilder text = new StringBuilder("DOANH SỐ NHÂN VIÊN SAU GIẢM GIÁ - ");
        text.append(period).append("\r\n\r\n");
        for (StaffSales row : rows) {
            text.append(row.fullName()).append(" (").append(row.username()).append(") - ")
                    .append(row.orders()).append(" hóa đơn - ")
                    .append(row.units()).append(" máy - ")
                    .append(FormatUtil.formatCurrency(row.revenue())).append("\r\n");
        }
        FileIOUtil.writeTextFile(file.getAbsolutePath(), text.toString());
    }
}
