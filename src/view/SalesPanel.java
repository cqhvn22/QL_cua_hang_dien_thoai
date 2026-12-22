package view;

import controller.AppController;
import exception.DuplicateIdException;
import exception.InsufficientStockException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Customer;
import model.Invoice;
import model.InvoiceDetail;
import model.Product;
import util.FormatUtil;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SalesPanel extends JPanel {
    private final AppController appController;

    // Left: Product Catalog Selection
    private JTextField txtSearchProduct;
    private JTable tblProducts;
    private DefaultTableModel productTableModel;
    private JSpinner spQuantity;

    // Right: Customer & Invoice Cart
    private JTextField txtInvoiceId;
    private JComboBox<Customer> cbCustomer;
    private JTextField txtCustomerPhone;
    private JTextField txtCustomerName;

    private JTable tblCart;
    private DefaultTableModel cartTableModel;
    private final List<InvoiceDetail> cartItems = new ArrayList<>();

    // Calculation fields
    private JLabel lblTotalAmount;
    private JTextField txtDiscount;
    private JLabel lblFinalAmount;
    private JTextField txtCustomerCash;
    private JLabel lblChange;
    private JLabel changeTitle;
    private JButton btnCheckout;
    private boolean loading;
    private String lastInvoice;
    private final Customer guest = new Customer("KH_LE","Khách lẻ","","","") {
        @Override public String toString() { return "Khách lẻ"; }
    };

    public SalesPanel(AppController appController) {
        this.appController = appController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 9));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Top Title
        JLabel lblTitle = new JLabel("Bán hàng");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_MAIN);
        JButton retry = UIStyle.createSecondaryButton("Xuất lại TXT");
        retry.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this,"Mã hóa đơn đã lưu",lastInvoice == null ? "" : lastInvoice);
            if (id == null) return;
            try {
                Invoice inv = appController.getSalesService().getInvoiceById(id);
                if (!appController.isAdmin() && !appController.getCurrentUser().getUsername().equals(inv.getSellerUsername()))
                    throw new ValidationException("Chỉ xuất lại được hóa đơn do bạn lập.");
                String path = appController.getSalesService().exportInvoiceToTxt(inv);
                JOptionPane.showMessageDialog(this,"Đã xuất " + path);
            } catch (Exception ex) { error(ex.getMessage()); }
        });
        add(Page.toolbar(lblTitle, retry, 0), BorderLayout.NORTH);

        // Center Split (Left: Products, Right: Cart & Payment)
        JPanel splitPanel = Page.grid(850,2,1,12);
        splitPanel.setOpaque(false);

        // --- LEFT PANEL: Product Catalog ---
        JPanel leftCard = UIStyle.createCardPanel();
        leftCard.setLayout(new BorderLayout(10, 10));

        JPanel leftTop = new JPanel(new BorderLayout(8, 8));
        leftTop.setOpaque(false);

        JLabel lblLeftTitle = new JLabel("Chọn sản phẩm");
        lblLeftTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblLeftTitle.setForeground(UIStyle.PRIMARY);
        leftTop.add(lblLeftTitle, BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new BorderLayout(6, 6));
        searchRow.setOpaque(false);
        txtSearchProduct = UIStyle.createTextField();
        txtSearchProduct.setToolTipText("Gõ tên hoặc mã máy để tìm...");
        txtSearchProduct.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { searchProducts(); }
            public void removeUpdate(DocumentEvent e) { searchProducts(); }
            public void changedUpdate(DocumentEvent e) { searchProducts(); }
        });
        searchRow.add(new JLabel("Tìm SP:"), BorderLayout.WEST);
        searchRow.add(txtSearchProduct, BorderLayout.CENTER);
        leftTop.add(searchRow, BorderLayout.CENTER);

        leftCard.add(leftTop, BorderLayout.NORTH);

        // Product Table
        String[] prodCols = {"Mã SP", "Tên điện thoại", "Hãng", "Giá bán", "Tồn kho"};
        productTableModel = new DefaultTableModel(prodCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblProducts = new JTable(productTableModel);
        UIStyle.styleTable(tblProducts);

        // Double click to add
        tblProducts.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addToCart();
                }
            }
        });

        leftCard.add(new JScrollPane(tblProducts), BorderLayout.CENTER);

        // Add to Cart Action Row
        JPanel leftBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        leftBottom.setOpaque(false);
        spQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        spQuantity.setFont(UIStyle.FONT_BOLD);
        spQuantity.setPreferredSize(new Dimension(65, 34));

        JButton btnAddToCart = UIStyle.createPrimaryButton("+ Thêm vào giỏ");
        btnAddToCart.addActionListener(e -> addToCart());

        leftBottom.add(new JLabel("Số lượng"));
        leftBottom.add(spQuantity);
        leftBottom.add(btnAddToCart);
        leftCard.add(leftBottom, BorderLayout.SOUTH);

        // --- RIGHT PANEL: Cart & Invoice Checkout ---
        JPanel rightCard = UIStyle.createCardPanel();
        rightCard.setLayout(new BorderLayout(10, 10));

        // Invoice Header Details
        JPanel rightTop = new JPanel(new GridLayout(2, 2, 8, 4));
        rightTop.setOpaque(false);

        txtInvoiceId = UIStyle.createTextField();
        txtInvoiceId.setText("HD" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));

        cbCustomer = new JComboBox<>();
        cbCustomer.setFont(UIStyle.FONT_REGULAR);
        cbCustomer.setBackground(Color.WHITE);
        cbCustomer.addActionListener(e -> onCustomerSelected());

        txtCustomerName = UIStyle.createTextField();
        txtCustomerPhone = UIStyle.createTextField();

        rightTop.add(createFieldPanel("Mã HĐ:", txtInvoiceId));
        rightTop.add(createFieldPanel("Chọn khách hàng:", cbCustomer));
        rightTop.add(createFieldPanel("Tên khách hàng: *", txtCustomerName));
        rightTop.add(createFieldPanel("Số điện thoại:", txtCustomerPhone));

        rightCard.add(rightTop, BorderLayout.NORTH);

        // Cart Table
        String[] cartCols = {"STT", "Tên điện thoại", "Đơn giá", "SL", "Thành tiền"};
        cartTableModel = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblCart = new JTable(cartTableModel);
        UIStyle.styleTable(tblCart);
        rightCard.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        // Bottom Calculation & Checkout
        JPanel rightBottom = new JPanel(new BorderLayout(8, 8));
        rightBottom.setOpaque(false);

        // Remove item from cart button
        JButton btnRemoveCart = UIStyle.createDangerButton("Bỏ khỏi giỏ");
        btnRemoveCart.addActionListener(e -> removeFromCart());
        JButton btnClearCart = UIStyle.createSecondaryButton("Xóa hết giỏ");
        btnClearCart.addActionListener(e -> clearCart());

        JPanel cartActions = new JPanel(new GridLayout(1,3,6,0));
        cartActions.setOpaque(false);
        JButton edit = UIStyle.createSecondaryButton("Sửa số lượng");
        edit.addActionListener(e -> editQuantity());
        cartActions.add(edit);
        cartActions.add(btnRemoveCart);
        cartActions.add(btnClearCart);
        rightBottom.add(cartActions, BorderLayout.NORTH);

        // Calculations Grid
        JPanel calcGrid = new JPanel(new GridLayout(5, 2, 8, 2));
        calcGrid.setOpaque(false);
        calcGrid.setBorder(new CompoundBorder(new LineBorder(UIStyle.BORDER_COLOR, 1), new EmptyBorder(4, 9, 4, 9)));

        lblTotalAmount = new JLabel("0 đ");
        lblTotalAmount.setFont(UIStyle.FONT_BOLD);
        lblTotalAmount.setHorizontalAlignment(SwingConstants.RIGHT);

        txtDiscount = UIStyle.createTextField();
        txtDiscount.setText("0");
        UIStyle.moneyField(txtDiscount);
        txtDiscount.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { recalculateAmounts(); }
            public void removeUpdate(DocumentEvent e) { recalculateAmounts(); }
            public void changedUpdate(DocumentEvent e) { recalculateAmounts(); }
        });

        lblFinalAmount = new JLabel("0 đ");
        lblFinalAmount.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFinalAmount.setForeground(UIStyle.PRIMARY);
        lblFinalAmount.setHorizontalAlignment(SwingConstants.RIGHT);

        txtCustomerCash = UIStyle.createTextField();
        UIStyle.moneyField(txtCustomerCash);
        txtCustomerCash.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { recalculateAmounts(); }
            public void removeUpdate(DocumentEvent e) { recalculateAmounts(); }
            public void changedUpdate(DocumentEvent e) { recalculateAmounts(); }
        });

        lblChange = new JLabel("0 đ");
        lblChange.setFont(UIStyle.FONT_BOLD);
        lblChange.setForeground(UIStyle.SUCCESS);
        lblChange.setHorizontalAlignment(SwingConstants.RIGHT);

        calcGrid.add(new JLabel("Tổng tiền hàng:"));
        calcGrid.add(lblTotalAmount);
        calcGrid.add(new JLabel("Giảm giá (đ)"));
        calcGrid.add(txtDiscount);
        calcGrid.add(new JLabel("KHÁCH PHẢI TRẢ:"));
        calcGrid.add(lblFinalAmount);
        calcGrid.add(new JLabel("Tiền khách đưa (đ):"));
        calcGrid.add(txtCustomerCash);
        changeTitle = new JLabel("Tiền thừa");
        calcGrid.add(changeTitle);
        calcGrid.add(lblChange);

        rightBottom.add(calcGrid, BorderLayout.CENTER);

        // Checkout button
        btnCheckout = UIStyle.createSuccessButton("Thanh toán và xuất hóa đơn");
        btnCheckout.setEnabled(false);
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCheckout.setPreferredSize(new Dimension(Integer.MAX_VALUE, 46));
        btnCheckout.addActionListener(e -> performCheckout());
        rightBottom.add(btnCheckout, BorderLayout.SOUTH);

        rightCard.add(rightBottom, BorderLayout.SOUTH);

        // When panels stack, jump directly to the cart and back without scrolling the entire catalog.
        JButton goToCart = UIStyle.createSecondaryButton("Xem giỏ ↓");
        goToCart.addActionListener(e -> rightCard.scrollRectToVisible(new Rectangle(0,0,1,85)));
        JButton back = UIStyle.createSecondaryButton("↑ Chọn thêm");
        back.addActionListener(e -> leftCard.scrollRectToVisible(new Rectangle(0,0,1,95)));
        JPanel jump = new JPanel(new GridLayout(1,2,8,0));
        jump.setOpaque(false);
        jump.add(back);
        jump.add(goToCart);
        JPanel bottom = new JPanel(new BorderLayout(0,6)) {
            public Dimension getPreferredSize() {
                return new Dimension(0, splitPanel.getWidth()<850 ? 84 : 44);
            }
            public void doLayout() {
                jump.setVisible(splitPanel.getWidth()<850);
                super.doLayout();
            }
        };
        bottom.setOpaque(false);
        bottom.add(leftBottom);
        bottom.add(jump,BorderLayout.SOUTH);
        leftCard.add(bottom,BorderLayout.SOUTH);
        // Add to main split
        splitPanel.add(leftCard);
        splitPanel.add(rightCard);
        add(splitPanel, BorderLayout.CENTER);
    }

    private JPanel createFieldPanel(String title, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(3, 3));
        p.setOpaque(false);
        JLabel lbl = new JLabel(title);
        lbl.setFont(UIStyle.FONT_BOLD);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public void loadData() {
        searchProducts();
        Customer selected = (Customer) cbCustomer.getSelectedItem();
        Customer next = guest;
        loading = true;
        cbCustomer.removeAllItems();
        cbCustomer.addItem(guest);
        for (Customer c : appController.getCustomerService().getAllCustomers()) {
            cbCustomer.addItem(c);
            if (selected != null && selected != guest && selected.getId().equalsIgnoreCase(c.getId())) next = c;
        }
        cbCustomer.setSelectedItem(next);
        loading = false;
        if (selected != guest) onCustomerSelected();
    }

    private void searchProducts() {
        String kw = txtSearchProduct.getText().trim();
        productTableModel.setRowCount(0);
        List<Product> products = appController.getProductService().searchProducts(kw);
        for (Product p : products) {
            productTableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getBrand(),
                    FormatUtil.formatCurrency(p.getPrice()),
                    p.getStockQuantity()
            });
        }
    }

    private void onCustomerSelected() {
        Customer c = (Customer) cbCustomer.getSelectedItem();
        if (!loading && c != null) {
            txtCustomerName.setEditable(c == guest);
            txtCustomerPhone.setEditable(c == guest);
            txtCustomerName.setText(c.getName());
            txtCustomerPhone.setText(c.getPhone() != null ? c.getPhone() : "");
        }
    }

    private void addToCart() {
        int selectedRow = tblProducts.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm trong danh sách kho bên trái!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String productId = (String) productTableModel.getValueAt(selectedRow, 0);
        try {
            Product p = appController.getProductService().getProductById(productId);
            spQuantity.commitEdit();
            int qtyToBuy = (Integer) spQuantity.getValue();

            // Check if already in cart
            int inCartQty = 0;
            for (InvoiceDetail d : cartItems) {
                if (d.getProductId().equalsIgnoreCase(productId)) {
                    inCartQty = d.getQuantity();
                    break;
                }
            }

            if ((long) inCartQty + qtyToBuy > p.getStockQuantity()) {
                throw new InsufficientStockException(
                        "Sản phẩm '" + p.getName() + "' chỉ còn tồn kho " + p.getStockQuantity()
                        + " chiếc (đã có trong giỏ: " + inCartQty + "). Không đủ hàng!"
                );
            }

            // Add or update cart item
            boolean found = false;
            for (InvoiceDetail d : cartItems) {
                if (d.getProductId().equalsIgnoreCase(productId)) {
                    d.setQuantity(d.getQuantity() + qtyToBuy);
                    found = true;
                    break;
                }
            }

            if (!found) {
                cartItems.add(new InvoiceDetail(p.getId(), p.getName(), qtyToBuy, p.getPrice()));
            }

            refreshCartTable();
        } catch (InsufficientStockException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hết hàng / Tồn kho không đủ", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeFromCart() {
        int selected = tblCart.getSelectedRow();
        if (selected >= 0 && selected < cartItems.size()) {
            cartItems.remove(selected);
            refreshCartTable();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm trong giỏ cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearCart() {
        cartItems.clear();
        txtDiscount.setText("0");
        txtCustomerCash.setText("");
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartTableModel.setRowCount(0);
        int stt = 1;
        for (InvoiceDetail d : cartItems) {
            cartTableModel.addRow(new Object[]{
                    stt++,
                    d.getProductName(),
                    FormatUtil.formatCurrency(d.getUnitPrice()),
                    d.getQuantity(),
                    FormatUtil.formatCurrency(d.getTotalAmount())
            });
        }
        recalculateAmounts();
    }

    boolean hasDraft() { return !cartItems.isEmpty(); }

    private void editQuantity() {
        int row = tblCart.getSelectedRow();
        if (row < 0) { error("Chọn một dòng trong giỏ trước khi sửa."); return; }
        InvoiceDetail item = cartItems.get(row);
        String text = JOptionPane.showInputDialog(this,"Số lượng mới",item.getQuantity());
        if (text == null) return;
        try {
            int qty = ValidationUtil.validateStrictPositiveInt(text,"Số lượng");
            int stock = appController.getProductService().getProductById(item.getProductId()).getStockQuantity();
            if (qty > stock) throw new ValidationException("Chỉ còn " + stock + " chiếc.");
            item.setQuantity(qty);
            refreshCartTable();
            tblCart.setRowSelectionInterval(row,row);
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this,message,"Kiểm tra giao dịch",JOptionPane.WARNING_MESSAGE);
    }

    private double discount() throws ValidationException {
        return txtDiscount.getText().isBlank() ? 0 :
                ValidationUtil.validatePositiveNumber(txtDiscount.getText(), "Giảm giá");
    }

    private void recalculateAmounts() {
        double total = cartItems.stream().mapToDouble(InvoiceDetail::getTotalAmount).sum();
        lblTotalAmount.setText(FormatUtil.formatCurrency(total));
        btnCheckout.setEnabled(false);
        lblFinalAmount.setText("—");
        lblChange.setForeground(UIStyle.DANGER);
        try {
            double due = total - discount();
            if (due < 0) throw new ValidationException("Giảm quá tổng tiền");
            lblFinalAmount.setText(FormatUtil.formatCurrency(due));
            boolean blank = txtCustomerCash.getText().isBlank();
            double paid = blank ? 0 : ValidationUtil.validatePositiveNumber(txtCustomerCash.getText(), "Tiền khách đưa");
            boolean enough = paid >= due;
            changeTitle.setText(enough ? "Tiền thừa" : "Còn thiếu");
            lblChange.setForeground(enough ? UIStyle.SUCCESS : UIStyle.DANGER);
            lblChange.setText(FormatUtil.formatCurrency(Math.abs(paid-due)));
            btnCheckout.setEnabled(!cartItems.isEmpty() && enough);
        } catch (ValidationException ex) {
            changeTitle.setText("Kiểm tra số tiền");
            lblChange.setText("Không hợp lệ");
        }
    }

    private void performCheckout() {
        if (cartItems.isEmpty()) { error("Giỏ hàng đang trống."); return; }
        Customer c = (Customer)cbCustomer.getSelectedItem();
        if (c == null) { error("Vui lòng chọn khách hàng."); return; }
        String name = txtCustomerName.getText().trim();
        String phone = txtCustomerPhone.getText().trim();
        String id = txtInvoiceId.getText().trim();
        try {
            double cash = txtCustomerCash.getText().isBlank() ? 0 :
                    ValidationUtil.validatePositiveNumber(txtCustomerCash.getText(),"Tiền khách đưa");
            boolean manual = c == guest || !name.equals(c.getName()) || !phone.equals(c.getPhone());
            Invoice invoice = new Invoice(id,manual ? "KH_LE" : c.getId(),name,phone,
                    appController.getCurrentUser().getUsername());
            for (InvoiceDetail d : cartItems) invoice.addDetail(d);
            invoice.setDiscount(discount());
            appController.getSalesService().createInvoice(invoice, cash);
            String path = "data/invoices/" + id + ".txt";
            finish(id);
            int open = JOptionPane.showOptionDialog(this,
                    "Đã thanh toán " + FormatUtil.formatCurrency(invoice.getFinalAmount())
                    + "\nTiền thừa " + FormatUtil.formatCurrency(cash-invoice.getFinalAmount())
                    + "\nĐã lưu " + path, "Thanh toán hoàn tất", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE, null, new String[]{"Mở hóa đơn","Đóng"}, "Đóng");
            if (open == 0) {
                try { Desktop.getDesktop().open(new File(path)); }
                catch (Exception ex) { error("Hóa đơn đã lưu. Mở thủ công tại " + path); }
            }
        } catch (service.SalesService.ExportFailed ex) {
            finish(id);
            error(ex.getMessage());
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void finish(String id) {
        lastInvoice = id;
        cbCustomer.setSelectedItem(guest);
        onCustomerSelected();
        txtSearchProduct.setText("");
        resetSalesForm();
        loadData();
    }

    private void resetSalesForm() {
        txtInvoiceId.setText("HD" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmssSSS")));
        txtDiscount.setText("0");
        txtCustomerCash.setText("");
        spQuantity.setValue(1);
        cartItems.clear();
        refreshCartTable();
    }
}
