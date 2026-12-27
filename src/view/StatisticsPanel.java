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
    private final AppController appController;

    private final RevenueChart chart = new RevenueChart();
    private JComboBox<String> cbTimeFilter;
    private final JComboBox<String> seller = UIStyle.createComboBox(new String[]{"Tất cả thu ngân"});
    private final JTextField query = new JTextField() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !hasFocus()) {
                g.setColor(UIStyle.TEXT_MUTED);
                String hint = getWidth() < 328 ? "Tìm hóa đơn" : "Tìm mã hóa đơn, tên khách hoặc số điện thoại";
                g.drawString(hint, getInsets().left, (getHeight() + g.getFontMetrics().getAscent()) / 2 - 1);
            }
        }
    };
    private boolean loading;
    private JLabel lblFilteredRevenue;
    private JLabel lblFilteredOrders;
    private JLabel lblFilteredItemsSold;

    private JTable tblInvoices;
    private DefaultTableModel invoiceTableModel;

    private JTable tblInvoiceDetails;
    private DefaultTableModel detailTableModel;

    private JTable tblTopProducts;
    private DefaultTableModel topProductsTableModel;

    public StatisticsPanel(AppController appController) {
        this.appController = appController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Top Header + Filter
        JPanel topHeader = new JPanel(new BorderLayout(10, 10));
        topHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("Thống kê");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_MAIN);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.setOpaque(false);

        cbTimeFilter = UIStyle.createComboBox(new String[]{
                "Toàn bộ thời gian",
                "Hôm nay",
                "7 ngày gần nhất",
                "Tháng này"
        });
        cbTimeFilter.setPreferredSize(new Dimension(180, 36));
        cbTimeFilter.addActionListener(e -> applyFilter());

        JButton btnReload = UIStyle.createSecondaryButton("Làm mới");
        btnReload.addActionListener(e -> applyFilter());

        filterPanel.add(new JLabel("Thời gian"));
        filterPanel.add(cbTimeFilter);
        filterPanel.add(btnReload);

        topHeader.add(lblTitle, BorderLayout.WEST);
        topHeader.add(filterPanel, BorderLayout.EAST);
        JPanel filters = new JPanel(new BorderLayout(0, 8));
        filters.setOpaque(false);
        filters.add(Page.toolbar(lblTitle, filterPanel, 680), BorderLayout.NORTH);
        JPanel lookup = new JPanel(new BorderLayout(8, 0));
        lookup.setOpaque(false);
        seller.setPreferredSize(new Dimension(155, 34));
        seller.addActionListener(e -> applyFilter());
        query.setFont(UIStyle.FONT_REGULAR);
        query.setBorder(UIStyle.createTextField().getBorder());
        query.setToolTipText("Tìm theo mã hóa đơn, tên khách hàng hoặc số điện thoại");
        query.getDocument().addDocumentListener(new TextChange(this::applyFilter));
        JButton clear = UIStyle.createSecondaryButton("Bỏ lọc");
        clear.addActionListener(e -> showSeller(null));
        lookup.add(seller, BorderLayout.WEST);
        lookup.add(query);
        lookup.add(clear, BorderLayout.EAST);
        filters.add(lookup);
        add(filters, BorderLayout.NORTH);

        // Center Content
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        // Metric Summary Cards
        JPanel metricsPanel = Page.grid(590,3,1,8);
        metricsPanel.setOpaque(false);
        metricsPanel.setPreferredSize(new Dimension(0, 90));

        lblFilteredRevenue = new JLabel("0 đ");
        lblFilteredRevenue.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblFilteredRevenue.setForeground(UIStyle.PRIMARY);

        lblFilteredOrders = new JLabel("0");
        lblFilteredOrders.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblFilteredOrders.setForeground(UIStyle.SUCCESS);

        lblFilteredItemsSold = new JLabel("0 chiếc");
        lblFilteredItemsSold.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblFilteredItemsSold.setForeground(UIStyle.INFO);

        metricsPanel.add(createMetricCard("DOANH THU", lblFilteredRevenue));
        metricsPanel.add(createMetricCard("HÓA ĐƠN", lblFilteredOrders));
        metricsPanel.add(createMetricCard("MÁY ĐÃ BÁN", lblFilteredItemsSold));

        JPanel summary = new JPanel(new BorderLayout(0,10)) {
            public Dimension getPreferredSize() {
                return new Dimension(0,getParent().getParent().getWidth()<630 ? 382 : 237);
            }
        };
        summary.setOpaque(false);
        summary.add(metricsPanel);
        summary.add(chart, BorderLayout.SOUTH);
        centerPanel.add(summary, BorderLayout.NORTH);

        // Tables Split (Left: Invoices & Details, Right: Top Products)
        JPanel tablesGrid = Page.grid(840,2,1,12);
        tablesGrid.setOpaque(false);

        // Left Container: Invoices and their items
        JPanel leftContainer = new JPanel(new GridLayout(2, 1, 0, 10));
        leftContainer.setOpaque(false);

        // Invoice list
        JPanel invCard = UIStyle.createCardPanel();
        invCard.setLayout(new BorderLayout(8, 8));
        JLabel lblInvTitle = new JLabel("Hóa đơn trong kỳ");
        lblInvTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblInvTitle.setForeground(UIStyle.TEXT_MAIN);
        JButton export = UIStyle.createSecondaryButton("Xuất lại TXT");
        export.addActionListener(e -> {
            int row = tblInvoices.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Chọn hóa đơn cần xuất."); return; }
            try {
                String id = (String) invoiceTableModel.getValueAt(row, 0);
                String path = appController.getSalesService().exportInvoiceToTxt(id);
                JOptionPane.showMessageDialog(this, "Đã xuất " + path);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Không xuất được hóa đơn", JOptionPane.ERROR_MESSAGE);
            }
        });
        invCard.add(Page.toolbar(lblInvTitle, export, 0), BorderLayout.NORTH);

        String[] invCols = {"Mã HĐ", "Ngày lập", "Khách hàng", "Thu ngân", "Thanh toán"};
        invoiceTableModel = new DefaultTableModel(invCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblInvoices = new JTable(invoiceTableModel);
        UIStyle.styleTable(tblInvoices);
        tblInvoices.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedInvoiceDetails();
            }
        });
        invCard.add(new JScrollPane(tblInvoices), BorderLayout.CENTER);
        leftContainer.add(invCard);

        // Selected Invoice Details
        JPanel detailCard = UIStyle.createCardPanel();
        detailCard.setLayout(new BorderLayout(8, 8));
        JLabel lblDetTitle = new JLabel("Chi tiết hóa đơn");
        lblDetTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblDetTitle.setForeground(UIStyle.PRIMARY);
        detailCard.add(lblDetTitle, BorderLayout.NORTH);

        String[] detCols = {"Mã SP", "Tên điện thoại", "Đơn giá", "SL", "Thành tiền"};
        detailTableModel = new DefaultTableModel(detCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblInvoiceDetails = new JTable(detailTableModel);
        UIStyle.styleTable(tblInvoiceDetails);
        detailCard.add(new JScrollPane(tblInvoiceDetails), BorderLayout.CENTER);
        leftContainer.add(detailCard);

        // Right Container: Top Selling
        JPanel rightCard = UIStyle.createCardPanel();
        rightCard.setLayout(new BorderLayout(8, 8));
        JLabel lblTopTitle = new JLabel("Bán chạy trong kỳ · Trước giảm giá");
        lblTopTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblTopTitle.setForeground(UIStyle.TEXT_MAIN);
        rightCard.add(lblTopTitle, BorderLayout.NORTH);

        String[] topCols = {"Mã SP", "Tên điện thoại", "Đã bán", "Tiền hàng"};
        topProductsTableModel = new DefaultTableModel(topCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblTopProducts = new JTable(topProductsTableModel);
        UIStyle.styleTable(tblTopProducts);
        rightCard.add(new JScrollPane(tblTopProducts), BorderLayout.CENTER);

        tablesGrid.add(leftContainer);
        tablesGrid.add(rightCard);

        centerPanel.add(tablesGrid, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createMetricCard(String title, JLabel valueLabel) {
        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(5, 5));
        JLabel lbl = new JLabel(title);
        lbl.setFont(UIStyle.FONT_BOLD);
        lbl.setForeground(UIStyle.TEXT_MUTED);
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void loadData() {
        if (!appController.isAdmin()) return;
        String previous = seller.getSelectedIndex() > 0 ? (String) seller.getSelectedItem() : null;
        var names = new java.util.TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        appController.getUserService().getAllUsers().forEach(p -> names.add(p.username()));
        for (Invoice i : appController.getSalesService().getAllInvoices())
            if (i.getSellerUsername() != null) names.add(i.getSellerUsername());
        loading = true;
        seller.removeAllItems();
        seller.addItem("Tất cả thu ngân");
        names.forEach(seller::addItem);
        if (previous != null && names.contains(previous)) seller.setSelectedItem(previous);
        loading = false;
        applyFilter();
    }

    void showSeller(String username) {
        if (!appController.isAdmin()) return;
        loading = true;
        query.setText("");
        cbTimeFilter.setSelectedIndex(0);
        if (username == null) seller.setSelectedIndex(0);
        else seller.setSelectedItem(username);
        loading = false;
        applyFilter();
    }

    private void applyFilter() {
        if (loading || !appController.isAdmin()) return;
        int filterIndex = cbTimeFilter.getSelectedIndex();
        LocalDate fromDate = null;
        LocalDate toDate = LocalDate.now();

        if (filterIndex == 1) { // Hôm nay
            fromDate = LocalDate.now();
        } else if (filterIndex == 2) { // 7 ngày qua
            fromDate = LocalDate.now().minusDays(6);
        } else if (filterIndex == 3) { // Tháng này
            fromDate = LocalDate.now().withDayOfMonth(1);
        }

        List<Invoice> invoices = appController.getStatisticsService().getInvoicesBetween(fromDate, toDate);

        String name = seller.getSelectedIndex() > 0 ? (String) seller.getSelectedItem() : null;
        String keyword = query.getText().strip().toLowerCase(java.util.Locale.ROOT);
        invoices = invoices.stream().filter(i -> name == null || name.equalsIgnoreCase(i.getSellerUsername()))
                .filter(i -> keyword.isEmpty() || (i.getId() + " " + i.getCustomerName() + " " +
                        java.util.Objects.toString(i.getCustomerPhone(), "")).toLowerCase(java.util.Locale.ROOT)
                        .contains(keyword)).toList();
        chart.showInvoices(invoices);
        // Calculate metrics
        double totalRev = 0;
        int totalItems = 0;

        invoiceTableModel.setRowCount(0);
        for (Invoice inv : invoices) {
            totalRev += inv.getFinalAmount();
            for (InvoiceDetail d : inv.getDetails()) {
                totalItems += d.getQuantity();
            }

            invoiceTableModel.addRow(new Object[]{
                    inv.getId(),
                    FormatUtil.formatDateTime(inv.getInvoiceDate()),
                    inv.getCustomerName(),
                    inv.getSellerUsername(),
                    FormatUtil.formatCurrency(inv.getFinalAmount())
            });
        }

        lblFilteredRevenue.setText(FormatUtil.formatCurrency(totalRev));
        lblFilteredOrders.setText(FormatUtil.formatNumber(invoices.size()));
        lblFilteredItemsSold.setText(FormatUtil.formatNumber(totalItems) + " chiếc");

        detailTableModel.setRowCount(0);

        // Reload Top Selling
        topProductsTableModel.setRowCount(0);
        List<StatisticsService.TopProductItem> topItems = appController.getStatisticsService().getTopSellingProducts(invoices,10);
        for (StatisticsService.TopProductItem item : topItems) {
            topProductsTableModel.addRow(new Object[]{
                    item.getProductId(),
                    item.getProductName(),
                    item.getTotalSold(),
                    FormatUtil.formatCurrency(item.getTotalRevenue())
            });
        }
    }

    private void showSelectedInvoiceDetails() {
        detailTableModel.setRowCount(0);
        int selected = tblInvoices.getSelectedRow();
        if (selected >= 0) {
            String invId = (String) invoiceTableModel.getValueAt(selected, 0);
            try {
                Invoice inv = appController.getSalesService().getInvoiceById(invId);
                for (InvoiceDetail d : inv.getDetails()) {
                    detailTableModel.addRow(new Object[]{
                            d.getProductId(),
                            d.getProductName(),
                            FormatUtil.formatCurrency(d.getUnitPrice()),
                            d.getQuantity(),
                            FormatUtil.formatCurrency(d.getTotalAmount())
                    });
                }
            } catch (Exception ex) {
                detailTableModel.setRowCount(0);
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Không đọc được hóa đơn " + invId,
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
