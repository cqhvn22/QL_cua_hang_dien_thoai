package view;

import controller.AppController;
import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.ImportDetail;
import model.ImportReceipt;
import model.Product;
import util.FormatUtil;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ImportPanel extends JPanel {
    private final AppController appController;

    private JTabbedPane tabbedPane;

    // --- Tab 1: Create Import Receipt ---
    private JTextField txtReceiptId;
    private JTextField txtSupplier;
    private JComboBox<Product> cbProducts;
    private JTextField txtQuantity;
    private JTextField txtImportPrice;
    private JLabel lblTotalImportAmount;

    private DefaultTableModel importItemTableModel;
    private JTable tblImportItems;
    private final List<ImportDetail> currentDetails = new ArrayList<>();

    // --- Tab 2: Import History ---
    private DefaultTableModel historyTableModel;
    private JTable tblHistory;
    private DefaultTableModel historyDetailTableModel;
    private JTable tblHistoryDetail;

    public ImportPanel(AppController appController) {
        this.appController = appController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Nhập hàng");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_MAIN);
        add(lblTitle, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIStyle.FONT_BOLD);
        tabbedPane.setBackground(Color.WHITE);

        // Tab 1: Lập phiếu nhập mới
        JPanel tabCreate = createTabNewImport();
        tabbedPane.addTab("Lập phiếu nhập hàng", tabCreate);

        // Tab 2: Lịch sử nhập hàng
        JPanel tabHistory = createTabImportHistory();
        tabbedPane.addTab("Lịch sử nhập hàng", tabHistory);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTabNewImport() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UIStyle.BG_MAIN);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Top info card
        JPanel topCard = UIStyle.createCardPanel();
        topCard.setLayout(new GridLayout(1, 2, 12, 0));

        txtReceiptId = UIStyle.createTextField();
        txtReceiptId.setText("PN" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));
        txtSupplier = UIStyle.createTextField();
        txtSupplier.setText("");

        topCard.add(createFieldPanel("Mã phiếu nhập: *", txtReceiptId));
        topCard.add(createFieldPanel("Nhà cung cấp: *", txtSupplier));

        panel.add(topCard, BorderLayout.NORTH);

        // Center item selection + Table
        JPanel centerCard = UIStyle.createCardPanel();
        centerCard.setLayout(new BorderLayout(10, 10));

        // Add item row
        JPanel itemInputPanel = new JPanel(new BorderLayout(8,6));
        itemInputPanel.setOpaque(false);

        cbProducts = new JComboBox<>();
        cbProducts.setFont(UIStyle.FONT_REGULAR);
        cbProducts.setPreferredSize(new Dimension(280, 34));
        cbProducts.addActionListener(e -> onProductSelected());

        txtQuantity = UIStyle.createTextField();
        txtQuantity.setPreferredSize(new Dimension(80, 34));
        txtQuantity.setText("1");

        txtImportPrice = UIStyle.createTextField();
        UIStyle.moneyField(txtImportPrice);
        txtImportPrice.setPreferredSize(new Dimension(130, 34));

        JButton btnAddItem = UIStyle.createPrimaryButton("+ Thêm vào phiếu");
        btnAddItem.addActionListener(e -> addItemToReceipt());

        JButton btnRemoveItem = UIStyle.createDangerButton("Xóa dòng");
        btnRemoveItem.addActionListener(e -> removeItemFromReceipt());

        JPanel fields = new JPanel(new BorderLayout(10,0));
        fields.setOpaque(false);
        fields.add(createFieldPanel("Sản phẩm", cbProducts), BorderLayout.CENTER);
        JPanel values = new JPanel(new GridLayout(1,2,8,0));
        values.setOpaque(false);
        values.setPreferredSize(new Dimension(220,56));
        values.add(createFieldPanel("Số lượng", txtQuantity));
        values.add(createFieldPanel("Giá nhập (đ)", txtImportPrice));
        fields.add(values,BorderLayout.EAST);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0));
        controls.setOpaque(false);
        controls.add(btnRemoveItem);
        controls.add(btnAddItem);
        itemInputPanel.add(fields);
        itemInputPanel.add(controls, BorderLayout.SOUTH);

        centerCard.add(itemInputPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"STT", "Mã SP", "Tên điện thoại", "Số lượng", "Giá nhập", "Thành tiền"};
        importItemTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblImportItems = new JTable(importItemTableModel);
        UIStyle.styleTable(tblImportItems);
        centerCard.add(new JScrollPane(tblImportItems), BorderLayout.CENTER);

        // Bottom Summary & Actions
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        lblTotalImportAmount = new JLabel("Tổng tiền nhập: 0 đ");
        lblTotalImportAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalImportAmount.setForeground(UIStyle.PRIMARY);

        JPanel btnActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnActions.setOpaque(false);

        JButton btnSaveReceipt = UIStyle.createSuccessButton("Lưu phiếu nhập hàng");
        btnSaveReceipt.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSaveReceipt.setPreferredSize(new Dimension(220, 42));
        btnSaveReceipt.addActionListener(e -> saveImportReceipt());

        JButton btnClearAll = UIStyle.createSecondaryButton("Hủy bỏ");
        btnClearAll.addActionListener(e -> resetCreateForm());

        btnActions.add(btnClearAll);
        btnActions.add(btnSaveReceipt);

        bottomPanel = Page.toolbar(lblTotalImportAmount, btnActions, 725);

        centerCard.add(bottomPanel, BorderLayout.SOUTH);
        panel.add(centerCard, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTabImportHistory() {
        JPanel panel = Page.grid(735,2,1,12);
        panel.setBackground(UIStyle.BG_MAIN);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Left Table: Receipts list
        JPanel leftCard = UIStyle.createCardPanel();
        leftCard.setLayout(new BorderLayout(10, 10));
        JLabel lblLeft = new JLabel("Danh sách các phiếu đã nhập");
        lblLeft.setFont(UIStyle.FONT_SUBTITLE);
        lblLeft.setForeground(UIStyle.TEXT_MAIN);
        leftCard.add(lblLeft, BorderLayout.NORTH);

        String[] cols = {"Mã PN", "Ngày nhập", "Nhà cung cấp", "Người lập", "Tổng tiền"};
        historyTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblHistory = new JTable(historyTableModel);
        UIStyle.styleTable(tblHistory);
        tblHistory.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                viewHistoryDetail();
            }
        });
        leftCard.add(new JScrollPane(tblHistory), BorderLayout.CENTER);

        // Right Table: Items in selected receipt
        JPanel rightCard = UIStyle.createCardPanel();
        rightCard.setLayout(new BorderLayout(10, 10));
        JLabel lblRight = new JLabel("Chi tiết sản phẩm trong phiếu nhập");
        lblRight.setFont(UIStyle.FONT_SUBTITLE);
        lblRight.setForeground(UIStyle.PRIMARY);
        rightCard.add(lblRight, BorderLayout.NORTH);

        String[] detailCols = {"Mã SP", "Tên điện thoại", "Số lượng", "Giá nhập", "Thành tiền"};
        historyDetailTableModel = new DefaultTableModel(detailCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblHistoryDetail = new JTable(historyDetailTableModel);
        UIStyle.styleTable(tblHistoryDetail);
        rightCard.add(new JScrollPane(tblHistoryDetail), BorderLayout.CENTER);

        panel.add(leftCard);
        panel.add(rightCard);
        return panel;
    }

    private JPanel createFieldPanel(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setOpaque(false);
        JLabel lbl = new JLabel(title);
        lbl.setFont(UIStyle.FONT_BOLD);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    boolean hasDraft() { return !currentDetails.isEmpty(); }

    private void onProductSelected() {
        Product p = (Product) cbProducts.getSelectedItem();
        if (p != null) {
            txtImportPrice.setText(String.valueOf((long) p.getCostPrice()));
        }
    }

    public void loadData() {
        Product previous = (Product) cbProducts.getSelectedItem();
        String draftPrice = txtImportPrice.getText();
        List<Product> products = appController.getProductService().getAllProducts();
        cbProducts.setModel(new DefaultComboBoxModel<>(products.toArray(Product[]::new)));
        if (previous != null) {
            Product current = products.stream().filter(p -> p.getId().equalsIgnoreCase(previous.getId()))
                    .findFirst().orElse(null);
            cbProducts.setSelectedItem(current);
            if (current != null && current.getCostPrice() == previous.getCostPrice())
                txtImportPrice.setText(draftPrice);
            else if (current != null) onProductSelected();
            else txtImportPrice.setText("");
        } else if (!products.isEmpty()) {
            onProductSelected();
        } else {
            txtImportPrice.setText("");
        }

        // Load history receipts
        historyTableModel.setRowCount(0);
        List<ImportReceipt> receipts = appController.getImportService().getAllReceipts();
        for (ImportReceipt ir : receipts) {
            historyTableModel.addRow(new Object[]{
                    ir.getId(),
                    FormatUtil.formatDateTime(ir.getImportDate()),
                    ir.getSupplier(),
                    ir.getCreatedBy(),
                    FormatUtil.formatCurrency(ir.getTotalAmount())
            });
        }
        historyDetailTableModel.setRowCount(0);
    }

    private void addItemToReceipt() {
        Product p = (Product) cbProducts.getSelectedItem();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int qty = ValidationUtil.validateStrictPositiveInt(txtQuantity.getText(), "Số lượng");
            double price = ValidationUtil.validatePositiveNumber(txtImportPrice.getText(), "Giá nhập");

            // Only merge consecutive lots so the last purchase price stays in order.
            if (!currentDetails.isEmpty()) {
                ImportDetail d = currentDetails.get(currentDetails.size() - 1);
                if (d.getProductId().equalsIgnoreCase(p.getId()) && d.getImportPrice() == price) {
                    if ((long)d.getQuantity()+qty > Integer.MAX_VALUE) throw new ValidationException("Số lượng quá lớn.");
                    d.setQuantity(d.getQuantity() + qty);
                    refreshCurrentItemsTable();
                    return;
                }
            }

            ImportDetail detail = new ImportDetail(p.getId(), p.getName(), qty, price);
            currentDetails.add(detail);
            refreshCurrentItemsTable();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeItemFromReceipt() {
        int selected = tblImportItems.getSelectedRow();
        if (selected >= 0 && selected < currentDetails.size()) {
            currentDetails.remove(selected);
            refreshCurrentItemsTable();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa khỏi phiếu!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshCurrentItemsTable() {
        importItemTableModel.setRowCount(0);
        double total = 0;
        int stt = 1;
        for (ImportDetail d : currentDetails) {
            importItemTableModel.addRow(new Object[]{
                    stt++,
                    d.getProductId(),
                    d.getProductName(),
                    d.getQuantity(),
                    FormatUtil.formatCurrency(d.getImportPrice()),
                    FormatUtil.formatCurrency(d.getTotalAmount())
            });
            total += d.getTotalAmount();
        }
        lblTotalImportAmount.setText("Tổng tiền nhập: " + FormatUtil.formatCurrency(total));
    }

    private void saveImportReceipt() {
        String receiptId = txtReceiptId.getText().trim();
        String supplier = txtSupplier.getText().trim();

        if (currentDetails.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phiếu nhập chưa có sản phẩm nào!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ImportReceipt receipt = new ImportReceipt(receiptId, supplier, null);
            for (ImportDetail d : currentDetails) {
                receipt.addDetail(d);
            }

            appController.getImportService().createImportReceipt(receipt);

            JOptionPane.showMessageDialog(this,
                    "Lập phiếu nhập [" + receiptId + "] thành công!\nĐã tự động cập nhật tồn kho và giá vốn sản phẩm.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);

            resetCreateForm();
            loadData();
            onProductSelected();
            tabbedPane.setSelectedIndex(1);
            int row = historyTableModel.getRowCount() - 1;
            tblHistory.setRowSelectionInterval(row, row);
            tblHistory.scrollRectToVisible(tblHistory.getCellRect(row, 0, true));
        } catch (ValidationException | DuplicateIdException | NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi lập phiếu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewHistoryDetail() {
        historyDetailTableModel.setRowCount(0);
        int selected = tblHistory.getSelectedRow();
        if (selected >= 0) {
            String receiptId = (String) historyTableModel.getValueAt(selected, 0);
            try {
                ImportReceipt ir = appController.getImportService().getReceiptById(receiptId);
                for (ImportDetail d : ir.getDetails()) {
                    historyDetailTableModel.addRow(new Object[]{
                            d.getProductId(),
                            d.getProductName(),
                            d.getQuantity(),
                            FormatUtil.formatCurrency(d.getImportPrice()),
                            FormatUtil.formatCurrency(d.getTotalAmount())
                    });
                }
            } catch (NotFoundException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetCreateForm() {
        txtReceiptId.setText("PN" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));
        txtSupplier.setText("");
        txtQuantity.setText("1");
        currentDetails.clear();
        refreshCurrentItemsTable();
    }
}
