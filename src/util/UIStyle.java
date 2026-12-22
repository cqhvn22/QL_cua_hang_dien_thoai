package util;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UIStyle {

    // Color Palette
    public static final Color PRIMARY = new Color(38, 89, 207);      // Indigo #4F46E5
    public static final Color PRIMARY_HOVER = new Color(29, 69, 164); // Darker Indigo #4338CA
    public static final Color PRIMARY_LIGHT = new Color(238, 242, 255); // Light Indigo

    public static final Color SECONDARY = new Color(100, 116, 139);   // Slate
    public static final Color SUCCESS = new Color(5, 124, 100);     // Emerald #10B981
    public static final Color SUCCESS_HOVER = new Color(4, 98, 81);
    public static final Color DANGER = new Color(187, 48, 66);        // Rose/Red #EF4444
    public static final Color DANGER_HOVER = new Color(220, 38, 38);
    public static final Color WARNING = new Color(245, 158, 11);     // Amber #F59E0B
    public static final Color INFO = new Color(14, 165, 233);        // Sky #0EA5E9

    public static final Color SIDEBAR_BG = new Color(19, 37, 64);     // Slate 900 #0F172A
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);  // Slate 800
    public static final Color SIDEBAR_ACTIVE = new Color(38, 89, 207); // Active Item Indigo
    public static final Color SIDEBAR_TEXT = new Color(226, 232, 240); // Slate 200
    public static final Color SIDEBAR_MUTED = new Color(148, 163, 184);// Slate 400

    public static final Color BG_MAIN = new Color(242, 246, 251);     // Slate 50 #F8FAFC
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // Slate 200

    public static final Color TEXT_MAIN = new Color(19, 37, 64);      // Slate 900
    public static final Color TEXT_MUTED = new Color(100, 116, 139);  // Slate 500

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, SUCCESS, SUCCESS_HOVER, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER, DANGER_HOVER, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, new Color(241, 245, 249), new Color(226, 232, 240), TEXT_MAIN);
    }

    public static JButton createStyledButton(String text, Color bg, Color hoverBg, Color fg) {
        JButton btn = new JButton(text) {
            private boolean isHovered = false;

            {
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setOpaque(false);

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        isHovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        isHovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                if (!isEnabled()) {
                    g2.setColor(new Color(203, 213, 225)); // Disabled gray
                } else if (isHovered) {
                    g2.setColor(hoverBg);
                } else {
                    g2.setColor(getBackground());
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // Optional subtle border for light buttons
                if (bg.equals(new Color(241, 245, 249)) || bg.equals(Color.WHITE)) {
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }

                if (hasFocus()) {
                    g2.setColor(new Color(106, 183, 255));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(2,2,getWidth()-5,getHeight()-5,7,7);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        return btn;
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_REGULAR);
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        tf.setBackground(Color.WHITE);
        return tf;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(FONT_REGULAR);
        pf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        pf.setBackground(Color.WHITE);
        return pf;
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setFont(FONT_REGULAR);
        cb.setBackground(Color.WHITE);
        cb.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 6, 4, 6)
        ));
        return cb;
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));
        return card;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(32);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(PRIMARY);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_MAIN);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean focus,int r,int c) {
                super.getTableCellRendererComponent(t,v,false,false,r,c);
                setBackground(new Color(234,240,249));
                setForeground(new Color(49,71,103));
                setFont(FONT_BOLD);
                setBorder(new EmptyBorder(0,7,0,7));
                setHorizontalAlignment(numeric(t.getColumnName(c)) ? RIGHT : LEFT);
                return this;
            }
        });
        table.setForeground(TEXT_MAIN);
        table.setBackground(CARD_BG);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean focus,int r,int c) {
                super.getTableCellRendererComponent(t,v,sel,focus,r,c);
                if (!sel) setBackground(r%2==0 ? Color.WHITE : new Color(247,250,254));
                setToolTipText(v==null ? null : v.toString());
                setBorder(new EmptyBorder(0,7,0,7));
                setHorizontalAlignment(numeric(t.getColumnName(c)) ? RIGHT : LEFT);
                return this;
            }
        });
        int min = 0;
        for (int i=0; i<table.getColumnCount(); i++) {
            var col = table.getColumnModel().getColumn(i);
            String title = table.getColumnName(i);
            int width = header.getFontMetrics(FONT_BOLD).stringWidth(title)+18;
            if (title.startsWith("Tên") || title.equals("Họ và tên")) width = Math.max(width,150);
            if (title.startsWith("Ngày")) width = Math.max(width,158);
            if (title.startsWith("Mã")) width = Math.max(width,69);
            if (title.equals("Mã HĐ") || title.equals("Mã PN")) width = Math.max(width,155);
            if (title.contains("điện thoại") && title.startsWith("Số")) width = Math.max(width,110);
            if (money(title)) width = Math.max(width,113);
            col.setMinWidth(width);
            col.setPreferredWidth(width);
            min += width;
        }
        int required = min;
        table.addHierarchyListener(e -> {
            if (table.getParent() instanceof JViewport viewport && viewport.getClientProperty("fit") == null) {
                viewport.putClientProperty("fit", true);
                Runnable fit = () -> {
                    int mode = viewport.getWidth() < required ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_ALL_COLUMNS;
                    if (mode != table.getAutoResizeMode()) table.setAutoResizeMode(mode);
                };
                viewport.addChangeListener(evt -> fit.run());
                fit.run();
            }
        });
    }

    private static boolean money(String title) {
        return title.matches("(?iu).*(giá|tiền|doanh|thanh toán|trước giảm).*");
    }

    private static boolean numeric(String title) {
        return money(title) || title.matches("SL|Tồn.*|Đã bán.*|Số lượng|STT");
    }

    public static void moneyField(JTextField field) {
        field.setHorizontalAlignment(JTextField.RIGHT);
        var doc = (javax.swing.text.AbstractDocument) field.getDocument();
        doc.setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override public void insertString(FilterBypass fb,int pos,String text,javax.swing.text.AttributeSet a)
                    throws javax.swing.text.BadLocationException { replace(fb,pos,0,text,a); }
            @Override public void remove(FilterBypass fb,int pos,int len)
                    throws javax.swing.text.BadLocationException { replace(fb,pos,len,"",null); }
            @Override public void replace(FilterBypass fb,int pos,int len,String text,javax.swing.text.AttributeSet a)
                    throws javax.swing.text.BadLocationException {
                String old = doc.getText(0,doc.getLength());
                String raw = old.substring(0,pos) + (text==null ? "" : text) + old.substring(pos+len);
                if (len==1 && text!=null && text.isEmpty() && old.charAt(pos)=='.' && pos>0)
                    raw = raw.substring(0,pos-1) + raw.substring(pos);
                String digits = raw.replace(".","").replace(",","");
                String result = raw;
                if (digits.matches("[0-9]{1,16}") && (text==null || text.length()<=1 ||
                        text.matches("[0-9]+|[0-9]{1,3}([.,][0-9]{3})+")))
                    result = FormatUtil.formatNumber(Long.parseLong(digits));
                else if (digits.isEmpty() && raw.isEmpty()) result = "";
                fb.replace(0,doc.getLength(),result,a);
            }
        });
    }
}
