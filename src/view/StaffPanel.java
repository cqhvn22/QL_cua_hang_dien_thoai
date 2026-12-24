package view;

import controller.AppController;
import model.Role;
import service.UserService;
import service.UserService.Profile;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;

final class StaffPanel extends JPanel {
    private final AppController app;
    private final UserService service;
    private final Runnable refreshHeader;
    private final JTextField search = UIStyle.createTextField();
    private final JComboBox<String> roles = UIStyle.createComboBox(
            new String[]{"Mọi vai trò", "Quản lý", "Nhân viên"});
    private final JComboBox<String> statuses = UIStyle.createComboBox(
            new String[]{"Mọi trạng thái", "Hoạt động", "Chờ đổi mật khẩu", "Đã khóa"});
    private final DefaultTableModel rows = new DefaultTableModel(new String[]{
            "Họ và tên", "Tên đăng nhập", "Vai trò", "Trạng thái", "Số điện thoại", "Email", "Ngày tạo"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(rows);
    private final JLabel count = new JLabel();
    private final JLabel detail = new JLabel();
    private final JLabel notice = new JLabel();
    private final JButton edit = UIStyle.createSecondaryButton("Sửa hồ sơ");
    private final JButton reset = UIStyle.createSecondaryButton("Đặt lại mật khẩu");
    private final JButton lock = UIStyle.createSecondaryButton("Khóa");
    private final JButton delete = UIStyle.createDangerButton("Xóa");
    private final JButton sales = UIStyle.createPrimaryButton("Xem hóa đơn");
    private List<Profile> profiles = List.of();
    private List<Profile> visible = List.of();

    StaffPanel(AppController app, Runnable refreshHeader, Consumer<String> showSales) {
        super(new BorderLayout(0, 12));
        this.app = app;
        this.service = app.getUserService();
        this.refreshHeader = refreshHeader;
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel title = new JLabel("Nhân viên");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.TEXT_MAIN);
        JButton add = UIStyle.createPrimaryButton("+ Thêm nhân viên");
        add.addActionListener(e -> editProfile(null));
        add(Page.toolbar(title, add, 0), BorderLayout.NORTH);

        JPanel card = UIStyle.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));
        JPanel filters = Page.grid(790, 2, 1, 8);
        JPanel find = new JPanel(new BorderLayout(6, 0));
        find.setOpaque(false);
        find.add(new JLabel("Tìm"), BorderLayout.WEST);
        search.setToolTipText("Tên, tài khoản, số điện thoại hoặc email");
        find.add(search);
        JButton clear = UIStyle.createSecondaryButton("Bỏ lọc");
        clear.addActionListener(e -> clearFilters());
        find.add(clear, BorderLayout.EAST);
        filters.add(find);
        JPanel options = Page.grid(0, 2, 2, 8);
        options.add(roles);
        options.add(statuses);
        filters.add(options);
        JPanel head = new JPanel(new BorderLayout(0, 9)) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(0, getWidth() < 790 ? 110 : 67);
            }
        };
        head.setOpaque(false);
        count.setFont(UIStyle.FONT_BOLD);
        count.setForeground(UIStyle.TEXT_MUTED);
        head.add(filters);
        head.add(count, BorderLayout.SOUTH);
        card.add(head, BorderLayout.NORTH);
        UIStyle.styleTable(table);
        table.setRowHeight(39);
        table.getColumnModel().getColumn(2).setMinWidth(102);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(3).setMinWidth(144);
        table.getColumnModel().getColumn(5).setMinWidth(178);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                                       boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, sel, false, row, column);
                setFont(UIStyle.FONT_BOLD);
                setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 7));
                setForeground(switch (value.toString()) {
                    case "Đã khóa" -> UIStyle.DANGER;
                    case "Hoạt động" -> UIStyle.SUCCESS;
                    default -> new Color(151, 85, 8);
                });
                return this;
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSelection();
        });
        card.add(new JScrollPane(table));
        add(card);

        JPanel bottom = UIStyle.createCardPanel();
        bottom.setLayout(new BorderLayout(0, 10));
        detail.setFont(UIStyle.FONT_SUBTITLE);
        detail.setForeground(UIStyle.TEXT_MAIN);
        bottom.add(Page.toolbar(detail, sales, 575), BorderLayout.NORTH);
        JPanel actions = Page.grid(625, 4, 2, 7);
        actions.add(edit);
        actions.add(reset);
        actions.add(lock);
        actions.add(delete);
        JPanel buttons = new JPanel(new BorderLayout()) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(0, getWidth() < 625 ? 81 : 37);
            }
        };
        buttons.setOpaque(false);
        buttons.add(actions);
        bottom.add(buttons);
        notice.setForeground(UIStyle.TEXT_MUTED);
        bottom.add(notice, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        edit.addActionListener(e -> editProfile(selected()));
        reset.addActionListener(e -> {
            Profile p = selected();
            if (p != null && AccountForms.reset(this, service, p.username())) reload(p.username());
        });
        lock.addActionListener(e -> confirmChange(false));
        delete.addActionListener(e -> confirmChange(true));
        sales.addActionListener(e -> {
            Profile p = selected();
            if (p != null) showSales.accept(p.username());
        });
        search.getDocument().addDocumentListener(new TextChange(this::filter));
        roles.addActionListener(e -> filter());
        statuses.addActionListener(e -> filter());
        updateSelection();
    }

    void loadData() {
        if (!app.isAdmin()) return;
        Profile old = selected();
        reload(old == null ? null : old.username());
    }

    private void reload(String username) {
        profiles = service.getAllUsers();
        filter();
        if (username == null) return;
        for (int i = 0; i < visible.size(); i++) {
            if (visible.get(i).username().equalsIgnoreCase(username)) {
                int row = table.convertRowIndexToView(i);
                table.setRowSelectionInterval(row, row);
                table.scrollRectToVisible(table.getCellRect(row, 0, true));
                break;
            }
        }
    }

    private void clearFilters() {
        search.setText("");
        roles.setSelectedIndex(0);
        statuses.setSelectedIndex(0);
    }

    private void filter() {
        String q = search.getText().strip().toLowerCase(Locale.ROOT);
        table.clearSelection();
        rows.setRowCount(0);
        visible = profiles.stream().filter(p -> roles.getSelectedIndex() == 0 ||
                p.role().getDisplayName().equals(roles.getSelectedItem()))
                .filter(p -> statuses.getSelectedIndex() == 0 || p.status().equals(statuses.getSelectedItem()))
                .filter(p -> String.join(" ", p.username(), p.fullName(), Objects.toString(p.phone(), ""),
                        Objects.toString(p.email(), "")).toLowerCase(Locale.ROOT).contains(q)).toList();
        for (Profile p : visible) rows.addRow(new Object[]{p.fullName(), p.username(), p.role().getDisplayName(),
                p.status(), p.phone(), p.email(), FormatUtil.formatDate(p.createdAt())});
        count.setText(visible.isEmpty() ? "Không có tài khoản phù hợp. Hãy thử bỏ lọc."
                : "Hiển thị " + visible.size() + " / " + profiles.size() + " tài khoản");
        updateSelection();
    }

    private Profile selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : visible.get(table.convertRowIndexToModel(row));
    }

    private boolean protectedAccount(Profile p) {
        return p.username().equalsIgnoreCase("admin") ||
                p.username().equalsIgnoreCase(app.getCurrentUser().getUsername());
    }

    private void updateSelection() {
        Profile p = selected();
        boolean allowed = p != null && !protectedAccount(p);
        edit.setEnabled(p != null);
        reset.setEnabled(allowed);
        lock.setEnabled(allowed);
        lock.setText(p != null && p.locked() ? "Mở khóa" : "Khóa");
        sales.setEnabled(p != null);
        if (p == null) {
            detail.setToolTipText(null);
            detail.setText("Chọn một nhân viên trong bảng");
            notice.setText("Khóa tài khoản nghỉ việc để giữ lịch sử giao dịch.");
            delete.setEnabled(false);
            return;
        }
        long bills = app.getSalesService().getAllInvoices().stream()
                .filter(i -> p.username().equalsIgnoreCase(i.getSellerUsername())).count();
        long receipts = app.getImportService().getAllReceipts().stream()
                .filter(i -> p.username().equalsIgnoreCase(i.getCreatedBy())).count();
        detail.setText(p.username() + "   ·   " + bills + " hóa đơn   ·   " + receipts + " phiếu nhập");
        detail.setToolTipText(detail.getText());
        delete.setEnabled(allowed && p.locked() && bills + receipts == 0);
        notice.setText(!allowed ? "Tài khoản được bảo vệ. Đổi mật khẩu ở mục Tài khoản."
                : bills + receipts > 0 ? "Đã có chứng từ. Có thể khóa tài khoản để giữ lịch sử."
                : "Chỉ xóa được tài khoản đã khóa và chưa lập chứng từ.");
    }

    private void editProfile(Profile p) {
        String id = AccountForms.edit(this, service, p, p != null && protectedAccount(p));
        if (id != null) {
            clearFilters();
            reload(id);
            refreshHeader.run();
        }
    }

    private void confirmChange(boolean remove) {
        Profile p = selected();
        if (p == null) return;
        String action = remove ? "Xóa vĩnh viễn" : p.locked() ? "Mở khóa" : "Khóa";
        if (JOptionPane.showConfirmDialog(this, action + " tài khoản " + p.username() + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            if (remove) service.deleteUser(p.username());
            else service.setLocked(p.username(), !p.locked());
            reload(remove ? null : p.username());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Chưa lưu", JOptionPane.ERROR_MESSAGE);
        }
    }
}
