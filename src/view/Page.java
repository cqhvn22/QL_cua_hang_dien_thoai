package view;

import javax.swing.*;
import java.awt.*;


/** A page tracks the viewport until the controls would be squeezed out. */
final class Page extends JPanel implements Scrollable {
    private final int split, normalHeight, narrowHeight;

    static JScrollPane wrap(JPanel panel, int split, int normalHeight, int narrowHeight) {
        Page page = new Page(panel, split, normalHeight, narrowHeight);
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(32);
        scroll.getHorizontalScrollBar().setUnitIncrement(32);
        return scroll;
    }

    private Page(JPanel panel, int split, int normalHeight, int narrowHeight) {
        super(new BorderLayout());
        this.split = split;
        this.normalHeight = normalHeight;
        this.narrowHeight = narrowHeight;
        add(panel);
    }

    public Dimension getPreferredSize() {
        int w = getParent() instanceof JViewport v ? v.getWidth() : 980;
        return new Dimension(Math.max(460, w), w < split ? narrowHeight : normalHeight);
    }
    public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    public boolean getScrollableTracksViewportWidth() { return getParent().getWidth() >= 460; }
    public boolean getScrollableTracksViewportHeight() { return getParent().getHeight() >= getPreferredSize().height; }
    public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 32; }
    public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
        return Math.max(32, (orientation == SwingConstants.VERTICAL ? r.height : r.width) - 45);
    }

    // A single row on a large monitor, fewer columns on smaller windows.
    static JPanel grid(int threshold, int columns, int compactColumns, int gap) {
        JPanel panel = new JPanel(new GridLayout(0, columns, gap, gap)) {
            @Override public void doLayout() {

                int cols = getWidth() < threshold ? compactColumns : columns;
                int count = 0;
                for (Component c : getComponents()) if (c.isVisible()) count++;
                if (count == 0) return;
                cols = Math.min(cols, count);
                int rows = (count + cols - 1) / cols;
                int width = (getWidth() - (cols - 1) * gap) / cols;
                int height = (getHeight() - (rows - 1) * gap) / rows;
                int i = 0;
                for (Component c : getComponents()) if (c.isVisible()) {
                    c.setBounds(i % cols * (width + gap), i / cols * (height + gap), width, height);
                    i++;
                }
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    static JPanel toolbar(JComponent title, JComponent actions, int threshold) {
        JPanel p = new JPanel(new BorderLayout(8,6)) {
            @Override public Dimension getPreferredSize() {
                int width = getParent() == null ? 1000 : getParent().getWidth();
                int a = title.getPreferredSize().height, b = actions.getPreferredSize().height;
                return new Dimension(0, width < threshold ? a + b + 6 : Math.max(a,b));
            }
            @Override public void doLayout() {
                int y = getParent().getWidth() < threshold ? title.getPreferredSize().height + 6 : 0;
                int w = y > 0 ? getWidth() : Math.min(actions.getPreferredSize().width, getWidth());
                title.setBounds(0,0,y > 0 ? getWidth() : getWidth()-w, y > 0 ? y-6 : getHeight());
                actions.setBounds(getWidth()-w, y, w, getHeight()-y);
            }
        };
        p.setOpaque(false);
        p.add(title, BorderLayout.WEST);
        p.add(actions, BorderLayout.EAST);
        return p;
    }
}
