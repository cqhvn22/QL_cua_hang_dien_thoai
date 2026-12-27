package view;

import controller.AppController;
import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Product;
import util.FormatUtil;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

public class ProductPanel extends JPanel {
    private final AppController appController;

    private JTable tblProduct;
    private DefaultTableModel tableModel;

    private JTextField txtSearch;
    private JTextField txtId;
    private JTextField txtName;
    private JComboBox<String> cbBrand;
    private JTextField txtPrice;
    private JTextField txtCostPrice;
    private JTextField txtStock;
    private Product selectedProduct;
    private JTextField txtDescription;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    private static final String[] DEFAULT_BRANDS = {"Apple", "Samsung", "Xiaomi", "OPPO", "Vivo", "Realme", "ASUS", "Sony"};

    public ProductPanel(AppController appController) {
        this.appController = appController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 10));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel topToolbar = new JPanel(new BorderLayout(10, 10));
        topToolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("Sản phẩm");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_MAIN);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtSearch = UIStyle.createTextField();
        txtSearch.setPreferredSize(new Dimension(172, 36));
        txtSearch.setToolTipText("Tìm kiếm theo mã, tên hoặc hãng...");

        JButton btnSearch = UIStyle.createSecondaryButton("Tìm kiếm");
        btnSearch.addActionListener(e -> searchProducts());
        txtSearch.addActionListener(e -> searchProducts());

        JButton btnReload = UIStyle.createSecondaryButton("Tất cả");
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            loadData();
        });


        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnReload);

        topToolbar.add(lblTitle, BorderLayout.WEST);
        topToolbar.add(searchPanel, BorderLayout.EAST);
        add(Page.toolbar(lblTitle, searchPanel, 850), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(null) {
            public void doLayout() {
                int w = getWidth(), h = getHeight();
                boolean stack = w < 810;
                int form = stack ? 560 : Math.min(336,w / 3);
                getComponent(0).setBounds(0,0,stack ? w : form, stack ? form : h);
                getComponent(1).setBounds(stack ? 0 : form+12,stack ? form+12 : 0,
                        stack ? w : w-form-12, stack ? h-form-12 : h);
            }
        };
        mainContent.setOpaque(false);

        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setPreferredSize(new Dimension(310, 0));

        JLabel lblFormTitle = new JLabel("Thông tin sản phẩm");
        lblFormTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblFormTitle.setForeground(UIStyle.PRIMARY);
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtId = UIStyle.createTextField();
        txtName = UIStyle.createTextField();
        cbBrand = UIStyle.createComboBox(DEFAULT_BRANDS);
        cbBrand.setEditable(true);
        cbBrand.setMaximumRowCount(12);
        txtPrice = UIStyle.createTextField();
        txtCostPrice = UIStyle.createTextField();
        txtStock = UIStyle.createTextField();
        txtDescription = UIStyle.createTextField();
        UIStyle.moneyField(txtPrice);
        UIStyle.moneyField(txtCostPrice);

        formCard.add(lblFormTitle);
        formCard.add(Box.createVerticalStrut(12));
        addFormField(formCard, "Mã sản phẩm: *", txtId);
        addFormField(formCard, "Tên điện thoại: *", txtName);
        addFormField(formCard, "Hãng sản xuất: *", cbBrand);
        addFormField(formCard, "Giá bán (VNĐ): *", txtPrice);
        addFormField(formCard, "Giá nhập (VNĐ): *", txtCostPrice);
        addFormField(formCard, "Số lượng tồn: *", txtStock);
        addFormField(formCard, "Mô tả cấu hình:", txtDescription);
        formCard.add(Box.createVerticalStrut(10));

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnGrid.setAlignmentX(LEFT_ALIGNMENT);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        btnAdd = UIStyle.createPrimaryButton("+ Thêm mới");
        btnUpdate = UIStyle.createSecondaryButton("Cập nhật");
        btnDelete = UIStyle.createDangerButton("Xóa");
        btnClear = UIStyle.createSecondaryButton("Làm mới");

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());

        btnGrid.add(btnAdd);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnClear);

        formCard.add(btnGrid);


        mainContent.add(formCard, BorderLayout.WEST);

        JPanel tableCard = UIStyle.createCardPanel();
        tableCard.setLayout(new BorderLayout(10, 10));

        String[] columns = {"Mã SP", "Tên điện thoại", "Hãng", "Giá bán", "Giá nhập", "Tồn kho"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblProduct = new JTable(tableModel);
        UIStyle.styleTable(tblProduct);
        tblProduct.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectProductFromTable();
            }
        });

        tableCard.add(new JScrollPane(tblProduct), BorderLayout.CENTER);
        mainContent.add(tableCard, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    private void addFormField(JPanel parent, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UIStyle.FONT_BOLD);
        label.setForeground(UIStyle.TEXT_MAIN);
        label.setLabelFor(field);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(label);
        parent.add(Box.createVerticalStrut(3));
        parent.add(field);
        parent.add(Box.createVerticalStrut(5));
    }

    private void refreshBrands(List<Product> products) {
        // Dùng tên viết thường để lọc trùng, giữ cách viết gốc khi hiển thị.
        var brands = new LinkedHashMap<String, String>();
        for (String brand : DEFAULT_BRANDS) brands.put(brand.toLowerCase(Locale.ROOT), brand);
        for (Product product : products) {
            String brand = product.getBrand();
            if (brand == null || brand.isBlank()) continue;
            brand = brand.strip();
            if (!brand.equalsIgnoreCase("Khác")) brands.putIfAbsent(brand.toLowerCase(Locale.ROOT), brand);
        }
        brands.put("khác", "Khác");
        cbBrand.setModel(new DefaultComboBoxModel<>(brands.values().toArray(String[]::new)));
    }

    public void loadData() {
        updateRolePermissions();
        clearForm();
        txtSearch.setText("");
        tableModel.setRowCount(0);
        List<Product> products = appController.getProductService().getAllProducts();
        refreshBrands(products);
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getBrand(),
                    FormatUtil.formatCurrency(p.getPrice()),
                    FormatUtil.formatCurrency(p.getCostPrice()),
                    p.getStockQuantity()
            });
        }
    }

    public void updateRolePermissions() {
        boolean isAdmin = appController.isAdmin();
        btnDelete.setEnabled(isAdmin);
        btnDelete.setToolTipText(isAdmin ? "Xóa sản phẩm" : "Chỉ Quản lý mới có quyền xóa sản phẩm");
    }

    private void searchProducts() {
        String keyword = txtSearch.getText().trim();
        tableModel.setRowCount(0);
        List<Product> products = appController.getProductService().searchProducts(keyword);
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getBrand(),
                    FormatUtil.formatCurrency(p.getPrice()),
                    FormatUtil.formatCurrency(p.getCostPrice()),
                    p.getStockQuantity()
            });
        }
    }

    private void selectProductFromTable() {
        int selectedRow = tblProduct.getSelectedRow();
        if (selectedRow < 0) {
            if (!txtId.isEnabled()) clearForm();
            return;
        }
        String id = (String) tableModel.getValueAt(selectedRow, 0);
        try {
            Product p = appController.getProductService().getProductById(id);
            selectedProduct = p;
            txtStock.setEditable(false);
            txtId.setText(p.getId());
            txtId.setEnabled(false);
            txtName.setText(p.getName());
            cbBrand.setSelectedItem(p.getBrand());
            txtPrice.setText(String.valueOf((long) p.getPrice()));
            txtCostPrice.setText(String.valueOf((long) p.getCostPrice()));
            txtStock.setText(String.valueOf(p.getStockQuantity()));
            txtDescription.setText(p.getDescription() != null ? p.getDescription() : "");
        } catch (NotFoundException ex) {
            clearForm();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addProduct() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String brand = java.util.Objects.toString(cbBrand.getEditor().getItem(), "").trim();
            double price = ValidationUtil.validatePositiveNumber(txtPrice.getText(), "Giá bán");
            double costPrice = ValidationUtil.validatePositiveNumber(txtCostPrice.getText(), "Giá nhập");
            int stock = ValidationUtil.validatePositiveInt(txtStock.getText(), "Số lượng tồn");
            String desc = txtDescription.getText().trim();

            Product product = new Product(id, name, brand, price, costPrice, stock, desc);
            appController.getProductService().addProduct(product);

            JOptionPane.showMessageDialog(this, "Thêm sản phẩm mới thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (ValidationException | DuplicateIdException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isSelectedProduct(String id) {
        return tblProduct.getSelectedRow() >= 0 && selectedProduct != null && selectedProduct.getId().equals(id);
    }

    private void updateProduct() {
        try {
            String id = txtId.getText().trim();
            if (!isSelectedProduct(id)) {
                throw new ValidationException("Vui lòng chọn một sản phẩm từ bảng để cập nhật!");
            }
            String name = txtName.getText().trim();
            String brand = java.util.Objects.toString(cbBrand.getEditor().getItem(), "").trim();
            double price = ValidationUtil.validatePositiveNumber(txtPrice.getText(), "Giá bán");
            double costPrice = ValidationUtil.validatePositiveNumber(txtCostPrice.getText(), "Giá nhập");
            String desc = txtDescription.getText().trim();

            Product product = new Product(id, name, brand, price, costPrice, selectedProduct.getStockQuantity(), desc);
            appController.getProductService().updateProduct(product, selectedProduct);

            JOptionPane.showMessageDialog(this, "Cập nhật thông tin sản phẩm thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (ValidationException | NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cập nhật", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        if (!appController.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Chỉ tài khoản Quản lý mới có quyền xóa sản phẩm!", "Không có quyền", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = txtId.getText().trim();
        if (!isSelectedProduct(id)) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa sản phẩm [" + id + " - " + txtName.getText() + "] không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                appController.getProductService().deleteProduct(id);
                JOptionPane.showMessageDialog(this, "Đã xóa sản phẩm thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtId.setEnabled(true);
        txtName.setText("");
        cbBrand.setSelectedIndex(0);
        txtPrice.setText("");
        txtCostPrice.setText("");
        selectedProduct = null;
        txtStock.setEditable(true);
        txtStock.setText("");
        txtDescription.setText("");
        tblProduct.clearSelection();
    }
}
