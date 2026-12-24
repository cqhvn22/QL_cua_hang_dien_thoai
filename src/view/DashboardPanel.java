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
    private final AppController appController;

    private final RevenueChart chart = new RevenueChart();
    private JPanel revenue, orders, top;
    private JLabel lblRevenueValue;
    private JLabel lblOrdersValue;
    private JLabel lblProductsValue;
    private JLabel lblLowStockValue;

    private DefaultTableModel topProductsTableModel;
    private DefaultTableModel lowStockTableModel;

    public DashboardPanel(AppController appController) {
        this.appController = appController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        // Top Header
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("Tổng quan");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_MAIN);

        JButton btnRefresh = UIStyle.createSecondaryButton("Làm mới dữ liệu");
        btnRefresh.addActionListener(e -> reloadData());

        topHeader.add(lblTitle, BorderLayout.WEST);
        topHeader.add(btnRefresh, BorderLayout.EAST);
        add(topHeader, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));
        centerPanel.setOpaque(false);

        // 1. KPI Metric Cards
        JPanel kpiPanel = Page.grid(830,4,2,12);
        kpiPanel.setOpaque(false);
        JPanel summary = new JPanel(new BorderLayout(0,12)) {
            public Dimension getPreferredSize() {
                return new Dimension(0,(chart.isVisible() && getParent().getParent().getWidth()<880 ? 184 : 88)
                        + (chart.isVisible() ? 157 : 0));
            }
        };
        summary.setOpaque(false);
        summary.add(kpiPanel);
        summary.add(chart,BorderLayout.SOUTH);

        lblRevenueValue = new JLabel("0 đ");
        lblOrdersValue = new JLabel("0");
        lblProductsValue = new JLabel("0");
        lblLowStockValue = new JLabel("0");

        kpiPanel.add(revenue = createKpiCard("DOANH THU", lblRevenueValue, UIStyle.PRIMARY));
        kpiPanel.add(orders = createKpiCard("HÓA ĐƠN", lblOrdersValue, UIStyle.SUCCESS));
        kpiPanel.add(createKpiCard("MÃ SẢN PHẨM", lblProductsValue, UIStyle.INFO));
        kpiPanel.add(createKpiCard("SẮP HẾT HÀNG", lblLowStockValue, UIStyle.DANGER));

        centerPanel.add(summary, BorderLayout.NORTH);

        // 2. Tables Split (Top Selling & Low Stock)
        JPanel tablesPanel = Page.grid(830,2,1,12);
        tablesPanel.setOpaque(false);

        // Left Card: Top Selling
        JPanel leftCard = top = UIStyle.createCardPanel();
        leftCard.setLayout(new BorderLayout(10, 10));
        JLabel lblTopTitle = new JLabel("5 sản phẩm bán chạy nhất");
        lblTopTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblTopTitle.setForeground(UIStyle.TEXT_MAIN);
        leftCard.add(lblTopTitle, BorderLayout.NORTH);

        topProductsTableModel = new DefaultTableModel(new String[]{"Mã SP", "Tên sản phẩm", "Đã bán", "Trước giảm"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblTop = new JTable(topProductsTableModel);
        UIStyle.styleTable(tblTop);
        leftCard.add(new JScrollPane(tblTop), BorderLayout.CENTER);

        // Right Card: Low Stock Warning
        JPanel rightCard = UIStyle.createCardPanel();
        rightCard.setLayout(new BorderLayout(10, 10));
        JLabel lblLowTitle = new JLabel("Cần nhập thêm  ·  Tồn ≤ 5");
        lblLowTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblLowTitle.setForeground(UIStyle.DANGER);
        rightCard.add(lblLowTitle, BorderLayout.NORTH);

        lowStockTableModel = new DefaultTableModel(new String[]{"Mã SP", "Tên điện thoại", "Hãng", "Tồn kho", "Giá bán"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblLowStock = new JTable(lowStockTableModel);
        UIStyle.styleTable(tblLowStock);
        rightCard.add(new JScrollPane(tblLowStock), BorderLayout.CENTER);

        tablesPanel.add(leftCard);
        tablesPanel.add(rightCard);

        centerPanel.add(tablesPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(UIStyle.BORDER_COLOR, 1, true),
                new EmptyBorder(15, 18, 15, 18)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UIStyle.FONT_BOLD);
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void reloadData() {
        StatisticsService statService = appController.getStatisticsService();

        boolean admin = appController.isAdmin();
        for (JPanel block : new JPanel[]{revenue, orders, top, chart}) block.setVisible(admin);
        revalidate();
        if (admin) {
            chart.showInvoices(appController.getSalesService().getAllInvoices());
            lblRevenueValue.setText(FormatUtil.formatCurrency(statService.getTotalRevenue()));
            lblOrdersValue.setText(FormatUtil.formatNumber(statService.getTotalInvoicesCount()));
        }
        lblProductsValue.setText(FormatUtil.formatNumber(statService.getTotalProductsCount()));
        lblLowStockValue.setText(FormatUtil.formatNumber(statService.getLowStockCount(5)) + " sp");

        // Reload Top Selling
        topProductsTableModel.setRowCount(0);
        List<StatisticsService.TopProductItem> topItems = admin ? statService.getTopSellingProducts(5) : List.of();
        for (StatisticsService.TopProductItem item : topItems) {
            topProductsTableModel.addRow(new Object[]{
                    item.getProductId(),
                    item.getProductName(),
                    item.getTotalSold(),
                    FormatUtil.formatCurrency(item.getTotalRevenue())
            });
        }

        // Reload Low Stock
        lowStockTableModel.setRowCount(0);
        List<Product> lowList = appController.getProductService().getLowStockProducts(5);
        for (Product p : lowList) {
            lowStockTableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getBrand(),
                    p.getStockQuantity() + " chiếc",
                    FormatUtil.formatCurrency(p.getPrice())
            });
        }
    }
}
