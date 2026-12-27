package view;

import controller.AppController;
import model.User;
import util.UIStyle;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;

public class MainLayout extends JPanel {
    private final AppController appController;
    private final JLabel lblUserInfo = new JLabel();
    private final JLabel lblUserRole = new JLabel();
    private final CardLayout contentCardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentCardLayout);
    private final JPanel sidebar = new JPanel();
    private final JLabel brand = new JLabel("TECHSTORE");
    private final JComboBox<String> menu = new JComboBox<>();
    private final DashboardPanel dashboardPanel;
    private final ProductPanel productPanel;
    private final CustomerPanel customerPanel;
    private final ImportPanel importPanel;
    private final SalesPanel salesPanel;
    private final StatisticsPanel statisticsPanel;
    private final StaffPanel staffPanel;
    private final Map<String,JButton> navButtons = new LinkedHashMap<>();
    private final String[] names = {"DASHBOARD","PRODUCT","CUSTOMER","IMPORT","SALES","STATISTICS","STAFF"};
    private final String[] titles = {"Tổng quan","Sản phẩm","Khách hàng","Nhập hàng","Bán hàng","Thống kê","Nhân viên"};
    private String currentCard = "DASHBOARD";
    private boolean updating;

    public MainLayout(AppController app) {
        super(new BorderLayout());
        appController = app;
        dashboardPanel = new DashboardPanel(app);
        productPanel = new ProductPanel(app);
        customerPanel = new CustomerPanel(app);
        importPanel = new ImportPanel(app);
        salesPanel = new SalesPanel(app);
        statisticsPanel = new StatisticsPanel(app);
        staffPanel = new StaffPanel(app, this::refreshHeader, username -> {
            showContentCard("STATISTICS");
            statisticsPanel.showSeller(username);
        });
        contentPanel.add(Page.wrap(dashboardPanel, 880, 630, 1010), names[0]);
        contentPanel.add(Page.wrap(productPanel, 850, 660, 1020), names[1]);
        contentPanel.add(Page.wrap(customerPanel, 850, 580, 890), names[2]);
        contentPanel.add(Page.wrap(importPanel, 800, 568, 800), names[3]);
        contentPanel.add(Page.wrap(salesPanel, 890, 657, 1330), names[4]);
        contentPanel.add(Page.wrap(statisticsPanel, 880, 790, 1390), names[5]);
        contentPanel.add(Page.wrap(staffPanel, 870, 580, 740), names[6]);
        add(contentPanel);
        add(header(), BorderLayout.NORTH);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20,12,14,12));
        sidebar.setPreferredSize(new Dimension(186,0));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        for (int i=0; i<names.length; i++) {
            String key = names[i];
            JButton button = UIStyle.createStyledButton(titles[i], UIStyle.SIDEBAR_BG,
                    new Color(44,68,100), UIStyle.SIDEBAR_TEXT);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setAlignmentX(LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
            button.setIcon(new NavIcon(i));
            button.setIconTextGap(13);
            button.addActionListener(e -> showContentCard(key));
            navButtons.put(key, button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(6));
        }
        sidebar.add(Box.createVerticalGlue());
        add(sidebar, BorderLayout.WEST);
        menu.addActionListener(e -> {
            if (!updating && menu.getSelectedIndex() >= 0) showContentCard(names[menu.getSelectedIndex()]);
        });
    }

    private JPanel header() {
        JPanel bar = new JPanel(new BorderLayout(8,0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(new EmptyBorder(10,16,10,16));
        brand.setFont(UIStyle.FONT_TITLE);
        brand.setForeground(UIStyle.PRIMARY);
        JPanel start = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
        start.setOpaque(false);
        menu.setFont(UIStyle.FONT_BOLD);
        menu.setPreferredSize(new Dimension(154,34));
        start.add(brand);
        start.add(menu);
        bar.add(start, BorderLayout.WEST);
        JPanel end = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        end.setOpaque(false);
        lblUserInfo.setFont(UIStyle.FONT_BOLD);
        lblUserRole.setForeground(UIStyle.PRIMARY);
        JButton account = UIStyle.createSecondaryButton("Tài khoản");
        JPopupMenu actions = new JPopupMenu();
        actions.add("Đổi mật khẩu").addActionListener(e -> changeOwnPassword());
        actions.addSeparator();
        JMenuItem logout = actions.add("Đăng xuất");
        account.addActionListener(e -> actions.show(account, 0, account.getHeight()));
        logout.addActionListener(e -> {
            String msg = salesPanel.hasDraft() || importPanel.hasDraft()
                    ? "Đăng xuất sẽ bỏ giỏ hàng và phiếu nhập đang soạn. Tiếp tục?"
                    : "Bạn muốn đăng xuất khỏi TechStore?";
            if (JOptionPane.showConfirmDialog(this,msg,"Đăng xuất",JOptionPane.YES_NO_OPTION)
                    == JOptionPane.YES_OPTION) appController.onLogout();
        });
        end.add(lblUserInfo);
        end.add(lblUserRole);
        end.add(account);
        bar.add(end, BorderLayout.EAST);
        return bar;
    }

    private void changeOwnPassword() {
        User updated = AccountForms.change(this, appController.getUserService(),
                appController.getCurrentUser().getUsername(), null);
        if (updated != null) {
            appController.setCurrentUser(updated);
            JOptionPane.showMessageDialog(this, "Đã đổi mật khẩu.");
        }
    }

    @Override public void doLayout() {
        boolean wide = getWidth() >= 1120 && getHeight() >= 460;
        sidebar.setVisible(wide);
        menu.setVisible(!wide);
        brand.setVisible(getWidth() >= 640);
        lblUserInfo.setVisible(getWidth() >= 780);
        lblUserRole.setVisible(getWidth() >= 465);
        super.doLayout();
    }

    public void showContentCard(String key) {
        if (appController.getCurrentUser() == null || ("STAFF".equals(key) && !appController.isAdmin())) return;
        updating = true;
        try {
            for (int i=0; i<names.length; i++) {
                boolean active = names[i].equals(key);
                navButtons.get(names[i]).setBackground(active ? UIStyle.PRIMARY : UIStyle.SIDEBAR_BG);
                if (active) menu.setSelectedIndex(i);
            }
        } finally { updating = false; }
        currentCard = key;
        contentCardLayout.show(contentPanel, currentCard);
        switch (key) {
            case "DASHBOARD" -> dashboardPanel.reloadData();
            case "PRODUCT" -> productPanel.loadData();
            case "CUSTOMER" -> customerPanel.loadData();
            case "IMPORT" -> importPanel.loadData();
            case "SALES" -> salesPanel.loadData();
            case "STATISTICS" -> statisticsPanel.loadData();
            case "STAFF" -> staffPanel.loadData();
        }
    }

    private void refreshHeader() {
        User user = appController.getCurrentUser();
        lblUserInfo.setText(user.getFullName());
        lblUserInfo.setPreferredSize(new Dimension(Math.min(185,lblUserInfo.getFontMetrics(
                lblUserInfo.getFont()).stringWidth(user.getFullName())+6),24));
        lblUserRole.setText(user.getRole().getDisplayName());
        revalidate();
    }

    public void updateSessionUser(User user) {
        refreshHeader();
        boolean admin = appController.isAdmin();
        navButtons.get("STAFF").setVisible(admin);
        String[] options = Arrays.copyOf(titles, admin ? titles.length : titles.length - 1);
        if (!admin) options[5] = "Doanh số";
        navButtons.get("STATISTICS").setText(options[5]);
        updating = true;
        menu.setModel(new DefaultComboBoxModel<>(options));
        updating = false;
        productPanel.updateRolePermissions();
        customerPanel.updateRolePermissions();
        showContentCard("DASHBOARD");
    }

    private record NavIcon(int index) implements Icon {
        public int getIconWidth() { return 18; }
        public int getIconHeight() { return 18; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D)g.create();
            p.translate(x,y);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            p.setStroke(new BasicStroke(1.6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            p.setColor(c.getForeground());
            switch(index) {
                case 0 -> { for(int a : new int[]{1,10}) for(int b : new int[]{1,10}) p.drawRoundRect(a,b,6,6,2,2); }
                case 1 -> { p.drawRoundRect(4,1,10,16,3,3); p.drawLine(8,14,10,14); }
                case 2 -> { p.drawOval(6,1,6,6); p.drawArc(2,10,14,12,0,180); }
                case 3 -> { p.drawLine(9,1,9,11); p.drawLine(5,7,9,11); p.drawLine(13,7,9,11); p.drawLine(2,15,16,15); }
                case 4 -> { p.drawRect(2,6,14,10); p.drawArc(6,1,6,9,0,180); }
                case 6 -> { p.drawOval(2,2,6,6); p.drawOval(11,3,4,4); p.drawArc(0,10,11,12,0,180); p.drawArc(9,10,8,12,0,125); }
                case 5 -> { p.drawLine(3,16,3,9); p.drawLine(9,16,9,2); p.drawLine(15,16,15,6); }
            }
            p.dispose();
        }
    }
}
