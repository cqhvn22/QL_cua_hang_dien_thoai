package view;

import controller.AppController;
import model.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final AppController appController;

    private CardLayout rootCardLayout;
    private JPanel rootPanel;

    private LoginPanel loginPanel;
    private MainLayout mainLayout;

    public MainFrame(AppController appController) {
        this.appController = appController;
        this.appController.setMainFrame(this);
        initComponents();
    }

    private void initComponents() {
        setTitle("Hệ Thống Quản Lý Cửa Hàng Điện Thoại - TechStore");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(area.width, 1360), Math.min(area.height, 850));
        setMinimumSize(new Dimension(Math.min(355,area.width), Math.min(320,area.height)));
        setLocationRelativeTo(null);

        // Root CardLayout (Login -> Main App Layout)
        rootCardLayout = new CardLayout();
        rootPanel = new JPanel(rootCardLayout);

        loginPanel = new LoginPanel(appController);
        mainLayout = new MainLayout(appController);

        rootPanel.add(loginPanel, "LOGIN");
        rootPanel.add(mainLayout, "MAIN");

        setContentPane(rootPanel);

        // Show login by default
        showCard("LOGIN");
    }

    public void showCard(String cardName) {
        if ("LOGIN".equalsIgnoreCase(cardName)) {
            loginPanel.clearFields();
            if (mainLayout.isVisible()) {
                rootPanel.remove(mainLayout);
                mainLayout = new MainLayout(appController);
                rootPanel.add(mainLayout, "MAIN");
                rootPanel.revalidate();
            }
        }
        rootCardLayout.show(rootPanel, cardName);
    }

    public void onLoginSuccess(User user) {
        mainLayout.updateSessionUser(user);
        rootCardLayout.show(rootPanel, "MAIN");
    }
}
