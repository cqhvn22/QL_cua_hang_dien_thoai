package view;

import controller.AppController;
import exception.AuthenticationException;
import exception.ValidationException;
import model.User;
import util.UIStyle;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final AppController appController;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblError;

    public LoginPanel(AppController appController) {
        this.appController = appController;
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(UIStyle.SIDEBAR_BG); // Light slate

        // Main Login Card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(UIStyle.BORDER_COLOR, 1, true),
                new EmptyBorder(24, 22, 24, 22)
        ));
        card.setPreferredSize(new Dimension(311, 396));

        // Brand Header
        JLabel lblLogo = new JLabel("TECHSTORE");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblLogo.setForeground(UIStyle.PRIMARY);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Quản lý cửa hàng điện thoại");
        lblSub.setFont(UIStyle.FONT_REGULAR);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel("ĐĂNG NHẬP");
        lblTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblTitle.setForeground(UIStyle.TEXT_MAIN);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form Fields - Sát vào lề trái của ô nhập liệu
        JLabel lblUser = new JLabel("Tên đăng nhập:");
        lblUser.setFont(UIStyle.FONT_BOLD);
        lblUser.setForeground(UIStyle.TEXT_MAIN);
        lblUser.setHorizontalAlignment(SwingConstants.LEFT);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        txtUsername = UIStyle.createTextField();
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUsername.setAlignmentX(Component.CENTER_ALIGNMENT);


        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(UIStyle.FONT_BOLD);
        lblPass.setForeground(UIStyle.TEXT_MAIN);
        lblPass.setHorizontalAlignment(SwingConstants.LEFT);
        lblPass.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        txtPassword = UIStyle.createPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setAlignmentX(Component.CENTER_ALIGNMENT);


        // Error message label
        lblError = new JLabel(" ");
        lblError.setFont(UIStyle.FONT_SMALL);
        lblError.setForeground(UIStyle.DANGER);
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Login Button
        JButton btnLogin = UIStyle.createPrimaryButton("Đăng nhập");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Actions
        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addActionListener(e -> performLogin());
        txtUsername.addActionListener(e -> performLogin());

        // Add to Card
        card.add(lblLogo);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(25));
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(20));
        card.add(lblUser);
        card.add(Box.createVerticalStrut(5));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(15));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(5));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(10));
        card.add(lblError);
        card.add(Box.createVerticalStrut(15));
        card.add(btnLogin);

        card.setMinimumSize(new Dimension(305, 390));
        JPanel body = new JPanel(new GridBagLayout()) {
            public void doLayout() {
                int width = Math.max(305, Math.min(396, getWidth()-20));
                card.setBounds((getWidth()-width)/2, (getHeight()-396)/2, width, 396);
            }
            public Dimension getPreferredSize() { return new Dimension(310,410); }
        };
        body.setBackground(UIStyle.SIDEBAR_BG);
        body.add(card);
        JScrollPane pane = new JScrollPane(body);
        pane.setBorder(null);
        pane.getVerticalScrollBar().setUnitIncrement(25);
        setLayout(new BorderLayout());
        add(pane);
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        try {
            User user;
            try {
                user = appController.getUserService().authenticate(username, password);
            } catch (service.UserService.TemporaryPassword required) {
                user = AccountForms.change(this, appController.getUserService(), username, password);
                if (user == null) { clearFields(); return; }
            }
            txtPassword.setText("");
            lblError.setText(" ");
            appController.onLoginSuccess(user);
        } catch (ValidationException | AuthenticationException ex) {
            lblError.setText(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            lblError.setText("Lỗi hệ thống: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void clearFields() {
        txtUsername.setText("");
        txtPassword.setText("");
        lblError.setText(" ");
    }
}
