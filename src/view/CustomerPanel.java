package view;

import controller.AppController;
import exception.DuplicateIdException;
import exception.NotFoundException;
import exception.ValidationException;
import model.Customer;
import util.UIStyle;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {
    private final AppController appController;

    private JTable tblCustomer;
    private DefaultTableModel tableModel;

    private JTextField txtSearch;
    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JTextField txtAddress;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    public CustomerPanel(AppController appController) {
        this.appController = appController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 10));
        setBackground(UIStyle.BG_MAIN);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Top Toolbar
        JPanel topToolbar = new JPanel(new BorderLayout(10, 10));
        topToolbar.setOpaque(false);

        JLabel lblTitle = new JLabel("Khách hàng");
        lblTitle.setFont(UIStyle.FONT_TITLE);
        lblTitle.setForeground(UIStyle.TEXT_MAIN);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        txtSearch = UIStyle.createTextField();
        txtSearch.setPreferredSize(new Dimension(172, 36));
        txtSearch.setToolTipText("Tìm kiếm theo mã, tên hoặc số điện thoại...");

        JButton btnSearch = UIStyle.createSecondaryButton("Tìm kiếm");
        btnSearch.addActionListener(e -> searchCustomers());
        txtSearch.addActionListener(e -> searchCustomers());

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

        // Center: Split between Form and Table
        JPanel mainContent = new JPanel(null) {
            public void doLayout() {
                int w = getWidth(), h = getHeight();
                boolean stack = w < 810;
                int form = stack ? 440 : Math.min(336,w / 3);
                getComponent(0).setBounds(0,0,stack ? w : form, stack ? form : h);
                getComponent(1).setBounds(stack ? 0 : form+12,stack ? form+12 : 0,
                        stack ? w : w-form-12, stack ? h-form-12 : h);
            }
        };
        mainContent.setOpaque(false);

        // Left Form
        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setPreferredSize(new Dimension(310, 0));

        JLabel lblFormTitle = new JLabel("Thông tin khách hàng");
        lblFormTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblFormTitle.setForeground(UIStyle.PRIMARY);
        lblFormTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtId = UIStyle.createTextField();
        txtName = UIStyle.createTextField();
        txtPhone = UIStyle.createTextField();
        txtEmail = UIStyle.createTextField();
        txtAddress = UIStyle.createTextField();

        formCard.add(lblFormTitle);
        formCard.add(Box.createVerticalStrut(15));
        addFormField(formCard, "Mã khách hàng: *", txtId);
        addFormField(formCard, "Họ và tên: *", txtName);
        addFormField(formCard, "Số điện thoại: *", txtPhone);
        addFormField(formCard, "Email liên hệ:", txtEmail);
        addFormField(formCard, "Địa chỉ:", txtAddress);
        formCard.add(Box.createVerticalStrut(15));

        // Action Buttons in Form
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnGrid.setAlignmentX(LEFT_ALIGNMENT);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        btnAdd = UIStyle.createPrimaryButton("+ Thêm mới");
        btnUpdate = UIStyle.createSecondaryButton("Cập nhật");
        btnDelete = UIStyle.createDangerButton("Xóa");
        btnClear = UIStyle.createSecondaryButton("Làm mới");

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearForm());

        btnGrid.add(btnAdd);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnClear);

        formCard.add(btnGrid);


        mainContent.add(formCard, BorderLayout.WEST);

        // Right Table
        JPanel tableCard = UIStyle.createCardPanel();
        tableCard.setLayout(new BorderLayout(10, 10));

        String[] columns = {"Mã KH", "Họ và tên", "Số điện thoại", "Email", "Địa chỉ"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblCustomer = new JTable(tableModel);
        UIStyle.styleTable(tblCustomer);
        tblCustomer.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectCustomerFromTable();
            }
        });

        tableCard.add(new JScrollPane(tblCustomer), BorderLayout.CENTER);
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

    public void loadData() {
        updateRolePermissions();
        clearForm();
        txtSearch.setText("");
        tableModel.setRowCount(0);
        List<Customer> customers = appController.getCustomerService().getAllCustomers();
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getEmail() != null ? c.getEmail() : "",
                    c.getAddress() != null ? c.getAddress() : ""
            });
        }
    }

    public void updateRolePermissions() {
        boolean isAdmin = appController.isAdmin();
        btnDelete.setEnabled(isAdmin);
        btnDelete.setToolTipText(isAdmin ? "Xóa khách hàng" : "Chỉ Quản lý mới có quyền xóa khách hàng");
    }

    private void searchCustomers() {
        String keyword = txtSearch.getText().trim();
        tableModel.setRowCount(0);
        List<Customer> customers = appController.getCustomerService().searchCustomers(keyword);
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getEmail() != null ? c.getEmail() : "",
                    c.getAddress() != null ? c.getAddress() : ""
            });
        }
    }

    private void selectCustomerFromTable() {
        int selectedRow = tblCustomer.getSelectedRow();
        if (selectedRow < 0) {
            if (!txtId.isEnabled()) clearForm();
            return;
        }
        String id = (String) tableModel.getValueAt(selectedRow, 0);
        try {
            Customer c = appController.getCustomerService().getCustomerById(id);
            txtId.setText(c.getId());
            txtId.setEnabled(false); // Lock ID
            txtName.setText(c.getName());
            txtPhone.setText(c.getPhone());
            txtEmail.setText(c.getEmail() != null ? c.getEmail() : "");
            txtAddress.setText(c.getAddress() != null ? c.getAddress() : "");
        } catch (NotFoundException ex) {
            clearForm();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addCustomer() {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String email = txtEmail.getText().trim();
            String address = txtAddress.getText().trim();

            Customer customer = new Customer(id, name, phone, email, address);
            appController.getCustomerService().addCustomer(customer);

            JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (ValidationException | DuplicateIdException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCustomer() {
        try {
            String id = txtId.getText().trim();
            if (!isSelectedCustomer(id)) {
                throw new ValidationException("Vui lòng chọn một khách hàng từ bảng để cập nhật!");
            }
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String email = txtEmail.getText().trim();
            String address = txtAddress.getText().trim();

            Customer customer = new Customer(id, name, phone, email, address);
            appController.getCustomerService().updateCustomer(customer);

            JOptionPane.showMessageDialog(this, "Cập nhật thông tin khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (ValidationException | NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cập nhật", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi hệ thống", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isSelectedCustomer(String id) {
        int row = tblCustomer.getSelectedRow();
        return row >= 0 && id.equals(tableModel.getValueAt(row, 0));
    }

    private void deleteCustomer() {
        if (!appController.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Chỉ tài khoản Quản lý mới có quyền xóa khách hàng!", "Không có quyền", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = txtId.getText().trim();
        if (!isSelectedCustomer(id)) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa khách hàng [" + id + " - " + txtName.getText() + "] không?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                appController.getCustomerService().deleteCustomer(id);
                JOptionPane.showMessageDialog(this, "Đã xóa khách hàng thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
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
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        tblCustomer.clearSelection();
    }
}
