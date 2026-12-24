package view;

import exception.ValidationException;
import model.Role;
import model.User;
import service.UserService;
import service.UserService.Profile;
import util.UIStyle;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

final class AccountForms {
    private final JPanel fields = new JPanel(new GridLayout(0, 1, 0, 6));
    private final JPanel body = new JPanel(new BorderLayout(0, 10));
    private final JPasswordField password = UIStyle.createPasswordField();
    private final JPasswordField confirm = UIStyle.createPasswordField();

    private AccountForms() {
        fields.setOpaque(false);
        body.add(fields, BorderLayout.CENTER);
    }

    private void field(String label, JComponent input) {
        JLabel caption = new JLabel(label);
        caption.setFont(UIStyle.FONT_BOLD);
        caption.setLabelFor(input);
        JPanel row = new JPanel(new BorderLayout(0, 3));
        input.setPreferredSize(new Dimension(300, 34));
        row.add(caption, BorderLayout.NORTH);
        row.add(input);
        fields.add(row);
    }

    private JTextField text(String label, String value) {
        JTextField input = UIStyle.createTextField();
        input.setText(value);
        field(label, input);
        return input;
    }

    private void passwords(boolean temporary) {
        field(temporary ? "Mật khẩu tạm *" : "Mật khẩu mới *", password);
        field("Nhập lại mật khẩu *", confirm);
        JLabel hint = new JLabel(temporary
                ? "<html>Dùng 8 đến 128 ký tự. Người nhận phải đổi<br>mật khẩu tạm khi đăng nhập.</html>"
                : "Dùng 8 đến 128 ký tự, khác mật khẩu cũ.");
        hint.setForeground(UIStyle.TEXT_MUTED);
        body.add(hint, BorderLayout.SOUTH);
    }

    private String checkedPassword() throws ValidationException {
        char[] first = password.getPassword(), second = confirm.getPassword();
        try {
            if (!Arrays.equals(first, second)) throw new ValidationException("Hai lần nhập mật khẩu chưa khớp.");
            return new String(first);
        } finally {
            Arrays.fill(first, ' ');
            Arrays.fill(second, ' ');
        }
    }

    @FunctionalInterface private interface Submit { void save() throws Exception; }

    private boolean prompt(Component parent, String title, String action, Submit submit) {
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setPreferredSize(new Dimension(Math.min(365, area.width - 75),
                Math.min(body.getPreferredSize().height + 4, Math.max(135, area.height - 155))));
        Object[] options = {action, "Hủy"};
        try {
            while (JOptionPane.showOptionDialog(parent, scroll, title, JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, options, action) == 0) {
                try {
                    submit.save();
                    return true;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parent, ex.getMessage(), "Chưa lưu thay đổi", JOptionPane.WARNING_MESSAGE);
                }
            }
            return false;
        } finally {
            password.setText("");
            confirm.setText("");
        }
    }

    static String edit(Component parent, UserService service, Profile profile, boolean protectRole) {
        boolean create = profile == null;
        AccountForms form = new AccountForms();
        JTextField username = form.text("Tên đăng nhập *", create ? "" : profile.username());
        username.setEditable(create);
        JTextField name = form.text("Họ và tên *", create ? "" : profile.fullName());
        JTextField phone = form.text("Số điện thoại", create ? "" : profile.phone());
        JTextField email = form.text("Email", create ? "" : profile.email());
        JComboBox<String> role = UIStyle.createComboBox(new String[]{"Nhân viên", "Quản lý"});
        role.setSelectedIndex(!create && profile.role() == Role.ADMIN ? 1 : 0);
        role.setEnabled(!protectRole);
        form.field("Vai trò *", role);
        if (create) form.passwords(true);
        boolean ok = form.prompt(parent, create ? "Thêm nhân viên" : "Sửa hồ sơ", create ? "Tạo tài khoản" : "Lưu", () -> {
            Role access = role.getSelectedIndex() == 1 ? Role.ADMIN : Role.EMPLOYEE;
            if (create) service.register(username.getText(), form.checkedPassword(), name.getText(),
                    phone.getText(), email.getText(), access);
            else service.updateProfile(profile.username(), name.getText(), phone.getText(), email.getText(), access);
        });
        return ok ? username.getText().strip() : null;
    }

    static boolean reset(Component parent, UserService service, String username) {
        AccountForms form = new AccountForms();
        form.passwords(true);
        return form.prompt(parent, "Đặt lại mật khẩu cho " + username, "Đặt lại", () ->
                service.resetPassword(username, form.checkedPassword()));
    }

    // A temporary password never opens the main workspace until the replacement is saved.
    static User change(Component parent, UserService service, String username, String initial) {
        AccountForms form = new AccountForms();
        JPasswordField old = UIStyle.createPasswordField();
        if (initial == null) form.field("Mật khẩu hiện tại *", old);
        form.passwords(false);
        User[] result = new User[1];
        try {
            form.prompt(parent, initial == null ? "Đổi mật khẩu" : "Hãy thay mật khẩu tạm", "Đổi mật khẩu", () -> {
                String current = initial != null ? initial : new String(old.getPassword());
                result[0] = service.changePassword(username, current, form.checkedPassword());
            });
            return result[0];
        } finally {
            old.setText("");
        }
    }
}
